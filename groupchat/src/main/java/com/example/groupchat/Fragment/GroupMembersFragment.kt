package com.example.groupchat.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.groupchat.Adapter.GroupMemberAdapter
import com.example.groupchat.databinding.FragmentGroupMembersBinding
import com.example.groupchat.viewmodel.GroupMembersViewModel

class GroupMembersFragment : Fragment() {
    private var _binding: FragmentGroupMembersBinding? = null
    private val binding get() = _binding!!
    private lateinit var groupMembersViewModel: GroupMembersViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        groupMembersViewModel = ViewModelProvider(this)[GroupMembersViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGroupMembersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        groupMembersViewModel.members.observe(viewLifecycleOwner) { members ->
            val adapter = GroupMemberAdapter(members)
            binding.recyclerViewMembers.layoutManager = GridLayoutManager(requireContext(), 7, RecyclerView.VERTICAL, false)
            binding.recyclerViewMembers.adapter = adapter
        }

        binding.backMember.setOnClickListener {
            requireActivity().onBackPressed()
        }

        groupMembersViewModel.loadMembers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
