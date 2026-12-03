
package com.example.bugtracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.bugtracker.BugTrackerApp
import com.example.bugtracker.data.local.IssueEntity
import com.example.bugtracker.worker.scheduleIssueSync
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IssueViewModel(
    application: Application,
    private val savedState: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository =
        (application as BugTrackerApp).repository

    val issues = repository.issues.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val title =
        savedState.getStateFlow("title", "")

    val description =
        savedState.getStateFlow("description", "")

    val priority =
        savedState.getStateFlow("priority", "MEDIUM")

    val status =
        savedState.getStateFlow("status", "OPEN")

    val editingId =
        savedState.getStateFlow<String?>(
            "editingId", null
        )
    init {
        syncNow()
    }
    fun setTitle(value: String) {
        savedState["title"] = value.take(1000)
    }

//    fun setTitle(value: String) {
//        savedState["title"] = value
//    }

    fun setDescription(value: String) {
        savedState["description"] = value
    }

    fun setPriority(value: String) {
        savedState["priority"] = value
    }

    fun setStatus(value: String) {
        savedState["status"] = value
    }

    fun editIssue(issue: IssueEntity) {

        savedState["editingId"] = issue.id
        savedState["title"] = issue.title
        savedState["description"] = issue.description
        savedState["priority"] = issue.priority
        savedState["status"] = issue.status
    }

    fun clearForm() {

        savedState["editingId"] = null
        savedState["title"] = ""
        savedState["description"] = ""
        savedState["priority"] = "MEDIUM"
        savedState["status"] = "OPEN"
    }

    fun saveIssue() {

        val currentTitle = title.value.trim()
        val currentDescription = description.value.trim()
        val currentPriority = priority.value
        val currentStatus = status.value
        val id = editingId.value

        if (
            currentTitle.isBlank() ||
            currentDescription.isBlank()
        ) return

        viewModelScope.launch {

            if (id == null) {

                repository.create(
                    currentTitle,
                    currentDescription,
                    currentPriority
                )

            } else {

                repository.update(
                    id,
                    currentTitle,
                    currentDescription,
                    currentPriority,
                    currentStatus
                )
            }

            clearForm()
            syncNow()
        }
    }

    fun deleteIssue(id: String) {

        viewModelScope.launch {

            repository.delete(id)

            if (editingId.value == id) {
                clearForm()
            }

            syncNow()
        }
    }

    fun syncNow() {

        scheduleIssueSync(
            getApplication<Application>()
        )
    }
}
