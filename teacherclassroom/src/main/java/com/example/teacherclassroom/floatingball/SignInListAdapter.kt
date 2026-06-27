package com.example.teacherclassroom.floatingball

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.teacherclassroom.R

class SignInListAdapter(private val signInMessages: List<String>) :
    RecyclerView.Adapter<SignInListAdapter.SignInViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SignInViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.checkinresult_item, parent, false)
        return SignInViewHolder(view)
    }

    override fun onBindViewHolder(holder: SignInViewHolder, position: Int) {
        holder.bind(signInMessages[position])
    }

    override fun getItemCount(): Int {
        if(signInMessages==null){
            return 0
        }
        return signInMessages.size
    }

    inner class SignInViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val checkInNameTextView: TextView = itemView.findViewById(R.id.tv_CheckIntName)
        private val studentCheckInResultTextView: TextView = itemView.findViewById(R.id.tv_StudentCheckInResult)

        fun bind(message: String) {
            val parts = message.split(":")
            if (parts.size == 2) {
                checkInNameTextView.text = parts[0]
                studentCheckInResultTextView.text = parts[1]
                studentCheckInResultTextView.setTextColor(ContextCompat.getColor(itemView.context, R.color.correct_answer_color))
            } else {
                checkInNameTextView.text = message
                studentCheckInResultTextView.text = "未定义状态"
            }
        }
    }
}
