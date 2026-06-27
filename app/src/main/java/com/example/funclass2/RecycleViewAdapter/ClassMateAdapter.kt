package com.example.funclass2.RecycleViewAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.funclass2.databinding.ItemClassmateBinding
import com.example.funclass2.pojo.ClassMate

class ClassMateAdapter (private val classmateList:MutableList<ClassMate>):
    RecyclerView.Adapter<ClassMateAdapter.ClassMateViewHolder>(){

    private lateinit var binding:ItemClassmateBinding

    inner class ClassMateViewHolder(binding: ItemClassmateBinding):RecyclerView.ViewHolder(binding.root){
        val photo=binding.ivClassMatePhoto
        val name=binding.tvClassmateName
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassMateViewHolder {
        binding= ItemClassmateBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ClassMateViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(classmateList==null){
            return 0
        }
         return classmateList.size
    }

    override fun onBindViewHolder(holder: ClassMateViewHolder, position: Int) {
        val classmate=classmateList[position]
        holder.photo.setImageResource(classmate.photoResId)
        holder.name.text=classmate.name
    }
}