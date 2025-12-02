package com.lucasbonggio.constantapp.ui.register

import retrofit2.Response

sealed class RegisterUiState {
    object Idle: RegisterUiState()
    object Loading: RegisterUiState()
    data class Success(val message: String) : RegisterUiState()
    data class Error(val message: String) : RegisterUiState()
}