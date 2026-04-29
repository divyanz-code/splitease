package com.splitease.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.splitease.databinding.ActivityRegisterBinding
import com.splitease.ui.dashboard.MainActivity
import com.splitease.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.editText?.text.toString().trim()
            val email = binding.etEmail.editText?.text.toString().trim()
            val displayName = binding.etDisplayName.editText?.text.toString().trim()
            val password = binding.etPassword.editText?.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.editText?.text.toString().trim()

            if (validateInput(username, email, password, confirmPassword)) {
                viewModel.register(
                    username, email, password,
                    if (displayName.isNotEmpty()) displayName else null
                )
            }
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun validateInput(username: String, email: String,
                              password: String, confirmPassword: String): Boolean {
        var valid = true
        if (username.isEmpty() || username.length < 3) {
            binding.etUsername.error = "Username must be at least 3 characters"
            valid = false
        } else binding.etUsername.error = null

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Valid email is required"
            valid = false
        } else binding.etEmail.error = null

        if (password.isEmpty() || password.length < 6) {
            binding.etPassword.error = "Password must be at least 6 characters"
            valid = false
        } else binding.etPassword.error = null

        if (password != confirmPassword) {
            binding.etConfirmPassword.error = "Passwords don't match"
            valid = false
        } else binding.etConfirmPassword.error = null

        return valid
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnRegister.isEnabled = !isLoading
        }

        viewModel.registerResult.observe(this) { result ->
            result.onSuccess {
                Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finishAffinity()
            }.onFailure { error ->
                Toast.makeText(this, error.message ?: "Registration failed", Toast.LENGTH_LONG).show()
            }
        }
    }
}
