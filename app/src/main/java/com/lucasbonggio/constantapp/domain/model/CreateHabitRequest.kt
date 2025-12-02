package com.lucasbonggio.constantapp.domain.model

class CreateHabitRequest(
    val name: String,
    val description: String?,
    val madeSince: String, // "dd/MM/yyyy"
    val frequency: String,
    val reminderTime: String? //"HH:mm"
){
    override fun toString(): String {
    return "CreateHabitRequest(name='$name', description='$description', frequency='$frequency', madeSince='$madeSince', reminderTime='$reminderTime')"
    }
}