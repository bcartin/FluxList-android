package com.garsontech.fluxlist.domain.usecase.item

import com.garsontech.fluxlist.domain.repository.ListItemRepository
import javax.inject.Inject

class ClearCompletedItemsUseCase @Inject constructor(
    private val listItemRepository: ListItemRepository
) {
    suspend operator fun invoke(taskListId: String) {
        listItemRepository.deleteCompletedItemsForLists(listOf(taskListId))
    }
}
