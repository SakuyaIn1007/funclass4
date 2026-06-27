package org.jxxy.debug.notebook

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.isGone
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.jxxy.debug.common.data.PreferencesManager
import org.jxxy.debug.databinding.ActivityNoteBinding
import org.jxxy.debug.notebook.markdown.MarkdownAdapter
import org.jxxy.debug.notebook.pojo.Note
import org.jxxy.debug.notebook.viewmodel.NotebookViewModel
import io.noties.markwon.Markwon
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class NotebookActivity : BaseActivity(), NotesAdapter.OnItemClickListener {

    private lateinit var binding: ActivityNoteBinding

    private lateinit var notesAdapter: NotesAdapter

    private lateinit var markdownAdapter: MarkdownAdapter

    private val markdownLines = ArrayList<MarkdownLine>()

    private var nowNoteId=-1

    private var items = ArrayList<Note>()

    private lateinit var markwon: io.noties.markwon.Markwon

    private lateinit var viewModel: NotebookViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = PreferencesManager(this)
        viewModel = ViewModelProvider(this, org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(NotebookViewModel::class.java)

        binding.saveButton.visibility= View.GONE
        binding.titleInput.visibility= View.GONE

        notesAdapter = NotesAdapter(items, this)
        binding.recyclerView.adapter = notesAdapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        markwon = Markwon.create(this)
        markdownAdapter = MarkdownAdapter(markdownLines, markwon)
        binding.markdownList.layoutManager = LinearLayoutManager(this)
        binding.markdownList.adapter = markdownAdapter

        setupRecyclerViewTouchListener()

        binding.saveButton.setOnClickListener{
            noteReName()
        }

        binding.imgPlus.setOnClickListener{
            newNote()
        }

        binding.back.setOnClickListener{
            finish()
        }

        observeViewModel()
        viewModel.fetchNotes()
    }

    private fun observeViewModel() {
        viewModel.notes.observe(this) { noteList ->
            items.clear()
            for (note in noteList) {
                items.add(Note(note.noteId, note.noteId, note.noteName, note.ossFileName, note.noteUrl, note.updateTime))
            }
            notesAdapter.notifyDataSetChanged()
        }

        viewModel.markdownContent.observe(this) { content ->
            if (content != null) {
                markdownLines.clear()
                val parsedLines = parseMarkdownToLines(content)
                markdownLines.addAll(parsedLines)
                markdownAdapter.notifyDataSetChanged()

                if(binding.saveButton.isGone){
                    binding.titleInput.visibility= View.VISIBLE
                    binding.saveButton.visibility= View.VISIBLE
                }
            } else {
                Log.e("123321", "Failed to download Markdown content")
            }
        }

        viewModel.event.observe(this) { event ->
            when (event) {
                "rename_success" -> {
                    noteSave()
                }
                "save_success" -> {
                    viewModel.fetchNotes()
                }
                "new_success" -> {
                    viewModel.fetchNotes()
                }
            }
        }
    }

    private fun noteReName(){
        if(nowNoteId==-1){
            return
        }
        viewModel.renameNote(nowNoteId, binding.titleInput.text.toString())
    }

    private fun noteSave() {
        if (nowNoteId == -1) {
            return
        }
        val markdownContent = markdownLinesToString(markdownLines)
        viewModel.saveNote(nowNoteId, binding.titleInput.text.toString(), markdownContent)
    }

    private fun newNote() {
        viewModel.createNewNote()
    }

    override fun onItemClick(item: Note) {
        nowNoteId = item.noteId
        binding.titleInput.setText(item.noteName)
        viewModel.downloadMarkdown(item.noteUrl)
    }

    fun markdownLinesToString(lines: List<MarkdownLine>): String {
        return lines.joinToString(separator = "\n") { it.markdownText }
    }

    fun parseMarkdownToLines(markdown: String): List<MarkdownLine> {
        val lines = markdown.split("\n")
        return lines.map { MarkdownLine(it) }
    }

    private fun setupRecyclerViewTouchListener() {
        binding.markdownList.addOnItemTouchListener(object : RecyclerView.OnItemTouchListener {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                if (e.action == MotionEvent.ACTION_DOWN) {
                    val childView = rv.findChildViewUnder(e.x, e.y)
                    childView?.let {
                        val position = rv.getChildAdapterPosition(it)
                        if (position != RecyclerView.NO_POSITION && position != markdownAdapter.editingPosition) {
                            markdownAdapter.finishEditing()
                        }
                    }
                }
                return false
            }

            override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {}

            override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {}
        })
    }

    private fun checkStoragePermissionsAndSaveFile() {
        val hasPermission = (ContextCompat.checkSelfPermission(this,
            Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)
        if (!hasPermission) {
            ActivityCompat.requestPermissions(this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                REQUEST_WRITE_STORAGE)
        } else {
            saveMarkdownFile()
        }
    }

    private fun saveMarkdownFile() {
        val title = binding.titleInput.text.toString()
        val markdownText = markdownLines.joinToString(separator = "\n") { it.markdownText }
        val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        if (!documentsDir.exists()) {
            documentsDir.mkdirs()
        }
        val file = File(documentsDir, "$title.md")

        try {
            FileOutputStream(file).use { fos ->
                fos.write(markdownText.toByteArray())
            }
            Toast.makeText(this, "File saved: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: IOException) {
            Toast.makeText(this, "Error saving file: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_WRITE_STORAGE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveMarkdownFile()
            } else {
                Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val REQUEST_WRITE_STORAGE = 112
    }
}
