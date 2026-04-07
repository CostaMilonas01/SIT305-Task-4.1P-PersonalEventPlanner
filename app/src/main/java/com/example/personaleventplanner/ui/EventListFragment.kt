package com.example.personaleventplanner.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.personaleventplanner.R
import com.example.personaleventplanner.data.EventDatabase
import com.example.personaleventplanner.data.EventRepository
import com.example.personaleventplanner.databinding.FragmentEventListBinding
import com.google.android.material.snackbar.Snackbar

class EventListFragment : Fragment(R.layout.fragment_event_list) {

    private var _binding: FragmentEventListBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: EventViewModel
    private lateinit var adapter: EventAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEventListBinding.bind(view)

        val dao = EventDatabase.getDatabase(requireContext()).eventDao()
        val repository = EventRepository(dao)
        val factory = EventViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[EventViewModel::class.java]

        adapter = EventAdapter(
            emptyList(),
            onEditClick = { event ->
                val action = EventListFragmentDirections
                    .actionEventListFragmentToEditEventFragment(event.id)
                findNavController().navigate(action)
            },
            onDeleteClick = { event ->
                viewModel.delete(event)
                Snackbar.make(binding.root, "Event deleted", Snackbar.LENGTH_SHORT).show()
            }
        )

        binding.recyclerViewEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewEvents.adapter = adapter

        viewModel.allEvents.observe(viewLifecycleOwner) { events ->
            adapter.updateData(events)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}