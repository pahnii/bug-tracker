
package com.example.bugtracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "issues")
data class IssueEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val priority: String,
    val status: String,
    val createdAt: Long,
    val dirty: Boolean = true,
    val deleted: Boolean = false,
    val localVersion: Long = 1,
    val serverRevision: Long? = null
)
