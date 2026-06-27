package com.example.groupchat.Fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.groupchat.Adapter.ContactAdapter
import com.example.groupchat.Contact
import com.example.groupchat.databinding.FragmentContactListBinding
import com.example.groupchat.viewmodel.GroupChatViewModel
import org.jxxy.debug.common.data.BaseViewModelFactory
import org.jxxy.debug.common.data.PreferencesManager

class ContactListFragment() : Fragment() {
    private var _binding: FragmentContactListBinding? = null
    private val binding get() = _binding!!
    private lateinit var recyclerViewContacts: RecyclerView
    private lateinit var contactAdapter: ContactAdapter
    private var listener: OnGroupChatSelectedListener? = null
    private val contacts = mutableListOf<Contact>()
    private lateinit var groupChatViewModel: GroupChatViewModel

    interface OnGroupChatSelectedListener {
        fun onGroupChatSelected(groupChat: Contact)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnGroupChatSelectedListener) {
            listener = context
        } else {
            throw RuntimeException("$context must implement OnGroupChatSelectedListener")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferencesManager(requireContext())
        val factory = BaseViewModelFactory(prefs)
        groupChatViewModel = ViewModelProvider(requireActivity(), factory)[GroupChatViewModel::class.java]
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentContactListBinding.inflate(inflater, container, false)
        recyclerViewContacts = binding.recyclerViewContacts
        recyclerViewContacts.layoutManager = LinearLayoutManager(context)
        contactAdapter = ContactAdapter(contacts, object : ContactAdapter.OnGroupChatClickListener {
            override fun onGroupChatClick(groupChat: Contact) {
                listener?.onGroupChatSelected(groupChat)
            }
        }, requireContext())
        recyclerViewContacts.adapter = contactAdapter
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        groupChatViewModel.classInfoList.observe(viewLifecycleOwner) { classInfoList ->
            contacts.clear()
            classInfoList.forEach { classInfo ->
                val contact = Contact(classInfo.subject, classInfo.className, classInfo.classId)
                contacts.add(contact)
            }
            contactAdapter.updateContacts(contacts)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = ContactListFragment()
    }
}
