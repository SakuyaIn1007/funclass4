package com.example.information

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MyAdapter(private val courseList: List<MyCourse>) : RecyclerView.Adapter<MyAdapter.MyViewHolder>() {

    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCourseIcon: TextView = view.findViewById(R.id.Tv_CourseIcon)
        val tvCourseName:TextView=view.findViewById(R.id.tv_CourseName)
        val publisher: TextView = view.findViewById(R.id.publisher)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mycourse, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val course = courseList[position]
        holder.tvCourseIcon.text = course.subject.first().toString()
        holder.tvCourseName.text=course.subject+"课"
//        holder.publisher.text = course.teacherId.toString()  // 假设 teacherId 是整数类型
        holder.publisher.text = ""  // 假设 teacherId 是整数类型
    }

    override fun getItemCount(): Int {
        if(courseList==null){
            return 0
        }
        return courseList.size
    }
}
