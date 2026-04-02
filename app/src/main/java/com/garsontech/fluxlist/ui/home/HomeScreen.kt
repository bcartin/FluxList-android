package com.garsontech.fluxlist.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.garsontech.fluxlist.ui.components.EmptyState
import com.garsontech.fluxlist.ui.components.FluxGradient
import com.garsontech.fluxlist.ui.components.GradientFAB
import com.garsontech.fluxlist.ui.components.TaskListCard

@Composable
fun HomeScreen(
    onNavigateToListDetail: (String) -> Unit,
    onNavigateToCreateList: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToListsOverview: () -> Unit,
    onNavigateToProjects: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.showFreeLimitError) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissFreeLimitError() },
            title = { Text("List Limit Reached") },
            text = { Text("Free users can only create 2 lists. Upgrade to Pro for unlimited lists!") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.dismissFreeLimitError()
                    onNavigateToPaywall()
                }) {
                    Text("Upgrade")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissFreeLimitError() }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            if (uiState.allTaskLists.isNotEmpty()) {
                GradientFAB(onClick = { viewModel.checkCanCreateList(onNavigateToCreateList) })
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // User avatar with dropdown menu
                Box {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { viewModel.toggleMenu() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User menu",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = uiState.showMenu,
                        onDismissRequest = { viewModel.dismissMenu() }
                    ) {
                        DropdownMenuItem(
                            text = { Text(uiState.userName ?: "Me") },
                            onClick = {
                                viewModel.dismissMenu()
                                onNavigateToProfile()
                            },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Lists") },
                            onClick = {
                                viewModel.dismissMenu()
                                onNavigateToListsOverview()
                            },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Projects") },
                            onClick = {
                                viewModel.dismissMenu()
                                onNavigateToProjects()
                            },
                            leadingIcon = { Icon(Icons.Default.FolderOpen, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Favorites") },
                            onClick = {
                                viewModel.dismissMenu()
                                onNavigateToFavorites()
                            },
                            leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null) }
                        )
                        if (!uiState.isPro) {
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Upgrade to Pro") },
                                onClick = {
                                    viewModel.dismissMenu()
                                    onNavigateToPaywall()
                                },
                                leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Filter pill with dropdown
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { viewModel.toggleFilterMenu() }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.filterLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = uiState.showFilterMenu,
                        onDismissRequest = { viewModel.dismissFilterMenu() }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All") },
                            onClick = { viewModel.selectAllFilter() },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) }
                        )
                        if (uiState.projects.isNotEmpty()) {
                            HorizontalDivider()
                            uiState.projects.forEach { project ->
                                DropdownMenuItem(
                                    text = { Text(project.name) },
                                    onClick = { viewModel.selectProjectFilter(project) },
                                    leadingIcon = { Icon(Icons.Default.FolderOpen, contentDescription = null) }
                                )
                            }
                        }
                        if (uiState.allTaskLists.isNotEmpty()) {
                            HorizontalDivider()
                            uiState.allTaskLists.forEach { taskList ->
                                DropdownMenuItem(
                                    text = { Text(taskList.name) },
                                    onClick = {
                                        viewModel.dismissFilterMenu()
                                        onNavigateToListDetail(taskList.id)
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = taskList.icon.icon,
                                            contentDescription = null
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Gradient ellipsis button with menu
                Box {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(FluxGradient)
                            .clickable { viewModel.toggleEllipsisMenu() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "More options",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = uiState.showEllipsisMenu,
                        onDismissRequest = { viewModel.dismissEllipsisMenu() }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Clear Completed") },
                            onClick = { viewModel.clearCompleted() }
                        )
                    }
                }
            }

            // Content
            if (uiState.allTaskLists.isEmpty() && !uiState.isLoading) {
                EmptyState(
                    title = "No Lists Yet",
                    subtitle = "Create your first list to start organizing your tasks.",
                    actionLabel = "Create a List",
                    onAction = { viewModel.checkCanCreateList(onNavigateToCreateList) }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.taskLists, key = { it.id }) { taskList ->
                        TaskListCard(
                            taskList = taskList,
                            items = uiState.listItems[taskList.id] ?: emptyList(),
                            sharedUsers = uiState.sharedUsers[taskList.id] ?: emptyList(),
                            onCardClick = { onNavigateToListDetail(taskList.id) },
                            onToggleItem = { item -> viewModel.toggleItem(item) },
                            onAddItem = { onNavigateToListDetail(taskList.id) }
                        )
                    }
                }
            }
        }
    }
}
