package com.example.funclass2.RecycleViewAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.funclass2.databinding.ItemCourseBinding
import com.example.funclass2.pojo.ClassMate
import com.example.funclass2.pojo.Course

class CourseAdapter (private val courseList:MutableList<Course>):
    RecyclerView.Adapter<CourseAdapter.CourseViewHolder>(){

    private lateinit var binding:ItemCourseBinding

    inner class CourseViewHolder(binding: ItemCourseBinding):RecyclerView.ViewHolder(binding.root){
        val courseicon=binding.text
        val coursename=binding.teacher
    }

    override fun getItemCount(): Int {
        if(courseList==null){
            return 0
        }
        return courseList.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        binding= ItemCourseBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return CourseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        val course=courseList[position]
        holder.courseicon.text=course.courseName[7].toString()
        holder.coursename.text=course.courseName
    }

}