package com.garsontech.fluxlist.domain.usecase.list

import com.garsontech.fluxlist.domain.model.TaskList
import com.garsontech.fluxlist.domain.repository.TaskListRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTaskListsUseCase @Inject constructor(
    private val taskListRepository: TaskListRepository
) {
    operator fun invoke(): Flow<List<TaskList>> {
        return taskListRepository.getAllTaskLists()
    }

    fun byProject(projectId: String): Flow<List<TaskList>> {
        return taskListRepository.getTaskListsByProject(projectId)
    }
}
