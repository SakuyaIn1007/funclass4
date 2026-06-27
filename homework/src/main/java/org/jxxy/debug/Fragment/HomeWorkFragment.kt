package org.jxxy.debug.Fragment

import BeforeClassHomeworkFragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import org.jxxy.debug.R

class HomeWorkFragment : Fragment() {

    private lateinit var btnBeforeClass: Button
    private lateinit var btnDuringClass: Button
    private lateinit var btnAfterClass: Button
    private lateinit var frameLayout: FrameLayout
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.homeworkfragment, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 在这里找到按钮
        btnBeforeClass = view.findViewById(R.id.btn_before_class)
        btnDuringClass = view.findViewById(R.id.btn_during_class)
        btnAfterClass = view.findViewById(R.id.btn_after_class)

        frameLayout = view.findViewById(R.id.content_frame_layout)


        // 设置监听器
        btnBeforeClass.setOnClickListener {
            replaceFragment(BeforeClassHomeworkFragment())

        }
        btnDuringClass.setOnClickListener {

            replaceFragment(DuringClassHomeworkFragment())

        }
        btnAfterClass.setOnClickListener {

            replaceFragment(AfterClassHomeworkFragment())

        }
    }
    private fun replaceFragment(fragment: Fragment) {
        val fragmentManager = childFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.content_frame_layout, fragment)
        fragmentTransaction.setReorderingAllowed(true)
        fragmentTransaction.commit()
    }
}