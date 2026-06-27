package com.example.groupchat.Adapter

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions
import com.example.groupchat.Contact
import com.example.groupchat.Message
import com.example.groupchat.R
import com.example.groupchat.databinding.ItemChatBinding
import com.example.groupchat.pojo.ChatsResponse
import com.google.gson.Gson
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ContactAdapter(private var contacts: List<Contact>,
                     private val listener: OnGroupChatClickListener,
                    private val context: Context
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {
        private lateinit var binding: ItemChatBinding
        private val baseurl = "47.121.185.247"
        private var selectedPosition: Int = -1
    interface OnGroupChatClickListener {
        fun onGroupChatClick(groupChat:Contact)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        binding= ItemChatBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[position]
        holder.tvName.text=contact.name
        holder.ivAvatar.text = contact.iconGroup?.firstOrNull().toString()
        if (position == selectedPosition) {
            holder.itemView.setBackgroundColor(holder.itemView.context.getColor(R.color.selected_background)) // 设置选中背景颜色
        } else {
            holder.itemView.setBackgroundColor(holder.itemView.context.getColor(R.color.default_background)) // 设置默认背景颜色
        }
        holder.itemView.setOnClickListener {
            // 先记录当前位置
            val previousPosition = selectedPosition
            selectedPosition = holder.adapterPosition // 更新选中位置

            // 如果之前选中的项不等于当前项
            if (previousPosition != RecyclerView.NO_POSITION && previousPosition != selectedPosition) {
                notifyItemChanged(previousPosition) // 更新之前选中的项
            }
            notifyItemChanged(selectedPosition) // 更新当前选中的项

            listener.onGroupChatClick(contact)
        }
        getLatestMessage(contact.groupId.toString(), holder)
    }

    override fun getItemCount(): Int {
        if(contacts==null){
            return 0
        }
        return contacts.size
    }
    inner class ContactViewHolder(binding: ItemChatBinding) : RecyclerView.ViewHolder(binding.root) {
        val tvName = binding.tvName
        val ivAvatar=binding.text
        val tvHistory=binding.tvHistory
        val tvTime=binding.tvTime
        init {
            itemView.setOnClickListener {
                listener.onGroupChatClick(contacts[adapterPosition])
            }
        }
    }
    fun updateContacts(newContacts: List<Contact>) {
        contacts = newContacts
        notifyDataSetChanged()
    }
    private fun getLatestMessage(groupId: String?, holder: ContactViewHolder) {
        if (groupId == null) return

        val url = HttpUrl.Builder()
            .scheme("http")
            .host(baseurl)
            .port(8888)
            .addEncodedPathSegment("chat")
            .addEncodedPathSegment("getGroupChats")
            .addQueryParameter("classId", groupId)
            .build()

        val sharedPreferences = binding.root.context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences.getString("token", null)
        val client=OkHttpClient()
        val request = Request.Builder()
            .url(url)
            .get()
            .header("satoken", token ?: "")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                // handle failure
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (response.isSuccessful) {
                        val resBody = response.body?.string()
                        val gsons = Gson()
                        val chatsResponse = gsons.fromJson(resBody, ChatsResponse::class.java)
                        val latestMessage = chatsResponse.data.chats.lastOrNull()

                        if (latestMessage != null) {
                            val messageText = latestMessage.message
                            val messageTime = formatDateToISO8601(latestMessage.time)// 格式化时间
                            Log.e("love2","$messageText,$messageTime")

                            // 更新 UI 必须在主线程上进行
                            (context as? Activity)?.runOnUiThread {
                                holder.tvHistory.text = messageText
                                holder.tvTime.text = formatTimeAgo(messageTime)
                            }
                        }
                    }
                }
            }
        })
    }
    private fun formatTimeAgo(isoTime: String): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")

        return try {
            val date = dateFormat.parse(isoTime) ?: return isoTime
            val now = Date()
            val diff = now.time - date.time
            val seconds = diff / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val days = hours / 24

            when {
                days > 1 -> SimpleDateFormat("MM月dd日", Locale.getDefault()).format(date)
                days == 1L -> "昨天"
                hours > 0 -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
                else -> "刚刚"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            isoTime
        }
    }
    private fun formatDateToISO8601(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(date)
    }
}
