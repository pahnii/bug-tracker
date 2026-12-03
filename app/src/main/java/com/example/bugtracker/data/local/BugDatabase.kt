
package com.example.bugtracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [IssueEntity::class],
    version = 1,
    exportSchema = true
)
abstract class BugDatabase : RoomDatabase() {

    abstract fun issueDao(): IssueDao
}
