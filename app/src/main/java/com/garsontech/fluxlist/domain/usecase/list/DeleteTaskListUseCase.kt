package com.garsontech.fluxlist.domain.usecase.list

import com.garsontech.fluxlist.domain.model.TaskList
import com.garsontech.fluxlist.domain.repository.TaskListRepository
import javax.inject.Inject

class DeleteTaskListUseCase @Inject constructor(
    private val taskListRepository: TaskListRepository
) {
    suspend operator fun invoke(taskList: TaskList) {
        taskListRepository.deleteTaskList(taskList)
    }
}
