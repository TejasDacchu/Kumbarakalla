package com.mindmatrix.kumbarakala

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.mindmatrix.kumbarakala.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Add a professional fade-in animation to the logo
        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        fadeIn.duration = 1500
        binding.ivSplashLogo.startAnimation(fadeIn)

        // Navigate after 2.5 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            checkUserSession()
        }, 2500)
    }

    private fun checkUserSession() {
        val sharedPref = getSharedPreferences("KumbaraKalaPrefs", Context.MODE_PRIVATE)
        val isRegistered = sharedPref.contains("artisan_name")

        val intent = if (isRegistered) {
            Intent(this, HomeActivity::class.java)
        } else {
            Intent(this, LoginActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}
