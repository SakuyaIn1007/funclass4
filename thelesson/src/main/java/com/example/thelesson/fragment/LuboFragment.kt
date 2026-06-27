package com.example.thelesson.fragment

import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.example.thelesson.R
import com.example.thelesson.databinding.FragmentLuboBinding

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [LuboFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class LuboFragment : Fragment() {
    private var param1: String? = null
    private var param2: String? = null
    private var _binding:FragmentLuboBinding?=null
    private var selectedCard: CardView?=null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding=FragmentLuboBinding.inflate(inflater,container,false)
        // Inflate the layout for this fragment
        binding.free.setOnClickListener {
            setSelectedCard(binding.free)
        }
        binding.group1.setOnClickListener {
            setSelectedCard(binding.group1)
        }
        binding.group2.setOnClickListener {
            setSelectedCard(binding.group2)
        }
        binding.group3.setOnClickListener {
            setSelectedCard(binding.group3)
        }
        return binding.root
    }
    private fun setSelectedCard(cardView: CardView) {
        // 重置之前选中的CardView背景颜色
        selectedCard?.setCardBackgroundColor(Color.parseColor("#90FFFFFF"))
        // 设置当前选中的CardView背景颜色
        cardView.setCardBackgroundColor(ContextCompat.getColor(requireContext(),R.color.yellow))
        // 更新当前选中的CardView
        selectedCard = cardView
    }

    companion object {
        fun newInstance(param1: String, param2: String) =
            LuboFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}