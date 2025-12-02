package com.lucasbonggio.constantapp.domain.model

import java.time.LocalTime

data class StatsResponse(
    val last7Days: List<DayStat>,
    val topHabits: List<HabitStat>,
    val peakHours: List<PeakHours>
)

data class DayStat(
    val date: String,
    val completions: Int
)

data class HabitStat(
    val habitId: Long,
    val habitName: String,
    val completions: Int
)

data class PeakHours(
    val hour: String,
    val completions: Int
)