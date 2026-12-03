
package com.example.bugtracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bugtracker.ui.viewmodel.IssueViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BugTrackerScreen(
    viewModel: IssueViewModel
) {

    val issues by viewModel.issues
        .collectAsStateWithLifecycle()

    val title by viewModel.title
        .collectAsStateWithLifecycle()

    val description by viewModel.description
        .collectAsStateWithLifecycle()

    val priority by viewModel.priority
        .collectAsStateWithLifecycle()

    val status by viewModel.status
        .collectAsStateWithLifecycle()

    val editingId by viewModel.editingId
        .collectAsStateWithLifecycle()

    var priorityExpanded by remember {
        mutableStateOf(false)
    }

    var statusExpanded by remember {
        mutableStateOf(false)
    }

    val priorities = listOf(
        "LOW",
        "MEDIUM",
        "HIGH",
        "CRITICAL"
    )

    val statuses = listOf(
        "OPEN",
        "IN PROGRESS",
        "RESOLVED"
    )

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text("Bug Tracker")
                },
                actions = {
                    TextButton(
                        onClick = {
                            viewModel.syncNow()
                        }
                    ) {
                        Text("Sync")
                    }
                }
            )
        }

    ) { padding ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .imePadding(),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            item {

                Text(
                    text = if (editingId == null)
                        "Report a Bug"
                    else
                        "Edit Bug",

                    style =
                        MaterialTheme.typography.headlineSmall
                )
            }

            item {

                OutlinedTextField(
                    value = title,
                    onValueChange =
                        viewModel::setTitle,

                    label = {
                        Text("Bug Title")
                    },

                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {

                OutlinedTextField(

                    value = description,

                    onValueChange =
                        viewModel::setDescription,

                    label = {
                        Text("Bug Description")
                    },

                    minLines = 3,

                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {

                Box {

                    OutlinedButton(
                        onClick = {
                            priorityExpanded = true
                        }
                    ) {
                        Text("Priority: $priority")
                    }

                    DropdownMenu(

                        expanded = priorityExpanded,

                        onDismissRequest = {
                            priorityExpanded = false
                        }

                    ) {

                        priorities.forEach { option ->

                            DropdownMenuItem(

                                text = {
                                    Text(option)
                                },

                                onClick = {

                                    viewModel.setPriority(
                                        option
                                    )

                                    priorityExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (editingId != null) {

                item {

                    Box {

                        OutlinedButton(
                            onClick = {
                                statusExpanded = true
                            }
                        ) {
                            Text("Status: $status")
                        }

                        DropdownMenu(

                            expanded = statusExpanded,

                            onDismissRequest = {
                                statusExpanded = false
                            }

                        ) {

                            statuses.forEach { option ->

                                DropdownMenuItem(

                                    text = {
                                        Text(option)
                                    },

                                    onClick = {

                                        viewModel.setStatus(
                                            option
                                        )

                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {

                Button(

                    onClick = {
                        viewModel.saveIssue()
                    },

                    enabled = title.isNotBlank() &&
                            description.isNotBlank(),

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text(
                        if (editingId == null)
                            "Create Ticket"
                        else
                            "Update Ticket"
                    )
                }
            }

            if (editingId != null) {

                item {

                    OutlinedButton(

                        onClick = {
                            viewModel.clearForm()
                        },

                        modifier = Modifier.fillMaxWidth()

                    ) {
                        Text("Cancel Editing")
                    }
                }
            }

            item {

                HorizontalDivider()

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    "Reported Bugs (${issues.size})",
                    style =
                        MaterialTheme.typography.titleLarge
                )
            }

            if (issues.isEmpty()) {

                item {
                    Text("No bugs reported yet.")
                }
            }

            items(
                items = issues,
                key = { it.id }
            ) { issue ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            issue.title,
                            style =
                                MaterialTheme.typography.titleLarge
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        Text(issue.description)

                        Text("Priority: ${issue.priority}")

                        Text("Status: ${issue.status}")

                        Text(
                            if (issue.dirty)
                                "Synchronization: Pending"
                            else
                                "Synchronization: Synced",

                            color =
                                if (issue.dirty)
                                    MaterialTheme
                                        .colorScheme.tertiary
                                else
                                    MaterialTheme
                                        .colorScheme.primary
                        )

                        Row {

                            TextButton(
                                onClick = {
                                    viewModel.editIssue(issue)
                                }
                            ) {
                                Text("Edit")
                            }

                            TextButton(
                                onClick = {
                                    viewModel.deleteIssue(
                                        issue.id
                                    )
                                }
                            ) {

                                Text(
                                    "Delete",
                                    color =
                                        MaterialTheme
                                            .colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
