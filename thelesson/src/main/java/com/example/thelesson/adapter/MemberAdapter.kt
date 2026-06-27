package com.example.thelesson.adapter


import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.thelesson.R


data class Member(
    val avatarResId: Int,  // 头像资源ID
    val name: String,     // 消息内容
    var signInStatus:String
)

class MemberAdapter(private val memberList: MutableList<Member>,private val onSignInStatusChanged: (Member) -> Unit) : RecyclerView.Adapter<MemberAdapter.MemberViewHolder>() {

    // 创建 ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_member, parent, false)
        return MemberViewHolder(view)
    }

    // 绑定数据

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        // 设置每个 item 的宽度
        // 设置 item 的宽度

        val member = memberList[position]
        holder.avatarImageView.setImageResource(member.avatarResId)
        holder.messageTextView.text = member.name
        // 根据签到状态设置文字颜色
        if (member.signInStatus == "已签到") {
            holder.signInStatus.text = "已签到"
            holder.signInStatus.setTextColor(Color.GREEN)
        } else {
            holder.signInStatus.text = "未签到"
            holder.signInStatus.setTextColor(Color.RED)
        }
    }

    // 返回项的数量
    override fun getItemCount(): Int {
        return memberList.size
    }

    // ViewHolder 内部类
    inner class MemberViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val avatarImageView: ImageView = itemView.findViewById(R.id.message_avatar)
        val messageTextView: TextView = itemView.findViewById(R.id.tvMessage)
        val signInStatus:TextView=itemView.findViewById(R.id.tvSignIn)
        init {
            itemView.setOnClickListener {
                val member = memberList[adapterPosition]

                // 创建对话框
                AlertDialog.Builder(itemView.context)
                    .setTitle("确认修改")
                    .setMessage("确定要将签到状态修改为 ${if (member.signInStatus == "已签到") "未签到" else "已签到"} 吗？")
                    .setNegativeButton("确定") { _, _ ->
                        // 修改签到状态
                        member.signInStatus = if (member.signInStatus == "已签到") "未签到" else "已签到"
                        // 排序数据，未签到的排在前面
                        memberList.sortBy { it.signInStatus == "已签到" }
                        onSignInStatusChanged(member)
                        notifyItemChanged(adapterPosition) // 更新当前项
                    }
                    .setPositiveButton("取消", null)
                    .show()
            }
        }
    }

}
