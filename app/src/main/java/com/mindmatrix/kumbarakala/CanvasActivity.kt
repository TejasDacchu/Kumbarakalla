package com.mindmatrix.kumbarakala

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.mindmatrix.kumbarakala.databinding.ActivityCanvasBinding
import java.io.File
import java.io.FileOutputStream

class CanvasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCanvasBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCanvasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnClear.setOnClickListener {
            binding.potteryCanvas.clearCanvas()
        }

        binding.btnShareDesign.setOnClickListener {
            val bitmap = binding.potteryCanvas.getBitmap()
            shareBitmap(bitmap)
        }
    }

    private fun shareBitmap(bitmap: Bitmap) {
        try {
            val cachePath = File(cacheDir, "images")
            cachePath.mkdirs()
            val stream = FileOutputStream("$cachePath/image.png")
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            val imageFile = File(cachePath, "image.png")
            val contentUri: Uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", imageFile)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Share Pottery Design"))
        } catch (e: Exception) {
            Toast.makeText(this, "Error sharing design: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
