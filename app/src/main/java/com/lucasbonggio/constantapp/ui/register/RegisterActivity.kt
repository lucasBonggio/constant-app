package com.lucasbonggio.constantapp.ui.register

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.lucasbonggio.constantapp.R
import com.lucasbonggio.constantapp.databinding.ActivityRegisterBinding
import com.lucasbonggio.constantapp.ui.login.LoginActivity
import kotlin.math.sign

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var viewModel: RegisterViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[RegisterViewModel::class.java]

        setupClickListeners()
        observeUiState()
    }

    private fun setupClickListeners(){
        binding.btnRegister.setOnClickListener{
            val username = binding.etUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if(username.isEmpty() || email.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if(password.length < 6){
                binding.tiPassword.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }

            viewModel.register(username, email, password)
        }

        setupSignInClick()
    }


    private fun setupSignInClick(){
        val question = getString(R.string.prompt_log_in)
        val action = getString(R.string.log_in)

        val fullText = getString(R.string.already_have_an_account_sign_in, question, action)

        val spannable = SpannableString(fullText)
        val startIndex = fullText.indexOf(action)

        if(startIndex != -1){
            spannable.setSpan(
                object : ClickableSpan(){
                    override fun onClick(widget: View){
                        finish()
                    }

                    override fun updateDrawState(ds: TextPaint) {
                        ds.color = ContextCompat.getColor(this@RegisterActivity, R.color.purple_500)
                        ds.isUnderlineText = false
                    }
                },
                startIndex,
                startIndex + action.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        binding.txtRegister.text = spannable
        binding.txtRegister.movementMethod = LinkMovementMethod.getInstance()
        binding.txtRegister.highlightColor = Color.TRANSPARENT
    }

    private fun observeUiState(){
        lifecycleScope.launchWhenStarted {
            viewModel.uiState.collect { state ->
                when(state){
                    is RegisterUiState.Idle -> {}
                    is RegisterUiState.Loading -> {
                        binding.btnRegister.isEnabled = false
                        binding.progressBar.visibility = View.VISIBLE
                    }
                    is RegisterUiState.Success -> {
                        Toast.makeText(this@RegisterActivity, "Account created! ", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                        finishAffinity()
                    }
                    is RegisterUiState.Error -> {
                        binding.btnRegister.isEnabled = true
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this@RegisterActivity, state.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}