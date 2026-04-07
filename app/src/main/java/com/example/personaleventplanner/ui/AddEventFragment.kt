package com.example.personaleventplanner.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.personaleventplanner.R
import com.example.personaleventplanner.data.Event
import com.example.personaleventplanner.data.EventDatabase
import com.example.personaleventplanner.data.EventRepository
import com.example.personaleventplanner.databinding.FragmentAddEventBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEventFragment : Fragment(R.layout.fragment_add_event) {

    private var _binding: FragmentAddEventBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: EventViewModel
    private var selectedDateTime: Long = 0L

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAddEventBinding.bind(view)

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

        binding.buttonSave.setOnClickListener {
            saveEvent()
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

    private fun saveEvent() {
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

        val event = Event(
            title = title,
            category = category,
            location = location,
            dateTime = selectedDateTime
        )

        viewModel.insert(event)
        Toast.makeText(requireContext(), "Event added", Toast.LENGTH_SHORT).show()

        binding.editTitle.text?.clear()
        binding.editLocation.text?.clear()
        binding.editDate.text?.clear()
        selectedDateTime = 0L
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}