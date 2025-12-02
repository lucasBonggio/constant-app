package com.lucasbonggio.constantapp.ui.habits

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.lucasbonggio.constantapp.data.remote.ApiClient
import com.lucasbonggio.constantapp.databinding.FragmentHabitsFragmentsBinding
import com.lucasbonggio.constantapp.domain.model.TimeDTO
import com.lucasbonggio.constantapp.ui.login.LoginActivity
import com.lucasbonggio.constantapp.util.AuthManager
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class HabitsFragment : Fragment() {

    private var _binding: FragmentHabitsFragmentsBinding? = null
    private val binding get() = _binding!!

    private lateinit var authManager: AuthManager
    private lateinit var adapter: HabitAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitsFragmentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authManager = AuthManager(requireContext())
        setupRecyclerView()
        loadHabits()

        binding.btnAdd.setOnClickListener {
            val intent = Intent(requireContext(), NewHabitActivity::class.java)
            startActivityForResult(intent, REQUEST_CREATE_HABIT)
        }

        setFragmentResultListener("habit_updated") { _, _ ->
            loadHabits()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun setupRecyclerView() {
        binding.rvHabits.layoutManager = LinearLayoutManager(requireContext())
        adapter = HabitAdapter(mutableListOf())
        binding.rvHabits.adapter = adapter

        adapter.onRecordClick = { habit ->
            lifecycleScope.launch {
                try {
                    val token = authManager.getToken()
                    if (token == null) {
                        Toast.makeText(requireContext(), "There is no active session", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(requireContext(), LoginActivity::class.java))
                        requireActivity().finish()
                        return@launch
                    }
                    val formatter = DateTimeFormatter.ofPattern("HH:mm")
                    val timeString = LocalTime.now().format(formatter)
                    val timeDto = TimeDTO(timeString)

                    val response = ApiClient.api.saveRecord("Bearer $token", habit.id, timeDto)
                    Log.d("LocalTime", "${timeDto}")
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Record saved", Toast.LENGTH_LONG).show()
                        loadHabits()
                    } else {
                        Toast.makeText(requireContext(), "Error registering", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Network error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        adapter.onUpdateClick = { habit ->
            val intent = Intent(requireContext(), EditHabitActivity::class.java).apply {
                putExtra("habit", habit)
            }
            startActivityForResult(intent, REQUEST_CREATE_HABIT)
        }

        adapter.onDeleteClick = { habit ->
            lifecycleScope.launch {
                try {
                    val token = authManager.getToken()
                    if (token == null) {
                        Toast.makeText(requireContext(), "There is no active session", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(requireContext(), LoginActivity::class.java))
                        requireActivity().finish()
                        return@launch
                    }
                    val response = ApiClient.api.deleteHabit("Bearer $token", habit.id)
                    if (response.isSuccessful) {
                        adapter.updateHabits(adapter.habits.filter { it.id != habit.id }.toMutableList())
                        Toast.makeText(requireContext(), "Deleted: ${habit.name}", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Error to delete", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Network error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        adapter.onItemClick = { habit ->
            val intent = Intent(requireContext(), HabitDetailsActivity::class.java).apply {
                putExtra("habit", habit)
            }
            startActivity(intent)
        }
    }

    private fun loadHabits() {
        lifecycleScope.launch {
            try {
                val token = authManager.getToken()
                if (token == null) {
                    Toast.makeText(requireContext(), "There is no active session", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    requireActivity().finish()
                    return@launch
                }

                val response = ApiClient.api.getHabits("Bearer $token")
                if (response.isSuccessful) {
                    val habits = response.body() ?: emptyList()
                    adapter.updateHabits(habits.toMutableList())

                    binding.textViewEmpty.visibility = if (habits.isEmpty()) View.VISIBLE else View.GONE
                } else {
                    Toast.makeText(requireContext(), "Error loading habits", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Network error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CREATE_HABIT && resultCode == Activity.RESULT_OK) {
            loadHabits()
        }
    }

    companion object {
        private const val REQUEST_CREATE_HABIT = 1001
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}