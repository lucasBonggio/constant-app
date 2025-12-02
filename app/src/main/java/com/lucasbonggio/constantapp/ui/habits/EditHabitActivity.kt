package com.lucasbonggio.constantapp.ui.habits

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.lucasbonggio.constantapp.data.remote.ApiClient
import com.lucasbonggio.constantapp.databinding.ActivityEditHabitBinding
import com.lucasbonggio.constantapp.domain.model.HabitDTO
import com.lucasbonggio.constantapp.util.AuthManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditHabitActivity: AppCompatActivity() {
    private lateinit var authManager: AuthManager
    private lateinit var binding: ActivityEditHabitBinding

    private lateinit var currentHabit: HabitDTO

    private var habitId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)

        binding = ActivityEditHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = AuthManager(this)

        val habit = intent.getSerializableExtra("habit") as? HabitDTO
            ?: run {
                Toast.makeText(this@EditHabitActivity, "Error loading habit", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

        currentHabit = habit
        habitId = habit.id

        loadHabitData(habit)
        setupPickers()
        setupSaveButton()
    }

    private fun loadHabitData(habit: HabitDTO) {
        binding.etName.setText(habit.name)
        binding.etDescription.setText(habit.description)
        binding.etStartDate.setText(habit.madeSince) //dd/MM/yyyy
        binding.etTime.setText(habit.reminderTime)   // HH:mm
        binding.etFrequency.setText(habit.frequency, false)
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            if (validInputs()) {
                val updatedHabit = HabitDTO(
                    id = habitId,
                    name = binding.etName.text.toString().trim(),
                    description = binding.etDescription.text.toString().trim(),
                    frequency = binding.etFrequency.text.toString().trim(),
                    madeSince = convertToIsoDate(binding.etStartDate.text.toString()) ?: "",
                    reminderTime = formatTime(binding.etTime.text.toString())
                )

                saveUpdatedHabit(updatedHabit)
            }
        }
    }

    private fun validInputs(): Boolean {
        var isValid = true

        if (binding.etName.text.isNullOrBlank()) {
            binding.tilName.error = "Name is required."
            isValid = false
        } else {
            binding.tilName.error = null
        }

        if (binding.etStartDate.text.isNullOrBlank()) {
            Toast.makeText(this, "Select a start date.", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        if (binding.etFrequency.text.isNullOrBlank()) {
            Toast.makeText(this, "Select a frequency.", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        return isValid
    }

    private fun saveUpdatedHabit(habit: HabitDTO) {
        lifecycleScope.launch {
            try {
                val token = authManager.getToken() ?: run {
                    Toast.makeText(this@EditHabitActivity, "There is no active session", Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }

                val response = ApiClient.api.updateHabit("Bearer $token",habit, habitId)
                if (response.isSuccessful) {
                    setResult(Activity.RESULT_OK)
                    Toast.makeText(this@EditHabitActivity, "Habit updated", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@EditHabitActivity, "Error to update: ${response.message()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@EditHabitActivity, "Network error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupPickers(){
        binding.etStartDate.setOnClickListener {
            showDatePicker { date ->
                binding.etStartDate.setText(date)
            }
        }

        binding.etTime.setOnClickListener {
            showTimePicker { time ->
                binding.etTime.setText(time)
            }
        }

        val frequencies = listOf("daily", "weekly")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, frequencies)
        binding.etFrequency.setAdapter(adapter)
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                onDateSelected("$day/${month + 1}/$year")
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker(onTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hour, minute ->
                onTimeSelected(String.format("%02d:%02d", hour, minute))
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun convertToIsoDate(dateString: String): String? {
        return try {
            val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            outputFormat.format(inputFormat.parse(dateString)!!)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun formatTime(time: String): String {
        return try {
            val input = SimpleDateFormat("HH:mm", Locale.getDefault())
            val output = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            output.format(input.parse(time)!!)
        } catch (e: Exception) {
            "00:00:00"
        }
    }
}