package com.lucasbonggio.constantapp.ui.register

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lucasbonggio.constantapp.data.remote.ApiClient
import com.lucasbonggio.constantapp.domain.model.RegisterRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application) {
    private val api = ApiClient.api

    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun register(username: String, email: String, password: String){
        viewModelScope.launch {
            _uiState.value = RegisterUiState.Loading
            try {
                val response= api.register(RegisterRequest(username, email, password))
                if(response.isSuccessful){
                    _uiState.value = RegisterUiState.Success("success")
                }else{
                    val errorMessage = when(response.code()){
                        409 -> "Email already in use."
                        400 -> "Invalid data provided."
                        else -> "Registration failed: ${response.message()}"
                    }
                    _uiState.value = RegisterUiState.Error(errorMessage)
                }
            }catch (e: Exception){
                _uiState.value = RegisterUiState.Error(e.message ?: "Registration failed.")
            }
        }
    }
}