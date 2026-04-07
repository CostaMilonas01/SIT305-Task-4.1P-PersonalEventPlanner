package com.example.personaleventplanner.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.navArgs
import com.example.personaleventplanner.R
import com.example.personaleventplanner.data.Event
import com.example.personaleventplanner.data.EventDatabase
import com.example.personaleventplanner.data.EventRepository
import com.example.personaleventplanner.databinding.FragmentEditEventBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditEventFragment : Fragment(R.layout.fragment_edit_event) {

    private var _binding: FragmentEditEventBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: EventViewModel
    private val args: EditEventFragmentArgs by navArgs()

    private var selectedDateTime: Long = 0L
    private var currentEvent: Event? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEditEventBinding.bind(view)

        val dao = EventDatabase.getDatabase(requireContext()).eventDao()
        val repository = EventRepository(dao)
        val factory = EventViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[EventViewModel::class.java]

        val categories = listOf("Work", "Social", "Travel")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter

        binding.editDate.setOnClickListener {
            showDateTimePicker()
        }

        viewModel.getEventById(args.eventId).observe(viewLifecycleOwner) { event ->
            event?.let {
                currentEvent = it
                binding.editTitle.setText(it.title)
                binding.editLocation.setText(it.location)
                selectedDateTime = it.dateTime

                val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                binding.editDate.setText(format.format(it.dateTime))

                val position = categories.indexOf(it.category)
                if (position >= 0) {
                    binding.spinnerCategory.setSelection(position)
                }
            }
        }

        binding.buttonSave.setOnClickListener {
            updateEvent()
        }
    }

    private fun showDateTimePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                TimePickerDialog(
                    requireContext(),
                    { _, hourOfDay, minute ->
                        val selectedCalendar = Calendar.getInstance().apply {
                            set(year, month, dayOfMonth, hourOfDay, minute, 0)
                        }

                        selectedDateTime = selectedCalendar.timeInMillis

                        val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        binding.editDate.setText(format.format(selectedCalendar.time))
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateEvent() {
        val title = binding.editTitle.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val location = binding.editLocation.text.toString().trim()

        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "Title cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDateTime == 0L) {
            Toast.makeText(requireContext(), "Please select a date", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDateTime < System.currentTimeMillis()) {
            Toast.makeText(requireContext(), "Date cannot be in the past", Toast.LENGTH_SHORT).show()
            return
        }

        val oldEvent = currentEvent ?: return

        val updatedEvent = oldEvent.copy(
            title = title,
            category = category,
            location = location,
            dateTime = selectedDateTime
        )

        viewModel.update(updatedEvent)
        Toast.makeText(requireContext(), "Event updated", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}