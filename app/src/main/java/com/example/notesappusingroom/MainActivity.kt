package com.example.notesappusingroom

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notesappusingroom.data.Note
import com.example.notesappusingroom.data.NoteDatabase
import com.example.notesappusingroom.databinding.ActivityMainBinding
import com.example.notesappusingroom.repository.NoteRepository
import com.example.notesappusingroom.ui.NoteAdapter
import com.example.notesappusingroom.ui.NoteDialog
import com.example.notesappusingroom.ui.NoteViewModel
import com.example.notesappusingroom.ui.NoteViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        // Setup DB, Repository, ViewModel
        val dao = NoteDatabase.getDatabase(applicationContext).noteDao()
        val repo = NoteRepository(dao)
        val vmFactory = NoteViewModelFactory(repo)
        val viewModel = ViewModelProvider(this, vmFactory)[NoteViewModel::class.java]


        adapter = NoteAdapter { note, action ->
            // action: "edit" or "delete"
            if (action == "delete") viewModel.delete(note)
            else if (action == "edit") showEditDialog(note, viewModel)
        }


        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter


        // Observe notes (using lifecycleScope to collect StateFlow)
        lifecycleScope.launch {
            viewModel.notes.collect { list ->
                adapter.submitList(list)
            }
        }


        binding.fabAdd.setOnClickListener {
            showAddDialog(viewModel)
        }
    }

    private fun showAddDialog(viewModel: NoteViewModel) {
        val dialog = NoteDialog.createAdd(this) { title, content ->
            val note = Note(title = title, content = content)
            viewModel.insert(note)
        }
        dialog.show()
    }


    private fun showEditDialog(note: Note, viewModel: NoteViewModel) {
        val dialog = NoteDialog.createEdit(this, note) { id, title, content ->
            val updated = note.copy(title = title, content = content)
            viewModel.update(updated)
        }
        dialog.show()
    }
}