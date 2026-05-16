package com.mindmatrix.kumbarakala

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.mindmatrix.kumbarakala.data.Product
import com.mindmatrix.kumbarakala.databinding.ActivityAddProductBinding
import com.mindmatrix.kumbarakala.ui.ProductViewModel
import com.mindmatrix.kumbarakala.ui.ProductViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class AddProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddProductBinding
    private val viewModel: ProductViewModel by viewModels {
        ProductViewModelFactory((application as KumbaraKalaApplication).productRepository)
    }

    private var selectedImageUri: Uri? = null
    private var isEditMode = false
    private var currentProductId = 0
    private var existingImagePath = ""

    private val categories = arrayOf("Cookware", "Decor", "Religious", "Storage", "Planters")

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.ivProductPreview.visibility = View.VISIBLE
            binding.ivProductPreview.alpha = 1.0f
            binding.ivProductPreview.setImageURI(it)
            binding.btnAddImage.text = "Change Image"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinner()

        val productId = intent.getIntExtra("EXTRA_PRODUCT_ID", -1)
        if (productId != -1) {
            isEditMode = true
            currentProductId = productId
            binding.tvTitle.text = "Edit Product"
            loadProductData(productId)
        }

        binding.btnAddImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnSaveProduct.setOnClickListener {
            saveProduct()
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun loadProductData(id: Int) {
        lifecycleScope.launch {
            val product = (application as KumbaraKalaApplication).productRepository.getProductById(id)
            product?.let {
                binding.etProductName.setText(it.name)
                binding.etProductPrice.setText(it.price.toString())
                binding.etProductDescription.setText(it.description)
                binding.spinnerCategory.setSelection(categories.indexOf(it.category))
                
                if (it.imagePath.isNotEmpty()) {
                    existingImagePath = it.imagePath
                    binding.ivProductPreview.visibility = View.VISIBLE
                    binding.ivProductPreview.alpha = 1.0f
                    Glide.with(this@AddProductActivity)
                        .load(it.imagePath)
                        .into(binding.ivProductPreview)
                    binding.btnAddImage.text = "Change Image"
                }
            }
        }
    }

    private fun saveProduct() {
        val name = binding.etProductName.text.toString().trim()
        val priceStr = binding.etProductPrice.text.toString().trim()
        val description = binding.etProductDescription.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()

        if (name.isEmpty() || priceStr.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_fill_fields), Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull() ?: 0.0
        
        lifecycleScope.launch(Dispatchers.IO) {
            val imagePath = selectedImageUri?.let { uri ->
                saveImageToInternalStorage(uri)
            } ?: existingImagePath

            val sharedPref = getSharedPreferences("KumbaraKalaPrefs", Context.MODE_PRIVATE)
            val artisanName = sharedPref.getString("artisan_name", "Unknown") ?: "Unknown"
            val village = sharedPref.getString("village_name", "Unknown") ?: "Unknown"

            val product = Product(
                id = if (isEditMode) currentProductId else 0,
                name = name,
                description = description,
                price = price,
                category = category, 
                imagePath = imagePath,
                artisanName = artisanName,
                village = village
            )

            if (isEditMode) {
                viewModel.update(product)
            } else {
                viewModel.insert(product)
            }
            
            withContext(Dispatchers.Main) {
                Toast.makeText(this@AddProductActivity, getString(R.string.product_saved), Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String {
        val fileName = "product_${System.currentTimeMillis()}.jpg"
        val file = File(filesDir, fileName)
        return try {
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}
