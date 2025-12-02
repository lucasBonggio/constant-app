package com.lucasbonggio.constantapp.ui.habits

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.lucasbonggio.constantapp.databinding.ActivityHabitsDetailsBinding
import com.lucasbonggio.constantapp.domain.model.HabitDTO

class HabitDetailsActivity: AppCompatActivity() {
    private lateinit var binding: ActivityHabitsDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHabitsDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        var habit = intent.getSerializableExtra("habit") as? HabitDTO
            ?: run {
                Toast.makeText(this@HabitDetailsActivity, "Error loading habit", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

        with(binding){
            binding.tvHabitTitle.text = habit.name
            binding.tvDescription.text = habit.description
            binding.tvSince.text = habit.madeSince
            binding.tvFrequency.text = habit.frequency
            binding.tvTotalTime.text = habit.reminderTime

        }
    }

}