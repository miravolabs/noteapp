package com.miravolabs.noteapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miravolabs.noteapp.data.local.database.entity.TaskItem
import com.miravolabs.noteapp.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel @Inject constructor(
    private val repository: TaskRepository
): ViewModel() {
    val sortTaskStateFlow: StateFlow<Int> = repository.sortTaskFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    val tasksList: StateFlow<List<TaskItem>?> = sortTaskStateFlow
        .flatMapLatest { sortOrder ->
            repository.getTasksSorted(sortOrder)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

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
