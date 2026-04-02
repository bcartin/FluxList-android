package com.garsontech.fluxlist.domain.usecase.list

import com.garsontech.fluxlist.domain.model.TaskList
import com.garsontech.fluxlist.domain.repository.TaskListRepository
import com.garsontech.fluxlist.util.Constants
import javax.inject.Inject

class CreateTaskListUseCase @Inject constructor(
    private val taskListRepository: TaskListRepository
) {
    sealed class Result {
        data object Success : Result()
        data object FreeLimitReached : Result()
    }

    suspend operator fun invoke(taskList: TaskList, isPro: Boolean): Result {
        if (!isPro) {
            val count = taskListRepository.getTaskListCount()
            if (count >= Constants.FREE_LIST_LIMIT) {
                return Result.FreeLimitReached
            }
        }
        taskListRepository.createTaskList(taskList)
        return Result.Success
    }
}
