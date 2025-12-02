package com.lucasbonggio.constantapp.ui.login


import androidx.core.os.LocaleListCompat
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import android.text.Spannable
import android.widget.TextView
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.lucasbonggio.constantapp.R
import com.lucasbonggio.constantapp.databinding.ActivityLoginBinding
import com.lucasbonggio.constantapp.ui.main.MainActivity
import com.lucasbonggio.constantapp.ui.register.RegisterActivity
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

class LoginActivity : AppCompatActivity(){
    private lateinit var viewModel : LoginViewModel
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?){
        applySavedLanguage()
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = LoginViewModel(this)

        setupLanguageSpinner()

        val emailField = binding.etEmail
        val passwordField = binding.etPassword
        val loginButton = binding.btnLogin
        val progressBar = binding.progressBar

        lifecycleScope.launchWhenStarted {
            viewModel.uiState.collectLatest { state ->
                when(state){
                    is LoginUiState.Idle -> {}
                    is LoginUiState.Loading ->{
                        loginButton.isEnabled = false
                        progressBar.visibility = android.view.View.VISIBLE
                    }
                    is LoginUiState.Sucess -> {
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    }
                    is LoginUiState.Error -> {
                        loginButton.isEnabled = true
                        progressBar.visibility = android.view.View.GONE
                        Toast.makeText(this@LoginActivity, state.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        loginButton.setOnClickListener {
            val email = emailField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if(email.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "Please fill in the fields.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.login(email, password)
        }

        val txtAccount = findViewById<TextView>(R.id.txtAccount)
        val action = getString(R.string.action_sign_up)
        val prompt = getString(R.string.txtAccount) // "Don't have an account yet?"
        val fullText = getString(R.string.don_t_have_an_account_yet_sign_up, prompt, action)

        val spannable = SpannableString(fullText)
        val startIndex = fullText.indexOf(action)

        if(startIndex != -1){
            spannable.setSpan(
                object : ClickableSpan(){
                    override fun onClick(widget: View) {
                        val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
                        startActivity(intent)
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    }

                    override fun updateDrawState(ds: TextPaint) {
                        ds.color = ContextCompat.getColor(this@LoginActivity, R.color.purple_500)
                        ds.isUnderlineText= false
                    }
                },
                startIndex,
                startIndex + action.length,
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE
            )
        }
        txtAccount.text = spannable
        txtAccount.movementMethod = LinkMovementMethod.getInstance()
        txtAccount.highlightColor = Color.TRANSPARENT
    }

    private fun setupLanguageSpinner(){
        val languages = listOf(
            "English" to "en",
            "Español" to "es"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            languages.map { it.first }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.sLanguage.adapter = adapter


        binding.sLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedLanguage = languages[position].second
                setAppLanguage(selectedLanguage)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

    }

    private fun setAppLanguage(languageCode: String) {
        getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).edit()
            .putString("app_language", languageCode)
            .apply()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val appLocale = LocaleListCompat.forLanguageTags(languageCode)
            AppCompatDelegate.setApplicationLocales(appLocale)
        } else {
            val locale = Locale(languageCode)
            Locale.setDefault(locale)
            val config = Configuration()
            config.setLocale(locale)
            baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)

            val languages = listOf("en", "es")
            val index = languages.indexOf(languageCode)
            if (index != -1) {
                binding.sLanguage.setSelection(index)
            }

            recreate()
        }
    }

    private fun applySavedLanguage() {
        val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val lang = prefs.getString("app_language", "en")
        if (lang != null) {
            val locale = Locale(lang)
            Locale.setDefault(locale)
            val config = android.content.res.Configuration()
            config.setLocale(locale)
            baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
        }
    }
}