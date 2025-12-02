package com.lucasbonggio.constantapp.ui

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lucasbonggio.constantapp.R
import com.lucasbonggio.constantapp.data.remote.ApiClient
import com.lucasbonggio.constantapp.databinding.FragmentProfileFragmentsBinding
import com.lucasbonggio.constantapp.domain.model.DayStat
import com.lucasbonggio.constantapp.domain.model.HabitStat
import com.lucasbonggio.constantapp.domain.model.PeakHours
import com.lucasbonggio.constantapp.domain.model.UserDTO
import com.lucasbonggio.constantapp.util.AuthManager
import kotlinx.coroutines.launch
import java.time.LocalDate

class ProfileFragment : Fragment() {

    private var __binding: FragmentProfileFragmentsBinding? = null
    private val binding get() = __binding!!

    private lateinit var authManager: AuthManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View{
        __binding = FragmentProfileFragmentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authManager = AuthManager(requireContext())
        loadUserProfile()
        loadStatsData()
    }

    private fun loadUserProfile(){
        lifecycleScope.launch {
            try {
                val token = authManager.getToken()
                if(token.isNullOrBlank()){
                    return@launch
                }
                val response = ApiClient.api.getUserData("Bearer $token")

                if(response.isSuccessful){
                    val user = response.body()
                    user?.let { bindUser(it) }
                }else{
                    Toast.makeText(requireContext(), "Error: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            }catch (e: Exception){
                Toast.makeText(requireContext(), "Network Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun loadStatsData(){
        lifecycleScope.launch {
            try {
                val token = authManager.getToken()
                if (token.isNullOrBlank()) {
                    return@launch
                }
                val stats = ApiClient.api.getUserStats("Bearer $token")

                if(stats.isSuccessful){
                    val statData = stats.body()
                    if(statData != null){
                        stats.let {
                            setupTopHabitChart(statData.topHabits.take(5))
                            setupLast7DaysChart(statData.last7Days.take(7))
                            setupPeakHoursChart(statData.peakHours)
                        }
                    }else{
                        Toast.makeText(context, "There is no statistical data.", Toast.LENGTH_SHORT).show()
                    }
                }else{
                    Toast.makeText(context, "Error: ${stats.message()}", Toast.LENGTH_SHORT).show()
                }
            }catch (e: Exception){
                Toast.makeText(context, "Network error: ${e.message}", Toast.LENGTH_LONG).show()
                Log.d("Error chart", e.message.toString())
            }
        }
    }

    private fun setupTopHabitChart(habits: List<HabitStat>){
        val entries = habits.mapIndexed { i, habit ->
            BarEntry(i.toFloat(), habit.completions.toFloat())
        }

        val labels = habits.map { it.habitName }
        configureBarChart(binding.barChart, entries, labels)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun setupLast7DaysChart(days : List<DayStat>){
        val sortedDays = days.sortedBy { LocalDate.parse(it.date) }
        val entries = sortedDays.mapIndexed { i, day ->
            BarEntry(i.toFloat(), day.completions.toFloat())
        }

        val labels = sortedDays.map { it.date.substring(5).replace("-", "/") }
        configureBarChart(binding.barChart2, entries, labels)
    }

    private fun setupPeakHoursChart(hours: List<PeakHours>) {
        val entries = hours.mapIndexed { i, hour ->
            BarEntry(i.toFloat(), hour.completions.toFloat())
        }

        val labels = hours.map { it.hour }
        configureBarChart(binding.barChart3, entries, labels)
    }

    private fun configureBarChart(chart: BarChart, entries: List<BarEntry>, labels: List<String>){
        val dataSet = BarDataSet(entries, "")

        val data = BarData(dataSet)
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.xAxis.granularity = 1f
        chart.xAxis.setDrawAxisLine(false)
        data.barWidth = 0.7f

        dataSet.setDrawValues(true)
        dataSet.colors = listOf(
            Color.rgb(106, 176, 255),
            Color.rgb(76, 175, 80),
            Color.rgb(255, 152, 0),
            Color.rgb(156, 39, 176),
            Color.rgb(244, 67, 54),
            Color.rgb(33, 150, 243),
            Color.rgb(255, 87, 34)
        ).take(entries.size)
        chart.setBackgroundColor(Color.WHITE)
        chart.setDrawBorders(false)

        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.axisRight.isEnabled = false

        chart.setTouchEnabled(false)
        chart.setScaleEnabled(false)
        chart.setPinchZoom(false)
        chart.isDoubleTapToZoomEnabled = false

        chart.setExtraOffsets(10f, 10f, 10f, 10f)

        chart.data = data
        chart.animateY(800)
        chart.invalidate()
    }

    private fun bindUser(user: UserDTO){
        binding.tvUsername.text = user.username
        binding.tvEmail.text = user.email
    }

    override fun onDestroyView() {
        super.onDestroyView()
        __binding = null
    }
}