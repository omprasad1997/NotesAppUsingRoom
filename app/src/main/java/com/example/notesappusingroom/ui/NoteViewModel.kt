package com.example.notesappusingroom.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesappusingroom.data.Note
import com.example.notesappusingroom.repository.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(private val repo: NoteRepository) : ViewModel() {
    // Expose notes as StateFlow for UI consumption
    val notes: StateFlow<List<Note>> = repo.allNotes
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    fun insert(note: Note) = viewModelScope.launch { repo.insert(note) }
    fun update(note: Note) = viewModelScope.launch { repo.update(note) }
    fun delete(note: Note) = viewModelScope.launch { repo.delete(note) }
    fun deleteAll() = viewModelScope.launch { repo.deleteAll() }
}