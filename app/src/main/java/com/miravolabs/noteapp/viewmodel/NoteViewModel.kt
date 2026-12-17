package com.miravolabs.noteapp.viewmodel

import android.app.Application
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miravolabs.noteapp.data.local.database.AppDatabase
import com.miravolabs.noteapp.data.local.database.entity.NoteItem
import com.miravolabs.noteapp.data.local.datastore.notesAppDateStore
import com.miravolabs.noteapp.data.repository.NoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class)
class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository
    val sortNoteStateFlow: StateFlow<Int>

    val notesList : StateFlow<List<NoteItem>?>

    val searchQuery = MutableStateFlow("")

    init {
        val dao = AppDatabase.getDatabase(application).noteDao
        repository = NoteRepository(
            dao = dao,
            dataStore = application.notesAppDateStore
        )

        sortNoteStateFlow = repository.sortNoteFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )

        notesList = combine(searchQuery, sortNoteStateFlow) { query , sortOrder ->
            Pair(query.trim(), sortOrder)
        }.flatMapLatest { (query, sortOrder) ->
            if(query.isBlank()){
                repository.getNotesSorted(sortOrder)
            } else {
                repository.searchNotes(query)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    }

    fun updateSortNote(sort: Int){
        viewModelScope.launch {
            repository.savedSortNote(sort)
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun addNote(title: String, details: String){
        viewModelScope.launch {
            val note = NoteItem(
                title = title,
                details = details,
                isPinned = false,
                createdAt = getCurrentTime(),
                updatedAt = getCurrentTime()
            )
            repository.addNote(note)
        }
    }

    fun updateNote(note: NoteItem, newTitle: String, newDetails: String){
        viewModelScope.launch {
            val updatedNote = note.copy(
                title = newTitle,
                details = newDetails,
                updatedAt = getCurrentTime()
            )
            repository.updateNote(updatedNote)
        }
    }

    fun togglePinnedStatus(note: NoteItem){
        viewModelScope.launch {
           val updatedNote = note.copy(isPinned = !note.isPinned)
            repository.updateNote(updatedNote)
        }
    }

    private var recentlyDeletedNote: NoteItem? = null

    fun deleteNote(note: NoteItem){
        recentlyDeletedNote = note
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    fun undoDelete(){
        recentlyDeletedNote?.let { note ->
            viewModelScope.launch {
                repository.addNote(note)
                recentlyDeletedNote = null
            }
        }
    }

    private fun getCurrentTime(): String {
        return SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.ENGLISH).format(Date())
    }

}
