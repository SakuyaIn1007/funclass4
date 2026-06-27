package com.example.gamemodule

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.GridLayoutManager
import com.example.gamemodule.adapter.ItemGameAdapter
import com.example.gamemodule.databinding.GameModuleLayoutBinding
import com.example.gamemodule.pojo.GameInfo

class GameModuleActivity : BaseActivity() {
    private lateinit var binding: GameModuleLayoutBinding
    private lateinit var allGames: MutableList<GameInfo>
    private lateinit var gameInfoList: MutableList<GameInfo>
    private lateinit var adapter: ItemGameAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = GameModuleLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backup.setOnClickListener {
            finish()
        }

        listInit()

        adapter = ItemGameAdapter(gameInfoList)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = GridLayoutManager(binding.root.context, 5)

        setupCategorySelector()
    }

    private fun listInit() {
        allGames = mutableListOf(
            GameInfo(R.drawable.game_img1, "成语填空", "语文"),
            GameInfo(R.drawable.game_img2, "单词接龙", "英语"),
            GameInfo(R.drawable.game_img3, "数字故事", "数学"),
            GameInfo(R.drawable.game_img4, "单词连连看", "英语"),
            GameInfo(R.drawable.y1, "汉字拼图", "语文"),
            GameInfo(R.drawable.y2, "诗词填空", "语文"),
            GameInfo(R.drawable.y3, "古文赏析", "语文"),
            GameInfo(R.drawable.s1, "几何拼图", "数学"),
            GameInfo(R.drawable.s2, "代数探秘", "数学"),
            GameInfo(R.drawable.s3, "算术方块", "数学"),
            GameInfo(R.drawable.e1, "英语速记", "英语"),
            GameInfo(R.drawable.e2, "词汇迷宫", "英语"),
            GameInfo(R.drawable.e3, "语法连线", "英语"),
            GameInfo(R.drawable.y4, "唐诗宋词", "语文"),
            GameInfo(R.drawable.s4, "数独挑战", "数学"),
            GameInfo(R.drawable.e4, "听力挑战", "英语"),
            GameInfo(R.drawable.y5, "成语消消乐", "语文"),
            GameInfo(R.drawable.y9, "对联配对", "语文"),
            GameInfo(R.drawable.y8, "诗词接龙", "语文"),
            GameInfo(R.drawable.s5, "速算竞赛", "数学"),
            GameInfo(R.drawable.s6, "数学迷宫", "数学"),
            GameInfo(R.drawable.s7, "逻辑推理", "数学"),
            GameInfo(R.drawable.e5, "情景对话", "英语"),
            GameInfo(R.drawable.y10, "字词找茬", "语文"),
            GameInfo(R.drawable.y11, "诗句续写", "语文"),
            GameInfo(R.drawable.y11, "诗句续写", "语文"),
            GameInfo(R.drawable.y12, "字音字形配对", "语文"),
            GameInfo(R.drawable.y13, "同义词辨析", "语文"),
            GameInfo(R.drawable.s8, "方程匹配", "数学"),
            GameInfo(R.drawable.s9, "几何体拼接", "数学"),
            GameInfo(R.drawable.s10, "数值估算", "数学"),
            GameInfo(R.drawable.s11, "运算找茬", "数学"),
            GameInfo(R.drawable.e6, "动词变位挑战", "英语"),
            GameInfo(R.drawable.e7, "英语短文理解", "英语"),
            GameInfo(R.drawable.e8, "词根词缀辨析", "英语"),
            GameInfo(R.drawable.e9, "句子改写练习", "英语"),
            GameInfo(R.drawable.e10, "英语段落排序", "英语"),
            GameInfo(R.drawable.e11, "单词对对碰", "英语"),
            GameInfo(R.drawable.e12, "英语成语翻译", "英语"),
            GameInfo(R.drawable.e13, "单词图像联想", "英语"),

            // 添加更多游戏
        )
        gameInfoList = allGames.toMutableList() // 默认显示所有游戏
    }

    private fun setupCategorySelector() {
        val categories = listOf("全部", "语文", "数学", "英语")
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
        gameInfoList.clear()
        if (category == "全部") {
            gameInfoList.addAll(allGames)
        } else {
            gameInfoList.addAll(allGames.filter { it.category == category })
        }
        adapter.notifyDataSetChanged()
    }
}
