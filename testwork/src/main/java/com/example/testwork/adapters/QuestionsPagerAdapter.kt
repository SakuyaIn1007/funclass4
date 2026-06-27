package com.example.testwork.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.testwork.fragments.QuestionFragment
import com.example.testwork.pojo.QuestionFormatted

class QuestionsPagerAdapter(
    fa: FragmentActivity,
    private val questions: List<QuestionFormatted>
) : FragmentStateAdapter(fa) {

    private val fragmentReferences = mutableListOf<QuestionFragment>()

    override fun getItemCount(): Int {
        if(questions==null){
            return 0
        }
        return questions.size
    }

    override fun createFragment(position: Int): Fragment {
        val fragment = QuestionFragment.newInstance(questions[position], position)
        fragmentReferences.add(fragment)
        return fragment
    }

    fun getUserAnswers(): List<List<Int>> {
        return fragmentReferences.map { fragment ->
            fragment.getUserAnswer()
        }
    }
    // 获取当前 Fragment
    fun getCurrentFragment(position: Int): Fragment {
        return fragmentReferences[position]
    }

}
