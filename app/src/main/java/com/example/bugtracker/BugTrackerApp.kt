
package com.example.bugtracker

import android.app.Application
import androidx.room.Room
import com.example.bugtracker.data.local.BugDatabase
import com.example.bugtracker.data.remote.RetrofitClient
import com.example.bugtracker.data.repository.IssueRepository

class BugTrackerApp : Application() {

    val database by lazy {

        Room.databaseBuilder(
            applicationContext,
            BugDatabase::class.java,
            "bug_tracker.db"
        ).build()
    }

    val repository by lazy {

        IssueRepository(
            database.issueDao(),
            RetrofitClient.api
        )
    }
}
