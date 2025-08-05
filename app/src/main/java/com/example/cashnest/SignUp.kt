package com.example.cashnest

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SignUp : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val emailInput = findViewById<EditText>(R.id.email_input)
        val userName = findViewById<EditText>(R.id.name_input)
        val passwordInput = findViewById<EditText>(R.id.password_input)
        val passwordConfirm = findViewById<EditText>(R.id.password_confirm)
        val register = findViewById<Button>(R.id.login_button)
        val checkbox = findViewById<CheckBox>(R.id.terms_checkbox)
        val sign = findViewById<TextView>(R.id.sign_up_link)

        register.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val username = userName.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val confirmPass = passwordConfirm.text.toString().trim()

            // Validate all fields are filled
            if (email.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validate email format
            if (!isValidEmail(email)) {
                emailInput.error = "Please enter a valid email address"
                return@setOnClickListener
            }

            // Validate password match
            if (password != confirmPass) {
                passwordConfirm.error = "Passwords do not match"
                return@setOnClickListener
            }

            // Validate password strength (optional)
            if (password.length < 6) {
                passwordInput.error = "Password should be at least 6 characters"
                return@setOnClickListener
            }

            if (!checkbox.isChecked) {
                Toast.makeText(this, "Please accept the terms and conditions", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save credentials
            val sharedpref = getSharedPreferences("UserCredentials", MODE_PRIVATE)
            with(sharedpref.edit()) {
                putString("email", email)
                putString("Username", username)
                putString("password", password)
                apply()
            }

            Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, SignIn::class.java))
            finish()
        }

        sign.setOnClickListener {
            startActivity(Intent(this, SignIn::class.java))
            finish()
        }
    }

    // Email validation function
    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}