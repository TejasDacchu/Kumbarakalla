package com.mindmatrix.kumbarakala

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.mindmatrix.kumbarakala.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Kumbara-Kala"

        val sharedPref = getSharedPreferences("KumbaraKalaPrefs", Context.MODE_PRIVATE)
        val name = sharedPref.getString("artisan_name", "Artisan")
        binding.tvWelcome.text = "Welcome, $name!"

        binding.cardMyProducts.setOnClickListener {
            startActivity(Intent(this, ProductCatalogActivity::class.java))
        }

        binding.cardCreateStory.setOnClickListener {
            startActivity(Intent(this, StoryCardActivity::class.java))
        }

        binding.cardMyProfile.setOnClickListener {
            startActivity(Intent(this, ArtisanBioActivity::class.java))
        }

        binding.btnSignOut.setOnClickListener {
            logout()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                logout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun logout() {
        val sharedPref = getSharedPreferences("KumbaraKalaPrefs", Context.MODE_PRIVATE)
        sharedPref.edit().clear().apply()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
