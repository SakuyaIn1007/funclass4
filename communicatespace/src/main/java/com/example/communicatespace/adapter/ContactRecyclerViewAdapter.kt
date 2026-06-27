package com.example.communicatespace.adapter

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.communicatespace.ItemContact
import com.example.communicatespace.R
import com.example.communicatespace.databinding.ItemForumBinding
import com.example.communicatespace.pojo.CommentData
import com.example.communicatespace.pojo.CommentResponse
import com.example.communicatespace.pojo.GetResponse
import com.example.communicatespace.pojo.SendCommentInfo
import com.example.communicatespace.pojo.SendCommentRequest
import com.google.gson.Gson
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ContactRecyclerViewAdapter(
    list: List<ItemContact>,
    val context: Context
) : RecyclerView.Adapter<ContactRecyclerViewAdapter.ContactViewHolder>() {
    var list: List<ItemContact> = list
    private lateinit var binding:ItemForumBinding
    private lateinit var editContact: EditText
    private val baseurl = "47.121.185.247"
    private lateinit var sendCommentRequest: SendCommentRequest

    private var clickedPositions = mutableSetOf<Int>() // 用于管理每个 item 的点击状态
    class ContactViewHolder(
        binding: ItemForumBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        var headimg=binding.contactAvatar
        var username = binding.contactId
        var releaseTime = binding.contactTopicPublishedTime
        var type = binding.contactTopicType
        var content = binding.contactContent
        var imagePictureView=binding.picture
        var likeNum=null
        var thumbBtn=binding.contactThumb
        var editContact=binding.editContact
        var contactComment=binding.contactComment
        var recyclerView: RecyclerView = binding.recyclerView
        var commentList = ArrayList<SendCommentInfo>()
        var recyclerViewAdapter = CommentRecyclerViewAdapter(commentList)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ContactViewHolder {
        binding= ItemForumBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        editContact = binding.editContact
        // 创建 ViewHolder
        val viewHolder = ContactViewHolder(binding)
        sendCommentRequest= SendCommentRequest(0,"",Date())
        // 初始化评论 RecyclerView
        viewHolder.recyclerView.adapter = viewHolder.recyclerViewAdapter
        viewHolder.recyclerView.layoutManager = LinearLayoutManager(parent.context)

        // 设置 contact_comment 点击事件监听器
        viewHolder.contactComment.setOnClickListener {
            // 点击 contact_comment 后，请求 edit_contact 获取焦点
            viewHolder.editContact.requestFocus()

            // 显示软键盘
            val imm =
                parent.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(viewHolder.editContact, InputMethodManager.SHOW_IMPLICIT)
        }

        return viewHolder
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(
        holder: ContactViewHolder,
        position: Int,
    ) {
        val sharedPreferences =
            binding.root.context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val userName=sharedPreferences.getString("realName","")
        val userId=sharedPreferences.getInt("userId",0)
        val p=itemCount-position-1
        getComment((p+1).toString(),holder)
        val itemContact = list[p]
        holder.content.text=itemContact.content
        holder.username.text = itemContact.username
        holder.releaseTime.text = formatTimeAgo(itemContact.releaseTime)
        holder.type.text = itemContact.type
        holder.imagePictureView.adapter=ImagePictureAdapter(itemContact.imgs)
        holder.imagePictureView.layoutManager=LinearLayoutManager(holder.itemView.context,LinearLayoutManager.HORIZONTAL, false)
        Glide.with(holder.itemView.context)
            .load(itemContact.headimg)
            .apply(RequestOptions().transform(CircleCrop()))
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(holder.headimg)
        // 评论发送逻辑
        holder.contactComment.setOnClickListener {
            val comment = holder.editContact.text.toString().trim()
            if (comment.isNotEmpty()) {
                holder.commentList.add(SendCommentInfo(userName, comment))
                sendCommentRequest.communicationId=p+1
                sendCommentRequest.message=comment
                loadComment(sendCommentRequest)
                holder.recyclerViewAdapter.notifyDataSetChanged()  // 通知 Adapter 数据集发生变化
                holder.recyclerView.scrollToPosition(holder.commentList.size - 1)  // 滚动到最新评论位置
                holder.editContact.text.clear()  // 清空 edit_contact 中的文本
            }
        }
        holder.thumbBtn.setOnClickListener {
            val isClicked = clickedPositions.contains(p)
            if (isClicked) {
                holder.thumbBtn.setText(R.string.love)
                holder.thumbBtn.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.normal))
                clickedPositions.remove(p)
            } else {
                holder.thumbBtn.setText(R.string.hava_love)
                holder.thumbBtn.setTextColor(Color.RED)
                clickedPositions.add(p)
            }
        }

        // 根据点击状态更新颜色
        if (clickedPositions.contains(p)) {
            holder.thumbBtn.setTextColor(Color.RED)
        } else {
            holder.thumbBtn.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.normal))
        }

    }
    fun setList(list: ArrayList<ItemContact>){
        this.list=list
        notifyDataSetChanged()
    }
    fun formatTimeAgo(isoTime: String): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.getDefault())
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")
        val date = dateFormat.parse(isoTime)
        val now = System.currentTimeMillis()
        val diff = now - date.time
        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24

        return when {
            days > 1 -> SimpleDateFormat("MM月dd日 HH:mm", Locale.getDefault()).format(date)
            days == 1L -> "昨天"
            hours > 0 -> "${hours}小时前"
            minutes > 0 -> "${minutes}分钟前"
            else -> "刚刚"
        }
    }
    fun getComment(param:String,holder:ContactViewHolder){
        val client = OkHttpClient()
        val sharedPreferences =
            binding.root.context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences.getString("token", null)
        val url = HttpUrl.Builder()
            .scheme("http")
            .host(baseurl)
            .port(8888)
            .addEncodedPathSegment("discusss")
            .addEncodedPathSegment("acquire")
            .addQueryParameter("communicationId",param)
            .build()
        val request = Request.Builder()
            .url(url)
            .get()
            .header("satoken", token?:"")
            .build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (response.isSuccessful) {
                        val resBody = response.body?.string()
                        Log.d("CommunicateActivity", "Response body: $resBody")
                        val gson=Gson()
                        val responseObject = gson.fromJson(resBody, CommentResponse::class.java)
                        val commentData = responseObject.data
                        val commentInfos=commentData.discusses
                        var updatedList=ArrayList<SendCommentInfo>()
                        if (commentInfos!=null){
                            commentInfos.forEach() {commentInfo ->
                                updatedList.add(SendCommentInfo(commentInfo.realName,commentInfo.message))
                            }
                        }
                        // 在 UI 线程上处理 UI 更新
                        (context as? Activity)?.runOnUiThread {
                            holder.commentList.clear()
                            holder.commentList.addAll(updatedList)
                            holder.recyclerViewAdapter.notifyDataSetChanged()
                        }
                    } else {
                        Log.e("CommunicateActivity", "HTTP error ${response.code}")
                    }
                }
            }
        })
    }
    fun loadComment(comment:SendCommentRequest) {
            // 创建 OkHttpClient 实例
            val client = OkHttpClient()
            val sharedPreferences =
            binding.root.context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
            val token = sharedPreferences.getString("token", null)
            val userId=sharedPreferences.getInt("userId",0)
            // 将评论数据对象转换为 JSON 字符串
            val gson = Gson()
            val requestBody=JSONObject()
            requestBody.put("communicationId",comment.communicationId)
            //requestBody.put("userId",userId)
            requestBody.put("message",comment.message)
            requestBody.put("releaseTime",formatDateToISO8601(comment.releaseTime))

             // 创建MediaType
            val mediaType = "application/json; charset=utf-8".toMediaType()
            // 创建RequestBody实例
            val body = RequestBody.create(mediaType, requestBody.toString())

            // 创建 Request 对象
            val request = Request.Builder()
                .url("http://47.121.185.247:8888/discusss/uploding") // 请根据实际情况更改 URL
                .post(body)
                .header("satoken", "$token")
                .build()

            // 发送请求
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    // 请求失败处理
                    println("Request Failed: $e")
                }

                override fun onResponse(call: Call, response: Response) {
                    // 请求成功处理
                    response.use {
                        if (response.isSuccessful) {
                            val responseBody = response.body?.string()
                            Log.e("love","Response: $responseBody")
                        } else {
                            Log.e("love","HTTP error: ${response.code}")
                        }
                    }
                }
            })
        }
    private fun formatDateToISO8601(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(date)
    }
}
