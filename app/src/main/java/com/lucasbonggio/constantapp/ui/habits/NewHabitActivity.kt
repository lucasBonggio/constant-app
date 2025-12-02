package com.lucasbonggio.constantapp.ui.habits

import android.R
import android.annotation.SuppressLint
import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import java.util.Calendar
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.lucasbonggio.constantapp.data.remote.ApiClient
import com.lucasbonggio.constantapp.databinding.ActivityHabitCreateBinding
import com.lucasbonggio.constantapp.domain.model.CreateHabitRequest
import com.lucasbonggio.constantapp.util.AuthManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class NewHabitActivity: AppCompatActivity() {
    private lateinit var authManager: AuthManager
    private lateinit var binding: ActivityHabitCreateBinding

    private val api = ApiClient.api

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHabitCreateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = AuthManager(this)

        setupSaveHabit()
        setupPickers()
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

    private fun showDatePicker(onDateSelected: (String) -> Unit){
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val selectedDate = String.format("%d-%02d-%02d", year, month + 1, day)
                onDateSelected(selectedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker(onTimeSelected: (String) -> Unit){
        val calendar = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hour, minute ->
                val timeSelected = String.format("%02d:%02d:00", hour, minute)
                onTimeSelected(timeSelected)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }
    private fun setupSaveHabit(){
        binding.btnSave.setOnClickListener {
            if(validInputs()){
                val habit = CreateHabitRequest(
                    name = binding.etName.text.toString().trim(),
                    description = binding.etDescription.text.toString().trim(),
                    frequency = binding.etFrequency.text.toString().trim(),
                    reminderTime = binding.etTime.text.toString().trim(),
                    madeSince = binding.etStartDate.text.toString().trim()
                )

                saveHabit(habit)
            }
        }
    }

    private fun validInputs(): Boolean{
        var isValid = true

        if(binding.etName.text.isNullOrBlank()){
            binding.tilName.error = "The name is required."
            isValid = false
        }else{
            binding.tilName.error = null
        }

        if (binding.etStartDate.text.isNullOrBlank()){
            Toast.makeText(this@NewHabitActivity, "Select a start date", Toast.LENGTH_LONG).show()
            isValid = false
        }

        if (binding.etFrequency.text.isNullOrBlank()){
            Toast.makeText(this@NewHabitActivity, "Select a frequency", Toast.LENGTH_LONG).show()
            isValid = false
        }

        return isValid
    }

    private fun saveHabit(habit: CreateHabitRequest){
        lifecycleScope.launch{
            try {

                Log.d("NewHabit", "Enviando datos: ${habit.toString()}")
                val token = authManager.getToken()
                Log.d("Token", "Token: $token")

                val response = api.createHabit("Bearer $token", habit)

                if (response.isSuccessful){
                    setResult(Activity.RESULT_OK)
                    Toast.makeText(this@NewHabitActivity, "Habit successfully created.", Toast.LENGTH_LONG).show()
                    finish()
                }else{
                    when(response.code()){
                        409 -> Toast.makeText(this@NewHabitActivity, "There is already exists a habit with that name.", Toast.LENGTH_LONG).show()
                        400 -> Toast.makeText(this@NewHabitActivity, "Invalid data.", Toast.LENGTH_LONG).show()
                        else -> Toast.makeText(this@NewHabitActivity, "Error: ${response.message()}", Toast.LENGTH_LONG).show()
                    }
                }
            }catch (e: Exception){
                Toast.makeText(this@NewHabitActivity, "Network error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

}