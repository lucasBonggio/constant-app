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

class LoginViewModel(private val context: Context): ViewModel(){

    private val api = ApiClient.api
    private val authManager = AuthManager(context)

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState

    fun login(email: String, password: String){
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                val response = api.login(LoginRequest(email, password))
                if(response.isSuccessful){
                    val token = response.body()?.token
                    if(token != null){
                        authManager.saveToken(token)
                        _uiState.value = LoginUiState.Sucess(token)
                    }else{
                        _uiState.value = LoginUiState.Error("Token not found.")
                    }
                }else{
                    _uiState.value = LoginUiState.Error("Invalid credentials.")
                }
            }catch (e: Exception){
                _uiState.value = LoginUiState.Error(e.message?: "Network error.")
            }
        }
    }

}