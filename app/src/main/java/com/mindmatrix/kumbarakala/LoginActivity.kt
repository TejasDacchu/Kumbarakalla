package com.mindmatrix.kumbarakala

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.mindmatrix.kumbarakala.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("KumbaraKalaPrefs", Context.MODE_PRIVATE)
        if (sharedPref.contains("artisan_name")) {
            navigateToHome()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEnterApp.setOnClickListener {
            val name = binding.etArtisanName.text.toString().trim()
            val phone = binding.etPhoneNumber.text.toString().trim()
            val village = binding.etVillageName.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || village.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                saveArtisanDetails(name, phone, village)
                navigateToHome()
            }
        }
    }

    private fun saveArtisanDetails(name: String, phone: String, village: String) {
        val sharedPref = getSharedPreferences("KumbaraKalaPrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("artisan_name", name)
            putString("phone_number", phone)
            putString("village_name", village)
            apply()
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }
}
