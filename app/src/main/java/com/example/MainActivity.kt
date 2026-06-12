package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.ParentPrefs
import com.example.ui.AppNavigationWrapper
import com.example.ui.TaskViewModel
import com.example.ui.TaskViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = Room.databaseBuilder(
        applicationContext,
        AppDatabase::class.java,
        "child_task_db"
    ).fallbackToDestructiveMigration().build()

    val repository = AppRepository(database)
    val prefs = ParentPrefs(applicationContext)

    val viewModel = ViewModelProvider(
        this,
        TaskViewModelFactory(repository, prefs)
    )[TaskViewModel::class.java]

    setContent {
      MyApplicationTheme {
        AppNavigationWrapper(viewModel)
      }
    }
  }
}
