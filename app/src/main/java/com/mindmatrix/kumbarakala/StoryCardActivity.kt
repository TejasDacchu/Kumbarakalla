package com.mindmatrix.kumbarakala

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.mindmatrix.kumbarakala.data.Product
import com.mindmatrix.kumbarakala.databinding.ActivityStoryCardBinding
import com.mindmatrix.kumbarakala.ui.ProductViewModel
import com.mindmatrix.kumbarakala.ui.ProductViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class StoryCardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStoryCardBinding
    private val viewModel: ProductViewModel by viewModels {
        ProductViewModelFactory((application as KumbaraKalaApplication).productRepository)
    }

    private var productList: List<Product> = emptyList()
    private var generatedBitmap: Bitmap? = null

    private val requestWritePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) saveToGallery() else Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryCardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Create Story Card"

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allProducts.collect { products ->
                    productList = products
                    val names = products.map { it.name }
                    val adapter = ArrayAdapter(this@StoryCardActivity, android.R.layout.simple_spinner_item, names)
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    binding.spinnerProducts.adapter = adapter
                }
            }
        }

        binding.btnGenerate.setOnClickListener {
            val position = binding.spinnerProducts.selectedItemPosition
            if (productList.isNotEmpty() && position >= 0) {
                generateCard(productList[position])
            } else {
                Toast.makeText(this, "No products available", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnShare.setOnClickListener { shareOnWhatsApp() }
        binding.btnSave.setOnClickListener { saveToGallery() }
    }

    private fun generateCard(product: Product) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                var bitmap: Bitmap? = null
                if (product.imagePath.isNotEmpty()) {
                    try {
                        val uri = Uri.parse(product.imagePath)
                        val inputStream = contentResolver.openInputStream(uri)
                        bitmap = BitmapFactory.decodeStream(inputStream)
                        inputStream?.close()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // If bitmap is still null (failed to load or no path), create a placeholder
                if (bitmap == null) {
                    bitmap = Bitmap.createBitmap(1000, 1000, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    canvas.drawColor(Color.parseColor("#D2B48C")) // Terracotta light
                }

                val resultBitmap = drawOnBitmap(bitmap!!, product)
                withContext(Dispatchers.Main) {
                    generatedBitmap = resultBitmap
                    binding.ivGeneratedCard.setImageBitmap(resultBitmap)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@StoryCardActivity, "Error generating card: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun drawOnBitmap(original: Bitmap, product: Product): Bitmap {
        val bitmap = original.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(bitmap)
        val width = bitmap.width
        val height = bitmap.height

        // Semi-transparent dark rectangle at the bottom 40%
        val paint = Paint().apply {
            color = Color.parseColor("#99000000") // Slightly darker for better contrast
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, height * 0.5f, width.toFloat(), height.toFloat(), paint)

        // Benefit Text (size based on bitmap height)
        val textSizeBenefit = height * 0.05f
        val textPaint = Paint().apply {
            color = Color.WHITE
            textSize = textSizeBenefit
            isAntiAlias = true
            typeface = Typeface.DEFAULT_BOLD
        }

        val benefitText = when {
            binding.rbHealth.isChecked -> "This clay pot maintains pH balance and keeps your food 100% chemical-free"
            binding.rbEco.isChecked -> "Biodegradable and plastic-free — nature's own container, zero waste"
            binding.rbCultural.isChecked -> "Handcrafted by generations of Kumbara artisans — Karnataka's living heritage"
            else -> "Nature's own container, handcrafted with tradition"
        }

        drawMultilineText(canvas, benefitText, 40f, height * 0.58f, textPaint, width - 80)

        // Product Name and Price
        val subPaint = Paint().apply {
            color = Color.WHITE
            textSize = height * 0.04f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("${product.name} | ₹${product.price}", 40f, height * 0.85f, subPaint)

        // Artisan Details
        val sharedPref = getSharedPreferences("KumbaraKalaPrefs", Context.MODE_PRIVATE)
        val detailPaint = Paint().apply {
            color = Color.WHITE
            textSize = height * 0.03f
            isAntiAlias = true
        }
        val name = product.artisanName.ifEmpty { sharedPref.getString("artisan_name", "Artisan") ?: "Artisan" }
        val village = product.village.ifEmpty { sharedPref.getString("village_name", "Local Village") ?: "Local Village" }
        val phone = sharedPref.getString("phone_number", "") ?: ""
        
        canvas.drawText("Maker: $name | $village", 40f, height - 70f, detailPaint)
        if (phone.isNotEmpty()) {
            canvas.drawText("Contact: $phone", 40f, height - 30f, detailPaint)
        }

        return bitmap
    }

    private fun drawMultilineText(canvas: Canvas, text: String, x: Float, y: Float, paint: Paint, maxWidth: Int) {
        val words = text.split(" ")
        var line = ""
        var currentY = y
        for (word in words) {
            val testLine = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(testLine) < maxWidth) {
                line = testLine
            } else {
                canvas.drawText(line, x, currentY, paint)
                line = word
                currentY += paint.textSize * 1.3f
            }
        }
        canvas.drawText(line, x, currentY, paint)
    }

    private fun shareOnWhatsApp() {
        val bitmap = generatedBitmap ?: return
        lifecycleScope.launch(Dispatchers.IO) {
            val file = File(externalCacheDir, "story_card.png")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            val uri = FileProvider.getUriForFile(this@StoryCardActivity, "$packageName.fileprovider", file)
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                setPackage("com.whatsapp")
            }
            withContext(Dispatchers.Main) {
                try { startActivity(intent) } catch (e: Exception) {
                    startActivity(android.content.Intent.createChooser(intent, "Share via Chooser"))
                }
            }
        }
    }

    private fun saveToGallery() {
        val bitmap = generatedBitmap ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestWritePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val filename = "KumbaraKala_${System.currentTimeMillis()}.jpg"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/KumbaraKala")
                }
                val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                uri?.let { contentResolver.openOutputStream(it)?.use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out) } }
            } else {
                // Fallback for API < 29
                val imagesDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES)
                val file = File(imagesDir, filename)
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it) }
                // Notify gallery
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DATA, file.absolutePath)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                }
                contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            }
            withContext(Dispatchers.Main) { Toast.makeText(this@StoryCardActivity, "Card saved to gallery!", Toast.LENGTH_SHORT).show() }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
