package com.mindmatrix.kumbarakala

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.mindmatrix.kumbarakala.data.Artisan
import com.mindmatrix.kumbarakala.databinding.ActivityArtisanBioBinding
import com.mindmatrix.kumbarakala.ui.ArtisanViewModel
import com.mindmatrix.kumbarakala.ui.ArtisanViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ArtisanBioActivity : AppCompatActivity() {
    private lateinit var binding: ActivityArtisanBioBinding
    private val viewModel: ArtisanViewModel by viewModels {
        ArtisanViewModelFactory((application as KumbaraKalaApplication).artisanRepository)
    }

    private var selectedPhotoUri: Uri? = null
    private var currentArtisan: Artisan? = null

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedPhotoUri = it
            savePhotoToInternalStorage(it)
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            pickPhoto.launch("image/*")
        } else {
            Toast.makeText(this, "Permission denied to pick photo", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityArtisanBioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        observeArtisan()

        binding.btnEditProfile.setOnClickListener {
            showEditMode(currentArtisan)
        }

        binding.btnPickPhoto.setOnClickListener {
            checkPermissionAndPickPhoto()
        }

        binding.btnSaveProfile.setOnClickListener {
            saveProfile()
        }
    }

    private fun observeArtisan() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.artisan.collect { artisan ->
                    if (artisan == null) {
                        showEditMode(null)
                    } else {
                        showViewMode(artisan)
                    }
                }
            }
        }
    }

    private fun checkPermissionAndPickPhoto() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            pickPhoto.launch("image/*")
        } else {
            requestPermissionLauncher.launch(permission)
        }
    }

    private fun showViewMode(artisan: Artisan) {
        currentArtisan = artisan
        binding.layoutViewMode.visibility = View.VISIBLE
        binding.layoutEditMode.visibility = View.GONE

        binding.tvFullName.text = artisan.fullName
        binding.tvLocation.text = "${artisan.village}, ${artisan.district}"
        binding.tvGeneration.text = "${artisan.generation} Generation Artisan"
        binding.tvBio.text = artisan.bio

        Glide.with(this)
            .load(artisan.photoPath)
            .placeholder(R.drawable.appicon)
            .circleCrop()
            .into(binding.ivArtisanPhoto)
    }

    private fun showEditMode(artisan: Artisan?) {
        binding.layoutViewMode.visibility = View.GONE
        binding.layoutEditMode.visibility = View.VISIBLE

        artisan?.let {
            binding.etFullName.setText(it.fullName)
            binding.etVillage.setText(it.village)
            binding.etDistrict.setText(it.district)
            binding.etGeneration.setText(it.generation)
            binding.etBio.setText(it.bio)
            selectedPhotoUri = if (it.photoPath.isNotEmpty()) Uri.parse(it.photoPath) else null
        }
    }

    private fun saveProfile() {
        val name = binding.etFullName.text.toString().trim()
        val village = binding.etVillage.text.toString().trim()
        val district = binding.etDistrict.text.toString().trim()
        val generation = binding.etGeneration.text.toString().trim()
        val bio = binding.etBio.text.toString().trim()

        if (name.isEmpty() || village.isEmpty()) {
            Toast.makeText(this, "Name and Village are required", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val photoPath = selectedPhotoUri?.toString() ?: currentArtisan?.photoPath ?: ""

            val artisan = Artisan(
                id = 1,
                fullName = name,
                village = village,
                district = district,
                generation = generation,
                contact = currentArtisan?.contact ?: "",
                bio = bio,
                photoPath = photoPath
            )
            viewModel.insert(artisan)
            
            // Sync with SharedPreferences
            val sharedPref = getSharedPreferences("KumbaraKalaPrefs", Context.MODE_PRIVATE)
            with(sharedPref.edit()) {
                putString("artisan_name", name)
                putString("village_name", village)
                apply()
            }

            withContext(Dispatchers.Main) {
                Toast.makeText(this@ArtisanBioActivity, "Profile Saved", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun savePhotoToInternalStorage(uri: Uri) {
        lifecycleScope.launch(Dispatchers.IO) {
            val fileName = "artisan_profile.jpg"
            val file = File(filesDir, fileName)
            try {
                contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                selectedPhotoUri = Uri.fromFile(file)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
