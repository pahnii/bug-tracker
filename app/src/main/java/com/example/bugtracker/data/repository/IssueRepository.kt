
package com.example.bugtracker.data.repository

import com.example.bugtracker.data.local.*
import com.example.bugtracker.data.remote.*
import java.util.UUID

class IssueRepository(
    private val dao: IssueDao,
    private val api: IssueApi
) {

    val issues = dao.observeIssues()

    suspend fun create(
        title: String,
        description: String,
        priority: String
    ) {

        dao.save(
            IssueEntity(
                id = UUID.randomUUID().toString(),
                title = title,
                description = description,
                priority = priority,
                status = "OPEN",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun update(
        id: String,
        title: String,
        description: String,
        priority: String,
        status: String
    ) {

        val old = dao.getById(id) ?: return

        dao.save(
            old.copy(
                title = title,
                description = description,
                priority = priority,
                status = status,
                dirty = true,
                localVersion = old.localVersion + 1
            )
        )
    }

    suspend fun delete(id: String) {

        val old = dao.getById(id) ?: return

        dao.save(
            old.copy(
                deleted = true,
                dirty = true,
                localVersion = old.localVersion + 1
            )
        )
    }

    private fun IssueEntity.toPayload() =
        IssuePayload(
            id,
            title,
            description,
            priority,
            status,
            createdAt,
            serverRevision
        )

    suspend fun syncPending() {

        for (issue in dao.getPending()) {

            val response = when {

                issue.deleted ->
                    api.deleteIssue(
                        issue.id,
                        issue.serverRevision
                    )

                issue.serverRevision == null ->
                    api.createIssue(issue.toPayload())

                else ->
                    api.updateIssue(
                        issue.id,
                        issue.toPayload()
                    )
            }

            val updated = dao.markSynced(
                issue.id,
                issue.localVersion,
                response.revision
            )

            if (updated == 1 && issue.deleted) {

                dao.getById(issue.id)?.let {

                    if (!it.dirty && it.deleted) {
                        dao.delete(it)
                    }
                }
            }
        }
    }

    suspend fun pullRemote() {

        for (remote in api.getIssues()) {

            val local = dao.getById(remote.id)

            if (local?.dirty == true) continue

            if (remote.deleted) {

                if (local != null) {
                    dao.delete(local)
                }

            } else {

                dao.save(
                    IssueEntity(
                        id = remote.id,
                        title = remote.title,
                        description = remote.description,
                        priority = remote.priority,
                        status = remote.status,
                        createdAt = remote.createdAt,
                        dirty = false,
                        serverRevision = remote.revision
                    )
                )
            }
        }
    }

    suspend fun synchronize() {
        syncPending()
        pullRemote()
    }
}
