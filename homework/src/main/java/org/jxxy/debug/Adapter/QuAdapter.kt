import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import org.jxxy.debug.Entity.CuoTiEntity
import org.jxxy.debug.R
import org.jxxy.debug.databinding.CuitiItemBinding

class QuAdapter : ListAdapter<CuoTiEntity, QuAdapter.QuViewHolder>(DiffCallback()) {

    inner class QuViewHolder(private val binding: CuitiItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(question: CuoTiEntity) {
            binding.apply {
                textView.text = when (question.quType) {
                    "1" -> "语文"
                    "2"-> "数学"
                    "3"-> "英语"
                    else -> "科学"
                }
                textQuestion.text = question.quContent
                textCorrectAnswer.text = "正确答案: +$question.quAnswer"
                textUserAnswer.text = "用户答案: +$question.peoAnswer"
                textAnalysis.text = "问题分析: +$question.anaysisQu"
            }
        }
    }

    // 创建ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuViewHolder {
        val binding = CuitiItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return QuViewHolder(binding)
    }

    // 绑定ViewHolder的数据
    override fun onBindViewHolder(holder: QuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    // DiffUtil.ItemCallback用于比较数据是否发生变化
    class DiffCallback : DiffUtil.ItemCallback<CuoTiEntity>() {
        override fun areItemsTheSame(oldItem: CuoTiEntity, newItem: CuoTiEntity): Boolean {
            return oldItem === newItem
        }

        override fun areContentsTheSame(oldItem: CuoTiEntity, newItem: CuoTiEntity): Boolean {
            return oldItem == newItem
        }
    }
}