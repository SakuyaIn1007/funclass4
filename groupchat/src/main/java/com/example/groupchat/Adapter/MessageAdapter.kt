package com.example.groupchat.Adapter

import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.groupchat.Message
import com.example.groupchat.databinding.ItemGroupchatMessageSendBinding
import com.example.groupchat.databinding.ItemGroupchatMessageRecievedBinding

class MessageAdapter(private val messages: List<Message>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    companion object {
        private const val VIEW_TYPE_SENT = 1
        private const val VIEW_TYPE_RECEIVED = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isSentByUser) {
            VIEW_TYPE_SENT
        } else {
            VIEW_TYPE_RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return if (viewType == VIEW_TYPE_SENT) {
            val binding= ItemGroupchatMessageSendBinding.inflate(LayoutInflater.from(parent.context),parent,false)
            SentMessageViewHolder(binding)
        } else {
            val binding= ItemGroupchatMessageRecievedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ReceivedMessageViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        if (holder is SentMessageViewHolder) {
            holder.bind(message)
        } else if (holder is ReceivedMessageViewHolder) {
            holder.bind(message)
        }
    }

    override fun getItemCount(): Int {
        if(messages==null){
            return 0
        }
        return messages.size
    }


    inner class SentMessageViewHolder(binding: ItemGroupchatMessageSendBinding) : RecyclerView.ViewHolder(binding.root) {
        private val tvMessage= binding.tvMessage
        private val avatarMessage=binding.messageAvatar
        fun bind(message: Message) {
            tvMessage.text = message.tvMessage
            //头像
            Glide.with(itemView.context)
                .load(message.avatarUrl)
                .apply(RequestOptions().transform(CircleCrop()))
                .into(avatarMessage)
        }
    }

    inner class ReceivedMessageViewHolder(binding: ItemGroupchatMessageRecievedBinding) : RecyclerView.ViewHolder(binding.root) {
        private val tvMessage= binding.tvMessage
        private val avatarMessage=binding.messageAvatar
        private val tvName=binding.groupchatMessageName
        fun bind(message: Message) {
            tvName.text=message.senderName
            tvMessage.text = message.tvMessage
            //头像
            Glide.with(itemView.context)
                .load(message.avatarUrl)
                .apply(RequestOptions().transform(CircleCrop()))
                .into(avatarMessage)
        }
    }
}