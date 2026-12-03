
package com.example.bugtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bugtracker.ui.screens.BugTrackerScreen
import com.example.bugtracker.ui.viewmodel.IssueViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme {

                val issueViewModel: IssueViewModel =
                    viewModel()

                BugTrackerScreen(
                    viewModel = issueViewModel
                )
            }
        }
    }
}
