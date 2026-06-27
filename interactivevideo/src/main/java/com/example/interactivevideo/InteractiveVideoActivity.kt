package com.example.interactivevideo


import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.GridLayoutManager
import com.example.interactivevideo.adapter.InteractiveVideoAdapter
import com.example.interactivevideo.databinding.InteractiveVideoLayoutBinding
import com.example.interactivevideo.pojo.VideoInfo

class InteractiveVideoActivity:BaseActivity() {
    private lateinit var binding:InteractiveVideoLayoutBinding
    private lateinit var list:MutableList<VideoInfo>
    private lateinit var videoInfoList:MutableList<VideoInfo>
    private lateinit var adapter:InteractiveVideoAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = InteractiveVideoLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backup.setOnClickListener {
            finish()
        }

        listInit()

        adapter=InteractiveVideoAdapter(videoInfoList)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager=GridLayoutManager(binding.root.context,4)

        setupCategorySelector()

    }

    private fun setupCategorySelector() {
        val categories = listOf("全部", "互动视频", "红色经典", "时代经典","好书推荐")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.categorySpinner.adapter = adapter
        binding.categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCategory = categories[position]
                filterGamesByCategory(selectedCategory)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }

    private fun filterGamesByCategory(category: String) {
        videoInfoList.clear()
        if (category == "全部") {
            videoInfoList.addAll(list)
        } else {
            videoInfoList.addAll(list.filter { it.info == category })
        }
        adapter.notifyDataSetChanged()
    }
    private fun listInit(){
        list= mutableListOf(
            VideoInfo(R.drawable.video_img1,"04:36","如果是你，怎么推动种花家的崛起","互动视频"),
            VideoInfo(R.drawable.video_img2,"17:01","回到1935年备战，你能在淞沪击败日军吗？","互动视频"),
            VideoInfo(R.drawable.video_img3,"07:36","回到1948年，你如何完成党交给自己的任务？","互动视频"),
            VideoInfo(R.drawable.video_img4,"04:36","一觉醒来，你穿成了兔子的对家","互动视频"),
            VideoInfo(R.drawable.video_img5,"31:56","穿山甲的命运究竟会如何？结局由你决定！","互动视频"),
            VideoInfo(R.drawable.video_img6,"04:36","利用你的知识，来推动复兴之路的走向","互动视频"),
            VideoInfo(R.drawable.video_img7,"02:21","传承红色经典，红歌猜歌挑战","互动视频"),
            VideoInfo(R.drawable.video_img8,"01:34","加强胡德：带嘤船员随手关上了防火门","互动视频"),
            VideoInfo(R.drawable.video_img9,"13:32","同志，你听过多少红歌？听前奏猜红歌","互动视频"),
            VideoInfo(R.drawable.front1,"13:32","思想引领新时代改革开放","红色经典"),
            VideoInfo(R.drawable.front2,"13:32","先生","红色经典"),
            VideoInfo(R.drawable.front3,"13:32","锚定现代化,改革再深化","红色经典"),
            VideoInfo(R.drawable.front4,"13:32","山河弦歌","红色经典"),
            VideoInfo(R.drawable.front5,"13:32","奋力谱写中国式现代化新篇章","红色经典"),
            VideoInfo(R.drawable.front6,"13:32","关键抉择","红色经典"),
            VideoInfo(R.drawable.front7,"13:32","新思想引领新时代改革开放","红色经典"),
            VideoInfo(R.drawable.front9,"13:32","聚焦两会","红色经典"),
            VideoInfo(R.drawable.front10,"13:32","红色足迹","红色经典"),
            VideoInfo(R.drawable.front11,"13:32","中国故事","红色经典"),
            VideoInfo(R.drawable.front12,"13:32","非凡中国","红色经典"),
            VideoInfo(R.drawable.front13,"13:32","丰收时节","红色经典"),
            VideoInfo(R.drawable.front14,"13:32","温暖新春","红色经典"),
            VideoInfo(R.drawable.front15,"13:32","历史回声","红色经典"),
            VideoInfo(R.drawable.front16,"13:32","伟大征程","红色经典"),
            VideoInfo(R.drawable.front17,"13:32","百年瞬间","红色经典"),
            VideoInfo(R.drawable.front18,"13:32","岁月的颗粒","红色经典"),
            VideoInfo(R.drawable.front19,"13:32","文化符号","红色经典"),
            VideoInfo(R.drawable.front20,"13:32","白云星火","红色经典"),
            VideoInfo(R.drawable.front21,"13:32","河北地理标志知多少","红色经典"),
            VideoInfo(R.drawable.front22,"13:32","彩虹路上","红色经典"),
            VideoInfo(R.drawable.front23,"13:32","田间地头大联播","红色经典"),
            VideoInfo(R.drawable.front24,"13:32","敬礼,军旗","红色经典"),
            VideoInfo(R.drawable.front25,"13:32","晴朗的天空","好书推荐"),
            VideoInfo(R.drawable.front26,"13:32","乡村行,看振兴","时代经典"),
            VideoInfo(R.drawable.front27,"13:32","庆丰收,促和美","时代经典"),
            VideoInfo(R.drawable.front28,"13:32","丰收季","时代经典"),
            VideoInfo(R.drawable.front29,"13:32","麦收时节","时代经典"),
            VideoInfo(R.drawable.front30,"13:32","了解农民丰收节","时代经典"),
            VideoInfo(R.drawable.front31,"13:32","中国传统色","时代经典"),
            VideoInfo(R.drawable.front32,"13:32","中国人民丰收节","时代经典"),
            VideoInfo(R.drawable.front33,"13:32","彩虹路上","时代经典"),
            VideoInfo(R.drawable.front34,"13:32","中国古代农业成就","时代经典"),


        )
        videoInfoList = list.toMutableList()
    }

}