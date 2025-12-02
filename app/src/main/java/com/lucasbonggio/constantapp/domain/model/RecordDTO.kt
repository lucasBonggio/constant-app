package com.lucasbonggio.constantapp.domain.model

import java.io.Serializable
import java.time.LocalDate

class RecordDTO(
    val habitId: Long,
    val habitName: String,
    val date: String,
    val completed: Boolean,
    val createdAt: String
)