package com.lucasbonggio.constantapp.ui.login

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lucasbonggio.constantapp.data.remote.ApiClient
import com.lucasbonggio.constantapp.domain.model.LoginRequest
import com.lucasbonggio.constantapp.util.AuthManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    data class Sucess(val token: String) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}
