package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Child
import com.example.data.AppRepository
import com.example.data.ParentPrefs
import com.example.data.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppState {
    object ChildSelect : AppState
    data class ChildDashboard(val child: Child) : AppState
    object PinUnlock : AppState
    object ParentPanel : AppState
}

class TaskViewModel(
    private val repository: AppRepository,
    private val prefs: ParentPrefs
) : ViewModel() {

    private val _currentScreen = MutableStateFlow<AppState>(AppState.ChildSelect)
    val currentScreen: StateFlow<AppState> = _currentScreen.asStateFlow()

    val children: StateFlow<List<Child>> = repository.allChildren
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allTasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    fun navigateTo(state: AppState) {
        _currentScreen.value = state
        _pinError.value = null
    }

    fun verifyAndUnlock(pin: String): Boolean {
        return if (prefs.verifyPin(pin)) {
            _currentScreen.value = AppState.ParentPanel
            _pinError.value = null
            true
        } else {
            _pinError.value = "Hatalı şifre! Lütfen tekrar deneyin."
            false
        }
    }

    fun getParentPin(): String {
        return prefs.getPin()
    }

    fun updateParentPin(oldPin: String, newPin: String): Boolean {
        if (prefs.verifyPin(oldPin)) {
            if (newPin.length >= 4) {
                return prefs.setPin(newPin)
            }
        }
        return false
    }

    fun addChild(name: String, avatar: String) {
        viewModelScope.launch {
            repository.insertChild(Child(name = name, avatarEmoji = avatar))
        }
    }

    fun deleteChild(childId: Int) {
        viewModelScope.launch {
            repository.deleteChild(childId)
            // Clean up tasks assigned to this child
            allTasks.value.filter { it.assignedChildId == childId }.forEach { task ->
                repository.deleteTask(task.id)
            }
        }
    }

    fun addTask(
        title: String,
        description: String,
        isTimeFree: Boolean,
        dueDate: String?,
        dueTime: String?,
        assignedChildId: Int? // -1 or null means Everyone
    ) {
        viewModelScope.launch {
            if (assignedChildId == null || assignedChildId == -1) {
                val kids = children.value
                if (kids.isEmpty()) {
                    // Create task for "Everyone" generically if there are no kids yet
                    repository.insertTask(
                        Task(
                            title = title,
                            description = description,
                            isTimeFree = isTimeFree,
                            dueDate = dueDate,
                            dueTime = dueTime,
                            assignedChildId = -1,
                            assignedChildName = "Herkes"
                        )
                    )
                } else {
                    // Create separate copy for each existing child so they can track tasks independently
                    kids.forEach { child ->
                        repository.insertTask(
                            Task(
                                title = title,
                                description = description,
                                isTimeFree = isTimeFree,
                                dueDate = dueDate,
                                dueTime = dueTime,
                                assignedChildId = child.id,
                                assignedChildName = child.name
                            )
                        )
                    }
                }
            } else {
                val childName = children.value.find { it.id == assignedChildId }?.name ?: "Bilinmeyen"
                repository.insertTask(
                    Task(
                        title = title,
                        description = description,
                        isTimeFree = isTimeFree,
                        dueDate = dueDate,
                        dueTime = dueTime,
                        assignedChildId = assignedChildId,
                        assignedChildName = childName
                    )
                )
            }
        }
    }

    fun completeTask(taskId: Int, note: String?) {
        viewModelScope.launch {
            val task = allTasks.value.find { it.id == taskId }
            if (task != null) {
                repository.updateTask(
                    task.copy(
                        isCompleted = true,
                        completionNote = note,
                        completedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }
}

class TaskViewModelFactory(
    private val repository: AppRepository,
    private val prefs: ParentPrefs
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository, prefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
