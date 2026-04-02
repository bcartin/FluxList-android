package com.garsontech.fluxlist.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun <T : Any> getCollection(collection: String, clazz: Class<T>): List<T> {
        val snapshot = firestore.collection(collection).get().await()
        return snapshot.documents.mapNotNull { it.toObject(clazz) }
    }

    suspend fun <T : Any> getDocument(collection: String, documentId: String, clazz: Class<T>): T? {
        val doc = firestore.collection(collection).document(documentId).get().await()
        return doc.toObject(clazz)
    }

    suspend fun getDocumentData(collection: String, documentId: String): Map<String, Any>? {
        val doc = firestore.collection(collection).document(documentId).get().await()
        return doc.data
    }

    suspend fun getCollectionData(collection: String): List<Map<String, Any>> {
        val snapshot = firestore.collection(collection).get().await()
        return snapshot.documents.mapNotNull { it.data }
    }

    suspend fun queryCollection(
        collection: String,
        field: String,
        value: Any
    ): List<Map<String, Any>> {
        val snapshot = firestore.collection(collection)
            .whereEqualTo(field, value)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.data }
    }

    suspend fun queryCollectionArrayContains(
        collection: String,
        field: String,
        value: Any
    ): List<Map<String, Any>> {
        val snapshot = firestore.collection(collection)
            .whereArrayContains(field, value)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.data }
    }

    suspend fun setDocument(collectionPath: String, documentId: String, data: Map<String, Any?>) {
        resolveCollection(collectionPath).document(documentId).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteDocument(collectionPath: String, documentId: String) {
        resolveCollection(collectionPath).document(documentId).delete().await()
    }

    suspend fun getSubCollection(
        parentCollection: String,
        parentId: String,
        subCollection: String,
        @Suppress("UNUSED_PARAMETER") clazz: Class<Map<String, Any>>
    ): List<Map<String, Any>> {
        val snapshot = firestore.collection(parentCollection)
            .document(parentId)
            .collection(subCollection)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.data }
    }

    private fun resolveCollection(path: String): com.google.firebase.firestore.CollectionReference {
        val segments = path.split("/")
        if (segments.size <= 2) {
            return firestore.collection(segments[0])
        }
        // For paths like "users/uid/taskLists", build the collection reference
        var docRef = firestore.collection(segments[0]).document(segments[1])
        var i = 2
        while (i < segments.size - 1) {
            docRef = docRef.collection(segments[i]).document(segments[i + 1])
            i += 2
        }
        return docRef.collection(segments.last())
    }
}
