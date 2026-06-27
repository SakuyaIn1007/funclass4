package com.example.thelesson.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.thelesson.R

data class Comment(val name: String, val content: String)
class CommunicateAdapter(private val comments: List<Comment>) : RecyclerView.Adapter<CommunicateAdapter.CommentViewHolder>() {

    class CommentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.tv_CommentName)
        val contentTextView: TextView = view.findViewById(R.id.tv_CommentContent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = comments[position]
        holder.nameTextView.text = "${comment.name}"+":"
        if (comment.content=="给老师点了一个赞\uD83D\uDC4D"){
            holder.contentTextView.text = comment.content
            holder.contentTextView.setTextColor(holder.itemView.context.getColor(R.color.red))
        }else if (comment.content=="举手\uD83D\uDE4B\u200D"){
            holder.contentTextView.text = comment.content
            holder.contentTextView.setTextColor(holder.itemView.context.getColor(R.color.yellow))
        }else{
            holder.contentTextView.text = comment.content
            holder.contentTextView.setTextColor(holder.itemView.context.getColor(R.color.white))
        }
    }

    override fun getItemCount(): Int {
        if(comments==null){
            return 0
        }
        return comments.size
    }

    fun addComment(comment: Comment) {
        (comments as MutableList).add(comment)
        notifyItemInserted(comments.size - 1)
    }

}
