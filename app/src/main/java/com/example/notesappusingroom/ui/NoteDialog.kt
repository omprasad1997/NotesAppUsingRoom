package com.example.notesappusingroom.ui

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import com.example.notesappusingroom.data.Note
import com.example.notesappusingroom.databinding.DialogNoteBinding

object NoteDialog {
    fun createAdd(context: Context, onSave: (String, String) -> Unit): Dialog {
        val binding = DialogNoteBinding.inflate(LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(context)
            .setTitle("Add Note")
            .setView(binding.root)
            .setPositiveButton("Save") { _, _ ->
                val title = binding.etTitle.text.toString().trim()
                val content = binding.etContent.text.toString().trim()
                if (title.isNotEmpty() || content.isNotEmpty()) onSave(title, content)
            }
            .setNegativeButton("Cancel", null)
            .create()
        return dialog
    }

    fun createEdit(context: Context, note: Note, onSave: (Int, String, String) -> Unit): Dialog {
        val binding = DialogNoteBinding.inflate(LayoutInflater.from(context))
        binding.etTitle.setText(note.title)
        binding.etContent.setText(note.content)
        val dialog = AlertDialog.Builder(context)
            .setTitle("Edit Note")
            .setView(binding.root)
            .setPositiveButton("Update") { _, _ ->
                val title = binding.etTitle.text.toString().trim()
                val content = binding.etContent.text.toString().trim()
                onSave(note.id, title, content)
            }
            .setNegativeButton("Cancel", null)
            .create()
        return dialog
    }
}