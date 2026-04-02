package com.garsontech.fluxlist.data.sync

import android.util.Log
import com.garsontech.fluxlist.data.remote.FirebaseAuthDataSource
import com.garsontech.fluxlist.data.remote.FirestoreDataSource
import com.garsontech.fluxlist.data.repository.BillingRepositoryImpl
import com.garsontech.fluxlist.domain.model.ListItem
import com.garsontech.fluxlist.domain.model.Project
import com.garsontech.fluxlist.domain.model.TaskList
import com.garsontech.fluxlist.domain.repository.ListItemRepository
import com.garsontech.fluxlist.domain.repository.ProjectRepository
import com.garsontech.fluxlist.domain.repository.TaskListRepository
import com.garsontech.fluxlist.domain.repository.UserRepository
import com.garsontech.fluxlist.util.Constants.Firestore as FS
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SyncManager"

@Singleton
class SyncManager @Inject constructor(
    private val firestore: FirestoreDataSource,
    private val authDataSource: FirebaseAuthDataSource,
    private val billingRepository: BillingRepositoryImpl,
    private val userRepository: UserRepository,
    private val taskListRepository: TaskListRepository,
    private val listItemRepository: ListItemRepository,
    private val projectRepository: ProjectRepository
) {
    private val firebaseUid: String? get() = authDataSource.currentUser?.uid

    @Volatile
    var isSyncing: Boolean = false
        private set

    // --- Pull from Firestore into Room ---

    @Suppress("UNCHECKED_CAST")
    suspend fun pullFromFirestore() {
        val uid = firebaseUid ?: return
        if (!billingRepository.isPro.value) return
        Log.d(TAG, "pullFromFirestore starting for uid=$uid")

        isSyncing = true
        try {
            // 1. Pull user profile
            val remoteUser = firestore.getDocumentData(FS.USERS_COLLECTION, uid)
            if (remoteUser != null) {
                Log.d(TAG, "Found remote user: ${remoteUser["name"]}")
                val localUser = userRepository.getCurrentUser().first()
                if (localUser != null) {
                    val updated = localUser.copy(
                        firebaseUID = uid,
                        name = (remoteUser["name"] as? String) ?: localUser.name,
                        email = (remoteUser["email"] as? String) ?: localUser.email,
                        favoriteListIDs = toStringList(remoteUser["favoriteListIDs"]),
                        favoriteSuggestions = toStringList(remoteUser["favoriteSuggestions"]),
                        friends = toStringList(remoteUser["friends"])
                    )
                    userRepository.updateUser(updated)
                }
            } else {
                Log.d(TAG, "No remote user found, pushing local data")
                isSyncing = false
                pushAllToFirestore()
                return
            }

            // 2. Pull projects
            val remoteProjects = firestore.queryCollection(FS.PROJECTS_COLLECTION, "createdBy", uid)
            Log.d(TAG, "Found ${remoteProjects.size} remote projects")
            for (doc in remoteProjects) {
                val id = doc["id"] as? String ?: continue
                val name = doc["name"] as? String ?: continue
                val project = Project(id = id, name = name)
                val existing = projectRepository.getProjectById(id)
                if (existing == null) {
                    projectRepository.createProject(project)
                } else {
                    projectRepository.updateProject(project)
                }
            }

            // 3. Pull lists from "lists" collection (createdBy or userIDs contains uid)
            val ownedLists = firestore.queryCollection(FS.LISTS_COLLECTION, "createdBy", uid)
            Log.d(TAG, "Found ${ownedLists.size} owned lists")

            val sharedLists = try {
                firestore.queryCollectionArrayContains(FS.LISTS_COLLECTION, "userIDs", uid)
            } catch (e: Exception) {
                Log.e(TAG, "Error querying shared lists", e)
                emptyList()
            }
            Log.d(TAG, "Found ${sharedLists.size} shared lists")

            val allLists = (ownedLists + sharedLists).distinctBy { it["id"] }
            Log.d(TAG, "Total unique lists: ${allLists.size}")

            for (doc in allLists) {
                val id = doc["id"] as? String ?: continue
                var taskList = mapToTaskList(doc) ?: continue

                // Resolve projectName → local projectId
                val projectName = (doc["projectName"] as? String)?.takeIf { it.isNotBlank() }
                if (projectName != null && taskList.projectId == null) {
                    val localProject = projectRepository.getAllProjects().first()
                        .find { it.name == projectName }
                    taskList = taskList.copy(projectId = localProject?.id)
                }

                val existing = taskListRepository.getTaskListById(id)
                if (existing == null) {
                    taskListRepository.createTaskList(taskList)
                    Log.d(TAG, "Created local list: ${taskList.name}")
                } else {
                    taskListRepository.updateTaskList(taskList)
                    Log.d(TAG, "Updated local list: ${taskList.name}")
                }
            }

            // 4. Pull items — subcollection "items" under each list document
            val listIds = allLists.mapNotNull { it["id"] as? String }
            for (listId in listIds) {
                val remoteItems = firestore.getSubCollection(
                    FS.LISTS_COLLECTION, listId, FS.ITEMS_SUBCOLLECTION,
                    Map::class.java as Class<Map<String, Any>>
                )
                Log.d(TAG, "Found ${remoteItems.size} items for list $listId")
                for (doc in remoteItems) {
                    val id = doc["id"] as? String ?: continue
                    val item = mapToListItem(doc, listId) ?: continue
                    val existing = listItemRepository.getItemById(id)
                    if (existing == null) {
                        listItemRepository.createItem(item)
                    } else {
                        listItemRepository.updateItem(item)
                    }
                }
            }

            Log.d(TAG, "pullFromFirestore completed")
        } catch (e: Exception) {
            Log.e(TAG, "pullFromFirestore failed", e)
        } finally {
            isSyncing = false
        }
    }

    // --- Push to Firestore ---

    suspend fun pushAllToFirestore() {
        val uid = firebaseUid ?: return
        if (!billingRepository.isPro.value) return
        Log.d(TAG, "pushAllToFirestore starting for uid=$uid")

        pushUserToFirestore()

        val projects = projectRepository.getAllProjects().first()
        for (project in projects) { pushProject(project) }

        val lists = taskListRepository.getAllTaskLists().first()
        for (list in lists) { pushTaskList(list) }

        for (list in lists) {
            val items = listItemRepository.getItemsByTaskList(list.id).first()
            for (item in items) { pushListItem(item) }
        }
        Log.d(TAG, "pushAllToFirestore completed")
    }

    suspend fun pushUserToFirestore() {
        val uid = firebaseUid ?: return
        val user = userRepository.getCurrentUser().first() ?: return
        val email = authDataSource.currentUser?.email

        if (user.firebaseUID != uid || user.email != email) {
            val wasSyncing = isSyncing
            isSyncing = true
            try {
                userRepository.updateUser(user.copy(firebaseUID = uid, email = email))
            } finally {
                isSyncing = wasSyncing
            }
        }

        val data = mapOf(
            "id" to user.id,
            "firebaseUID" to uid,
            "name" to user.name,
            "email" to (email ?: user.email),
            "favoriteListIDs" to user.favoriteListIDs,
            "favoriteSuggestions" to user.favoriteSuggestions,
            "friends" to user.friends
        )
        firestore.setDocument(FS.USERS_COLLECTION, uid, data)
    }

    suspend fun pushProject(project: Project) {
        val uid = firebaseUid ?: return
        val data = mapOf<String, Any?>(
            "id" to project.id,
            "name" to project.name,
            "createdBy" to uid
        )
        firestore.setDocument(FS.PROJECTS_COLLECTION, project.id, data)
    }

    suspend fun pushTaskList(taskList: TaskList) {
        val uid = firebaseUid ?: return
        val projectName = taskList.projectId?.let { id ->
            projectRepository.getProjectById(id)?.name
        } ?: ""
        val data = mapOf<String, Any?>(
            "id" to taskList.id,
            "name" to taskList.name,
            "iconName" to taskList.icon.iosName,
            "colorName" to taskList.color.name.lowercase(),
            "projectName" to projectName,
            "userIDs" to taskList.userIDs,
            "createdAt" to toIso8601(taskList.createdAt),
            "createdBy" to (taskList.createdBy ?: uid)
        )
        firestore.setDocument(FS.LISTS_COLLECTION, taskList.id, data)
    }

    suspend fun pushListItem(item: ListItem) {
        val uid = firebaseUid ?: return
        val data = mapOf<String, Any?>(
            "id" to item.id,
            "name" to item.name,
            "isCompleted" to item.isCompleted,
            "createdAt" to toIso8601(item.createdAt),
            "createdBy" to (item.createdBy ?: uid),
            "taskListId" to item.taskListId
        )
        // Items are subcollection under the list document: lists/{listId}/items/{itemId}
        firestore.setDocument("${FS.LISTS_COLLECTION}/${item.taskListId}/${FS.ITEMS_SUBCOLLECTION}", item.id, data)
    }

    suspend fun deleteTaskListFromFirestore(taskListId: String) {
        firestore.deleteDocument(FS.LISTS_COLLECTION, taskListId)
    }

    suspend fun deleteListItemFromFirestore(item: ListItem) {
        firestore.deleteDocument(
            "${FS.LISTS_COLLECTION}/${item.taskListId}/${FS.ITEMS_SUBCOLLECTION}",
            item.id
        )
    }

    suspend fun deleteProjectFromFirestore(projectId: String) {
        firestore.deleteDocument(FS.PROJECTS_COLLECTION, projectId)
    }

    // --- Helpers ---

    @Suppress("UNCHECKED_CAST")
    private fun toStringList(value: Any?): List<String> {
        return (value as? List<*>)?.filterIsInstance<String>() ?: emptyList()
    }

    private val iso8601Format: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

    private fun toIso8601(millis: Long): String {
        return iso8601Format.format(Date(millis))
    }

    private fun fromDateValue(value: Any?): Long {
        return when (value) {
            is String -> try { iso8601Format.parse(value)?.time ?: System.currentTimeMillis() } catch (_: Exception) { System.currentTimeMillis() }
            is Long -> value
            is Double -> value.toLong()
            is Number -> value.toLong()
            is com.google.firebase.Timestamp -> value.toDate().time
            else -> System.currentTimeMillis()
        }
    }

    private fun mapToTaskList(doc: Map<String, Any>): TaskList? {
        val id = doc["id"] as? String ?: return null
        val name = doc["name"] as? String ?: return null
        val iconStr = (doc["iconName"] ?: doc["icon"]) as? String ?: "CHECKLIST"
        val colorStr = (doc["colorName"] ?: doc["color"]) as? String ?: "BLUE"
        val icon = try {
            com.garsontech.fluxlist.domain.model.ListIcon.fromStorageValue(iconStr)
        } catch (_: Exception) {
            com.garsontech.fluxlist.domain.model.ListIcon.CHECKLIST
        }
        val color = try {
            com.garsontech.fluxlist.domain.model.ListColor.valueOf(colorStr.uppercase())
        } catch (_: Exception) {
            com.garsontech.fluxlist.domain.model.ListColor.BLUE
        }
        return TaskList(
            id = id,
            name = name,
            icon = icon,
            color = color,
            projectId = null,
            userIDs = toStringList(doc["userIDs"]),
            createdAt = fromDateValue(doc["createdAt"]),
            createdBy = doc["createdBy"] as? String
        )
    }

    private fun mapToListItem(doc: Map<String, Any>, taskListId: String): ListItem? {
        val id = doc["id"] as? String ?: return null
        val name = doc["name"] as? String ?: return null
        return ListItem(
            id = id,
            name = name,
            isCompleted = doc["isCompleted"] as? Boolean ?: false,
            createdAt = fromDateValue(doc["createdAt"]),
            createdBy = doc["createdBy"] as? String,
            taskListId = doc["taskListId"] as? String ?: taskListId
        )
    }
}
