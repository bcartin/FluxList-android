package com.garsontech.fluxlist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.garsontech.fluxlist.domain.model.ListIcon
import com.garsontech.fluxlist.ui.theme.GradientPurple

@Composable
fun IconPicker(
    selectedIcon: ListIcon,
    onIconSelected: (ListIcon) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(10),
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(ListIcon.entries) { listIcon ->
            val isSelected = listIcon == selectedIcon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.Transparent else Color.Transparent)
                    .then(
                        if (isSelected) Modifier.border(2.dp, GradientPurple, CircleShape)
                        else Modifier
                    )
                    .clickable { onIconSelected(listIcon) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = listIcon.icon,
                    contentDescription = listIcon.displayName,
                    tint = if (isSelected) GradientPurple else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
