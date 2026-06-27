package org.jxxy.debug.notebook.markdown
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.recyclerview.widget.RecyclerView
import io.noties.markwon.Markwon
import org.jxxy.debug.databinding.ItemMarkdownEditingBinding
import org.jxxy.debug.databinding.ItemMarkdownRenderedBinding
import org.jxxy.debug.notebook.MarkdownLine


class MarkdownAdapter(
    private val lines: MutableList<MarkdownLine>,
    private val markwon: Markwon
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var editingPosition: Int? = null
    lateinit var editingHolder:EditingViewHolder

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_RENDERED -> {
                val binding = ItemMarkdownRenderedBinding.inflate(inflater, parent, false)
                RenderedViewHolder(binding)
            }
            VIEW_TYPE_EDITING -> {
                val binding = ItemMarkdownEditingBinding.inflate(inflater, parent, false)
                EditingViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val line = lines[position]
        when (holder.itemViewType) {
            VIEW_TYPE_RENDERED -> {
                val renderedHolder = holder as RenderedViewHolder
                renderedHolder.bind(line)
            }
            VIEW_TYPE_EDITING -> {
                editingHolder = holder as EditingViewHolder
                editingHolder.bind(line)
                editingHolder.binding.editingEditText.setOnEditorActionListener { _, actionId, _ ->
                    if (actionId == EditorInfo.IME_ACTION_DONE) {
                        editingHolder.saveEditedText()
                        true
                    } else {
                        false
                    }
                }
                editingHolder.binding.editingEditText.setOnKeyListener { _, keyCode, event ->
                    if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                        editingHolder.saveEditedText()
                        addNewLine(position + 1, "") // 传入空文本作为默认值
                        true
                    } else {
                        false
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        if(lines==null){
            return 0
        }
        return lines.size
    }


    override fun getItemViewType(position: Int): Int {
        return if (position == editingPosition) VIEW_TYPE_EDITING else VIEW_TYPE_RENDERED
    }

    fun startEditing(position: Int) {
        editingPosition?.let {
            if (it != position) {
                editingHolder.saveEditedText()
            }
            lines[it].isEditing = false
            notifyItemChanged(it)
        }
        editingPosition = position
        lines[position].isEditing = true
        notifyItemChanged(position)
    }

    fun addNewLine(position: Int, text: String) {
        lines.add(position, MarkdownLine(text))
        notifyItemInserted(position)
        startEditing(position)
    }

    fun finishEditing() {
        editingPosition?.let {
            editingHolder.saveEditedText()
            lines[it].isEditing = false
            notifyItemChanged(it)
            editingPosition = null
        }
    }


    inner class RenderedViewHolder(val binding: ItemMarkdownRenderedBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(line: MarkdownLine) {
            markwon.setMarkdown(binding.renderedTextView, line.markdownText)
            binding.root.setOnClickListener {
                startEditing(adapterPosition)
            }
        }
    }

    inner class EditingViewHolder(val binding: ItemMarkdownEditingBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.editingEditText.setOnClickListener {
                // Do nothing to keep editing state
            }
        }

        fun bind(line: MarkdownLine) {
            binding.editingEditText.setText(line.markdownText)
        }

        fun saveEditedText() {
            val editedText = binding.editingEditText.text.toString() // 获取编辑框中的最新文本内容
            editingPosition?.let {
                lines[it] = MarkdownLine(editedText)
                notifyItemChanged(it)
            }
        }
    }

    companion object {
        private const val VIEW_TYPE_RENDERED = 0
        private const val VIEW_TYPE_EDITING = 1
    }
}
