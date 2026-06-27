package com.example.communicatespace.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.communicatespace.ItemContact
import com.example.communicatespace.adapter.ContactRecyclerViewAdapter
import com.example.communicatespace.databinding.ActivityContactCenterBinding
import com.example.communicatespace.viewmodel.ContactViewModel
import org.jxxy.debug.common.data.PreferencesManager

class ContactRight_Fragment : Fragment() {
    private var _binding: ActivityContactCenterBinding? = null
    lateinit var recyclerView: RecyclerView
    lateinit var recyclerViewAdapter: ContactRecyclerViewAdapter
    private val binding get() = _binding!!
    var list = ArrayList<ItemContact>()
    private var position: String? = null
    private lateinit var viewModel: ContactViewModel
    companion object {
        private const val ARG_POSITION = "data_key"

        fun newInstance(data: String): ContactRight_Fragment {
            val fragment = ContactRight_Fragment()
            val args = Bundle()
            args.putString(ARG_POSITION, data)
            fragment.arguments = args
            return fragment
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            position = it.getString(ARG_POSITION)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        _binding = ActivityContactCenterBinding.inflate(inflater, container, false)
        val view = binding.root
        recyclerView = binding.recyclerView
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerViewAdapter=ContactRecyclerViewAdapter(list, requireContext())
        recyclerView.adapter = recyclerViewAdapter
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val prefs = PreferencesManager(requireContext())
        viewModel = ViewModelProvider(requireActivity(), org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(ContactViewModel::class.java)
        observeViewModel()
        viewModel.fetchContacts(position.toString())
    }

    private fun observeViewModel() {
        viewModel.contacts.observe(viewLifecycleOwner) { updatedList ->
            if (!::recyclerViewAdapter.isInitialized) {
                recyclerViewAdapter = ContactRecyclerViewAdapter(updatedList, requireContext())
                recyclerView.adapter = recyclerViewAdapter
            } else {
                recyclerViewAdapter.setList(ArrayList(updatedList))
            }
        }
    }

    fun updateList(){
        viewModel.fetchContacts(position.toString())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
