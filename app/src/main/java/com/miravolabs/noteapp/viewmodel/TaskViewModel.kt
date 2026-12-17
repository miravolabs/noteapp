package com.miravolabs.noteapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miravolabs.noteapp.data.local.database.AppDatabase
import com.miravolabs.noteapp.data.local.database.entity.TaskItem
import com.miravolabs.noteapp.data.local.datastore.notesAppDateStore
import com.miravolabs.noteapp.data.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    val sortTaskStateFlow: StateFlow<Int>
    val tasksList: StateFlow<List<TaskItem>?>

    init {

        val dao = AppDatabase.getDatabase(application).taskDao
        repository = TaskRepository(
            dao = dao,
            dataStore = application.notesAppDateStore
        )

        sortTaskStateFlow = repository.sortTaskFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )

        tasksList = sortTaskStateFlow
            .flatMapLatest { sortOrder ->
                repository.getTasksSorted(sortOrder)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
    }

    fun updateSortTask(sort: Int){
        viewModelScope.launch {
            repository.savedSortTask(sort)
        }
    }

    fun addTask(name: String) {
        viewModelScope.launch {
            val task = TaskItem(
                taskName = name,
                createdAt = getCurrentTime()
            )
            repository.addTask(task)
        }
    }

    fun toggleTaskStatus(task: TaskItem) {
        viewModelScope.launch {
            val updatedTask = task.copy(isDone = !task.isDone)
            repository.updateTask(updatedTask)
        }
    }

    private var recentlyDeletedTask: TaskItem? = null

    fun deleteTask(task: TaskItem) {
        recentlyDeletedTask = task
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun undoDelete() {
        recentlyDeletedTask?.let { task ->
            viewModelScope.launch {
                repository.addTask(task)
                recentlyDeletedTask = null
            }
        }
    }

    private fun getCurrentTime(): String {
        return SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.ENGLISH).format(Date())
    }
}
