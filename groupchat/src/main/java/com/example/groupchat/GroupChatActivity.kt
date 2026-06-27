package com.example.groupchat

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.ViewModelProvider
import com.example.groupchat.Fragment.ChatFragment
import com.example.groupchat.Fragment.ContactListFragment
import com.example.groupchat.Fragment.GroupMembersFragment
import com.example.groupchat.Fragment.NoneFragment
import com.example.groupchat.databinding.ActivityGroupChatBinding
import com.example.groupchat.viewmodel.GroupChatViewModel
import org.jxxy.debug.common.data.BaseViewModelFactory
import org.jxxy.debug.common.data.PreferencesManager

class GroupChatActivity : BaseActivity(), ContactListFragment.OnGroupChatSelectedListener {
    private lateinit var binding: ActivityGroupChatBinding
    lateinit var groupChatViewModel: GroupChatViewModel
    private lateinit var contactListFragment: ContactListFragment
    private var currentChatFragment: ChatFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = PreferencesManager(this)
        val factory = BaseViewModelFactory(prefs)
        groupChatViewModel = ViewModelProvider(this, factory)[GroupChatViewModel::class.java]

        binding.backGroup.setOnClickListener {
            finish()
        }

        contactListFragment = ContactListFragment()
        supportFragmentManager.beginTransaction()
            .replace(R.id.leftContainer, contactListFragment)
            .commit()

        val fragment = NoneFragment()
        supportFragmentManager.beginTransaction()
            .replace(R.id.rightContainer, fragment)
            .commit()

        groupChatViewModel.loadClassList()
    }

    fun loadChatFragment(contact: Contact) {
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        if (currentChatFragment != null) {
            fragmentTransaction.remove(currentChatFragment!!)
        }
        val chatFragment = ChatFragment.newInstance(contact)
        fragmentTransaction.replace(R.id.rightContainer, chatFragment)
        currentChatFragment = chatFragment
        fragmentTransaction.addToBackStack(null).commit()
    }

    override fun onGroupChatSelected(groupChat: Contact) {
        loadChatFragment(groupChat)
    }

    fun showGroupMembers() {
        showReplaceFragment(GroupMembersFragment(), true)
    }

    private fun showReplaceFragment(fragment: Fragment, addToBackStack: Boolean) {
        val transaction = supportFragmentManager.beginTransaction()
            .replace(R.id.rightContainer, fragment)
        if (addToBackStack) {
            transaction.addToBackStack(null)
        }
        transaction.commit()
    }
}
