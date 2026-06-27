import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.RadioButton
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import org.jxxy.debug.Entity.Question
import org.jxxy.debug.databinding.QuestionItemBinding
interface OnClickListener {
    fun onClick(question: Question)
}

class ExamQuestionAdapter(private val onClickListener: OnClickListener) :
    ListAdapter<Question, ExamQuestionAdapter.QuestionViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionViewHolder {
        val binding = QuestionItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return QuestionViewHolder(binding, onClickListener)
    }

    override fun onBindViewHolder(holder: QuestionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class QuestionViewHolder(
        private val binding: QuestionItemBinding,
        private val onClickListener: OnClickListener
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(question: Question) {
            binding.tvQuestionText.text = question.text
            binding.radioGroupAnswers.removeAllViews()
            question.options.forEachIndexed { index, option ->
                val radioButton = RadioButton(itemView.context)
                radioButton.text = option
                binding.radioGroupAnswers.addView(radioButton)
            }
            binding.root.setOnClickListener {
                onClickListener.onClick(question)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Question>() {
        override fun areItemsTheSame(oldItem: Question, newItem: Question): Boolean {
            return oldItem === newItem || oldItem.text == newItem.text
        }

        override fun areContentsTheSame(oldItem: Question, newItem: Question): Boolean {
            return oldItem == newItem
        }
    }

    interface OnClickListener {
        fun onClick(question: Question)
    }
}