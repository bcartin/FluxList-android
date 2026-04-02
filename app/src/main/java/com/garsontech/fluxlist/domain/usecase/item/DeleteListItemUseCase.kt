package com.garsontech.fluxlist.domain.usecase.item

import com.garsontech.fluxlist.domain.model.ListItem
import com.garsontech.fluxlist.domain.repository.ListItemRepository
import javax.inject.Inject

class DeleteListItemUseCase @Inject constructor(
    private val listItemRepository: ListItemRepository
) {
    suspend operator fun invoke(item: ListItem) {
        listItemRepository.deleteItem(item)
    }
}
