package com.adamos.aidesigner

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.adamos.aidesigner.databinding.ActivityDesignResultBinding
import java.io.File
import java.io.OutputStream

class DesignResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDesignResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDesignResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val imageUrl = intent.getStringExtra("IMAGE_URL") ?: ""
        val garmentType = intent.getStringExtra("GARMENT_TYPE") ?: ""
        val prompt = intent.getStringExtra("PROMPT") ?: ""

        binding.toolbar.title = garmentType
        binding.toolbar.setNavigationOnClickListener { finish() }

        Glide.with(this)
            .load(imageUrl)
            .placeholder(R.drawable.placeholder_design)
            .error(R.drawable.ic_error)
            .into(binding.ivDesignFull)

        binding.fabSave.setOnClickListener {
            saveToGallery(imageUrl)
        }

        binding.fabShare.setOnClickListener {
            // Share design
            shareDesign(imageUrl)
        }
    }

    private fun saveToGallery(imageUrl: String) {
        Toast.makeText(this, "Saving to gallery...", Toast.LENGTH_SHORT).show()

        Glide.with(this)
            .asBitmap()
            .load(imageUrl)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    val filename = "Design_${System.currentTimeMillis()}"
                    saveBitmapToGallery(resource, filename)
                }

                override fun onLoadCleared(placeholder: Drawable?) {}

                override fun onLoadFailed(errorDrawable: Drawable?) {
                    Toast.makeText(this@DesignResultActivity, "Save failed", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun saveBitmapToGallery(bitmap: Bitmap, filename: String) {
        val outputStream: OutputStream?
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "$filename.jpg")
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/AI_Designer")
                }
                val imageUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                outputStream = imageUri?.let { contentResolver.openOutputStream(it) }
            } else {
                val imagesDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES).toString()
                val folder = File(imagesDir, "AI_Designer")
                if (!folder.exists()) folder.mkdirs()
                val image = File(folder, "$filename.jpg")
                outputStream = image.outputStream()
            }

            outputStream?.use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
                Toast.makeText(this, "Design saved!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareDesign(imageUrl: String) {
        val shareIntent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            putExtra(android.content.Intent.EXTRA_TEXT, "Check out my AI-designed fashion! $imageUrl")
            type = "text/plain"
        }
        startActivity(android.content.Intent.createChooser(shareIntent, "Share Design"))
    }
}