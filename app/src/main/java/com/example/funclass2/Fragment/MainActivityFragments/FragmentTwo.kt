package com.example.funclass2.Fragment

import com.example.funclass2.pojo.AppIcon
import com.example.funclass2.pojo.ClassInfo
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.viewpager.widget.ViewPager
import com.example.bookresources.BookResourcesActivity
import com.example.classroom.activity.YuxiCardActivity
import com.example.clock.ClockActivity
import com.example.communicatespace.CommunicateActivity
import com.example.funclass2.R
import com.example.funclass2.RecycleViewAdapter.AppIconsAdapter
import com.example.funclass2.databinding.FragmentTwoBinding
import com.example.gamemodule.GameModuleActivity
import com.example.group.GroupActivity

import com.example.groupchat.GroupChatActivity
import com.example.interactiveboard.MainBoard
import com.example.interactivevideo.InteractiveVideoActivity
import com.example.mindmap.MindmapActivity
import com.example.mygrade.MyGradeActivity
import com.example.teachergradenew.TeacherGradeActivity
import com.example.testwork.TestworkActivity
import com.example.teachertestwork.TeacherTestworkActivity
import com.example.thelesson.TeaLessonActivity
import org.jxxy.debug.Activitys.InformActivity
import org.jxxy.debug.notebook.NotebookActivity



class FragmentTwo : Fragment() {
    private lateinit var binding: FragmentTwoBinding
    private val baseurl = "47.121.185.247"
    private val TAG = "---"
    private lateinit var viewPager: ViewPager

    private var myClassList = ArrayList<ClassInfo>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentTwoBinding.inflate(inflater, container, false)
        appsInit()

        return binding.root
    }

    private fun appsInit() {
        val apps = listOf(
//            AppIcon("用户消息", R.drawable.app_iocn_personiocn),
            AppIcon("我的课程", R.drawable.app_iocn_mynote),
            AppIcon("我的成绩", R.drawable.app_iocn_test),
            AppIcon("公告栏", R.drawable.app_iocn_login),
            AppIcon("交流天地", R.drawable.app_iocn_rescenter),
            AppIcon("班级群聊", R.drawable.app_iocn_message),
            AppIcon("互动白板", R.drawable.app_iocn_res),
            AppIcon("笔记本", R.drawable.app_iocn_manager),
            AppIcon("作业", R.drawable.app_iocn_myhomework),
            AppIcon("番茄钟", R.drawable.app_iocn_time),
            AppIcon("老师课堂", R.drawable.app_iocn_int),
//            AppIcon("test2", R.drawable.app_iocn_int),
            AppIcon("思维导图", R.drawable.app_iocn_int),
            AppIcon("互动视频", R.drawable.app_iocn_int),
            AppIcon("书籍资源", R.drawable.app_iocn_int),
            AppIcon("互动游戏", R.drawable.app_iocn_int),
            AppIcon("预习", R.drawable.app_iocn_int),
            )

        binding.recyclerView.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                binding.recyclerView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                val parentWidth = binding.recyclerView.width
                val density = requireContext().resources.displayMetrics.density
                val count = (parentWidth / (195 * density)).toInt()
                binding.recyclerView.layoutManager =
                    StaggeredGridLayoutManager(count, StaggeredGridLayoutManager.VERTICAL)
                binding.recyclerView.adapter = AppIconsAdapter(
                    requireContext(),
                    apps,
                    object : AppIconsAdapter.OnItemClickListener {
                        override fun onItemClick(appIcon: AppIcon) {
                            //0-...
                            // 处理 item 点击事件
                            if (appIcon.appNane.equals("用户信息")) {
                                viewPager = activity?.findViewById(R.id.viewpager)!!
                                viewPager.currentItem = 3
                            }

                            if (appIcon.appNane.equals("我的课程")) {
                                val intent = Intent(binding.root.context, GroupActivity::class.java)
                                binding.root.context.startActivity(intent)
                            }
                            if (appIcon.appNane.equals("我的成绩")) {
                                val classroomPreferences = requireContext().getSharedPreferences("classroom_prefs", Context.MODE_PRIVATE)
                                val realName = classroomPreferences.getString("realName", "默认值")
                                val sharedPreferences = requireContext().getSharedPreferences(
                                    "login_prefs",
                                    Context.MODE_PRIVATE
                                )
                                val userRole = sharedPreferences.getString("userRole", "默认值")

                                if (userRole.equals("1")){
                                    val intent = Intent(binding.root.context, MyGradeActivity::class.java)
                                    intent.putExtra("realName", realName)
                                    binding.root.context.startActivity(intent)
                                }else if (userRole.equals("2")){
                                    val intent = Intent(binding.root.context, TeacherGradeActivity::class.java)
                                    intent.putExtra("realName", realName)
                                    binding.root.context.startActivity(intent)
                                }

                            }
                            if(appIcon.appNane.equals("公告栏")){
                                val intent = Intent(binding.root.context, InformActivity::class.java)
                                binding.root.context.startActivity(intent)
                            }
                            if (appIcon.appNane.equals("交流天地")) {
                                val intent = Intent(binding.root.context, CommunicateActivity::class.java)
                                binding.root.context.startActivity(intent)
                            }
                            if (appIcon.appNane.equals("班级群聊")) {
                                val sharedPreferences = requireContext().getSharedPreferences(
                                    "login_prefs",
                                    Context.MODE_PRIVATE
                                )
                                var isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false)
                                if(isLoggedIn){
                                    val intent = Intent(binding.root.context, GroupChatActivity::class.java)
                                    binding.root.context.startActivity(intent)
                                }
                            }
                            if (appIcon.appNane.equals("笔记本")) {
                                val intent = Intent(binding.root.context, NotebookActivity::class.java)
                                binding.root.context.startActivity(intent)
                            }
                            if (appIcon.appNane.equals("互动白板")) {
                                val intent = Intent(binding.root.context, MainBoard::class.java)
                                binding.root.context.startActivity(intent)
                            }

                            if (appIcon.appNane.equals("作业")) {
                                val sharedPreferences = requireContext().getSharedPreferences(
                                    "login_prefs",
                                    Context.MODE_PRIVATE
                                )
                                val userRole = sharedPreferences.getString("userRole", "默认值")
                                val userId = sharedPreferences.getInt("userId", 0)

                                if (userRole=="1"){
                                    val intent = Intent(binding.root.context, TestworkActivity::class.java).apply {
                                        putExtra("userId", userId)
                                    }
                                    binding.root.context.startActivity(intent)
                                } else if (userRole == "2") {
                                    val intent = Intent(
                                        binding.root.context,
                                        TeacherTestworkActivity::class.java
                                    ).apply {
                                        putExtra("userId", userId)
                                    }
                                    binding.root.context.startActivity(intent)
                                }
                            }

                            if (appIcon.appNane.equals("番茄钟")) {
                                val intent = Intent(binding.root.context, ClockActivity::class.java)
                                binding.root.context.startActivity(intent)
                            }

                            if (appIcon.appNane.equals("思维导图")) {
                                val intent = Intent(binding.root.context, MindmapActivity::class.java)
                                binding.root.context.startActivity(intent)
                            }

                           if (appIcon.appNane.equals("老师课堂")) {
                               val intent = Intent(binding.root.context, TeaLessonActivity::class.java)
                               println(myClassList)
                               binding.root.context.startActivity(intent)
                           }

                            if(appIcon.appNane.equals("互动视频")){
                                val intent = Intent(binding.root.context, InteractiveVideoActivity::class.java)
                                binding.root.context.startActivity(intent)

                            }
                            if(appIcon.appNane.equals("书籍资源")){
                                val intent = Intent(requireContext(), BookResourcesActivity::class.java)
                                startActivity(intent)

                            }
                            if(appIcon.appNane.equals("预习")){
                                val intent = Intent(requireContext(), YuxiCardActivity::class.java)
                                startActivity(intent)

                            }
                            if(appIcon.appNane.equals("互动游戏")){
                                val intent = Intent(requireContext(), GameModuleActivity::class.java)
                                startActivity(intent)
                            }
                        }
                    })
            }
        })
    }


}