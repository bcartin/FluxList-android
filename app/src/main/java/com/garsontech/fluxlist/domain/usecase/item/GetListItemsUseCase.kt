package com.garsontech.fluxlist.domain.usecase.item

import com.garsontech.fluxlist.domain.model.ListItem
import com.garsontech.fluxlist.domain.repository.ListItemRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetListItemsUseCase @Inject constructor(
    private val listItemRepository: ListItemRepository
) {
    operator fun invoke(taskListId: String): Flow<List<ListItem>> {
        return listItemRepository.getItemsByTaskList(taskListId)
    }
}
