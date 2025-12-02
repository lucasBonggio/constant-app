package com.lucasbonggio.constantapp.domain.model

import java.io.Serializable

data class HabitDTO(
    val id: Long,
    val name: String,
    val description: String?,
    val madeSince: String,
    val frequency: String,
    val reminderTime: String?
): Serializable