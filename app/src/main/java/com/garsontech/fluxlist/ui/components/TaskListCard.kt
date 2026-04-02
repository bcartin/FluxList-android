package com.garsontech.fluxlist.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.garsontech.fluxlist.domain.model.ListItem
import com.garsontech.fluxlist.domain.model.TaskList
import com.garsontech.fluxlist.domain.model.User
import com.garsontech.fluxlist.ui.theme.GradientPurple

@Composable
fun TaskListCard(
    taskList: TaskList,
    items: List<ListItem>,
    sharedUsers: List<User> = emptyList(),
    onCardClick: () -> Unit,
    onToggleItem: (ListItem) -> Unit,
    onAddItem: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(taskList.color.backgroundValue))
            .border(1.dp, Color(taskList.color.colorValue).copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCardClick() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = taskList.icon.icon,
                contentDescription = taskList.icon.displayName,
                tint = Color(taskList.color.colorValue),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = taskList.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(
                onClick = { isExpanded = !isExpanded },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand"
                )
            }
            Spacer(modifier = Modifier.weight(1f))

            // Shared user initials (overlapping)
            if (sharedUsers.isNotEmpty()) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .wrapContentWidth()
                        .height(24.dp)
                ) {
                    sharedUsers.forEachIndexed { index, user ->
                        Box(
                            modifier = Modifier
                                .offset(x = (index * 16).dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(GradientPurple)
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.name.firstOrNull()?.uppercase() ?: "?",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    // Invisible spacer to size the Box correctly
                    Spacer(modifier = Modifier.width(((sharedUsers.size - 1) * 16 + 24).dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onAddItem,
                modifier = Modifier
                    .size(28.dp)
                    .border(1.5.dp, GradientPurple.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add item",
                    tint = GradientPurple,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column {
                Spacer(modifier = Modifier.height(8.dp))
                items.forEach { item ->
                    ListItemRow(
                        item = item,
                        onToggle = onToggleItem,
                        modifier = Modifier.padding(start = 0.dp)
                    )
                }
            }
        }
    }
}
