import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.jxxy.debug.Entity.Information
import org.jxxy.debug.Entity.Notice
import org.jxxy.debug.R
import java.text.SimpleDateFormat
import java.util.Locale

class InformationAdapter( private var informationList: List<Notice>,val itemClickListener: (Notice) -> Unit) :
    RecyclerView.Adapter<InformationAdapter.InformationViewHolder>() {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newList: List<Notice>) {
        informationList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InformationViewHolder  {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.inform_item_2, parent, false)
        return InformationViewHolder (itemView)
    }

    override fun onBindViewHolder(holder: InformationViewHolder , position: Int) {
        val currentInfo = informationList[position]
        holder.bind(currentInfo)
        holder.itemView.setOnClickListener { itemClickListener(currentInfo) }
    }

    override fun getItemCount(): Int {
        if(informationList==null){
            return 0
        }
        return informationList.size
    }
    inner class InformationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val typeTextView: TextView = itemView.findViewById(R.id.textView10)
        private val teacherTextView: TextView = itemView.findViewById(R.id.tc_name)
        private val dateTextView: TextView = itemView.findViewById(R.id.releaseTime)

        fun bind(info: Notice) {
            typeTextView.text = info.noticeType+":"+info.noticeTitle
            teacherTextView.text = info.teacherName
            dateTextView.text =dateFormat.format(info.startTime)
        }
    }

}