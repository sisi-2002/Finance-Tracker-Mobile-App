package com.example.cashnest.ui

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cashnest.R
import com.example.cashnest.Start

class Account : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var edtName: EditText
    private lateinit var edtEmail: EditText
    private lateinit var btnLogout: Button




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_account)

        // Initialize views
        edtName = findViewById(R.id.edtname)
        edtEmail = findViewById(R.id.edtemailin)
        btnLogout = findViewById(R.id.btnlogout)

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("UserCredentials", MODE_PRIVATE)

        // Load and display user data
        loadUserData()

        // Set up logout button click listener
        btnLogout.setOnClickListener {
            logoutUser()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun loadUserData() {
        // Retrieve user data from SharedPreferences
        val username = sharedPreferences.getString("Username", "")
        val email = sharedPreferences.getString("email", "")

        // Set the retrieved data to the EditText fields
        edtName.setText(username)
        edtEmail.setText(email)

        // Make fields non-editable (optional)
        edtName.isEnabled = false
        edtEmail.isEnabled = false
    }

    private fun logoutUser() {
        // Clear only the login state without deleting credentials
        val editor = sharedPreferences.edit()
        editor.putBoolean("isLoggedIn", false) // Add this flag if you're using it
        editor.apply()

        // Navigate to Start activity with cleared back stack
        Intent(this, Start::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(this)
        }

        // Finish current activity
        finish()

        // Show logout message
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
    }

}