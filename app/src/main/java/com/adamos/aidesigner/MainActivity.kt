package com.adamos.aidesigner

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.adamos.aidesigner.adapter.GarmentAdapter
import com.adamos.aidesigner.adapter.DesignResultsAdapter
import com.adamos.aidesigner.databinding.ActivityMainBinding
import com.adamos.aidesigner.model.BodyShape
import com.adamos.aidesigner.model.GarmentType
import com.adamos.aidesigner.model.Gender
import com.adamos.aidesigner.viewmodel.DesignViewModel
import java.io.File
import java.io.OutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: DesignViewModel by viewModels()
    private lateinit var garmentAdapter: GarmentAdapter
    private lateinit var resultsAdapter: DesignResultsAdapter
    private var currentPhotoUri: Uri? = null

    // Camera launcher
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            currentPhotoUri?.let { uri ->
                viewModel.setFabricImage(uri)
                showFabricPreview(uri)
            }
        }
    }

    // Gallery launcher
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.setFabricImage(it)
            showFabricPreview(it)
        }
    }

    // Permission launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            showImageSourceDialog()
        } else {
            Toast.makeText(this, "Permissions required to access images", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupGarmentRecyclerView()
        setupResultsRecyclerView()
        setupBodyShapeDropdown()
        setupClickListeners()
        setupObservers()
    }

    private fun setupBodyShapeDropdown() {
        val shapes = BodyShape.entries.map { it.displayName }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, shapes)
        binding.actvBodyShape.setAdapter(adapter)
        binding.actvBodyShape.setText(BodyShape.AVERAGE.displayName, false)
        
        binding.actvBodyShape.setOnItemClickListener { _, _, position, _ ->
            viewModel.setBodyShape(BodyShape.entries[position])
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_gallery -> {
                    // Show saved designs
                    true
                }
                R.id.action_settings -> {
                    showSettingsDialog()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupGarmentRecyclerView() {
        garmentAdapter = GarmentAdapter(GarmentType.getAll()) { garmentType ->
            viewModel.selectGarmentType(garmentType)
        }
        binding.rvGarmentTypes.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 3)
            adapter = garmentAdapter
        }
    }

    private fun setupResultsRecyclerView() {
        resultsAdapter = DesignResultsAdapter(
            onClick = { design ->
                val intent = Intent(this, DesignResultActivity::class.java).apply {
                    putExtra("IMAGE_URL", design.imageUrl)
                    putExtra("GARMENT_TYPE", design.garmentType.displayName)
                    putExtra("PROMPT", design.prompt)
                }
                startActivity(intent)
            },
            onFavorite = { design ->
                viewModel.toggleFavorite(design)
            },
            onSave = { design ->
                saveDesignToDevice(design)
            }
        )
        binding.rvResults.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = resultsAdapter
        }
    }

    private fun setupClickListeners() {
        binding.ivFabricPreview.setOnClickListener { checkPermissionsAndPickImage() }
        binding.layoutUploadPlaceholder.setOnClickListener { checkPermissionsAndPickImage() }
        binding.btnCamera.setOnClickListener { openCamera() }
        binding.btnGallery.setOnClickListener { openGallery() }

        binding.btnGenerate.setOnClickListener {
            if (validateInputs()) {
                viewModel.generateDesigns()
            }
        }

        binding.sliderNumDesigns.addOnChangeListener { _, value, _ ->
            binding.tvNumDesigns.text = value.toInt().toString()
            viewModel.setNumDesigns(value.toInt())
        }

        binding.rgGender.setOnCheckedChangeListener { _, checkedId ->
            val gender = when (checkedId) {
                R.id.rbMale -> Gender.MALE
                R.id.rbUnisex -> Gender.UNISEX
                else -> Gender.FEMALE
            }
            viewModel.setGender(gender)
        }

        binding.etWeight.doOnTextChanged { text, _, _, _ ->
            viewModel.setWeightDescription(text.toString())
        }

        binding.etFabricDescription.doOnTextChanged { text, _, _, _ ->
            viewModel.setFabricDescription(text.toString())
        }

        binding.etFabricColor.doOnTextChanged { text, _, _, _ ->
            viewModel.setFabricColor(text.toString())
        }
    }

    private fun setupObservers() {
        viewModel.fabricImageUri.observe(this) { uri ->
            if (uri == null) {
                binding.layoutUploadPlaceholder.visibility = View.VISIBLE
                binding.ivFabricPreview.visibility = View.GONE
            } else {
                showFabricPreview(uri)
            }
        }

        viewModel.generationStatus.observe(this) { status ->
            updateProgressUI(status)
        }

        viewModel.designResults.observe(this) { results ->
            if (results.isNotEmpty()) {
                binding.layoutResults.visibility = View.VISIBLE
                resultsAdapter.submitList(results)
            }
        }
    }

    private fun checkPermissionsAndPickImage() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        val allGranted = permissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) {
            showImageSourceDialog()
        } else {
            permissionLauncher.launch(permissions)
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("📷 Take Photo", "🖼️ Choose from Gallery")
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Select Fabric Image")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun openCamera() {
        val photoFile = File.createTempFile(
            "fabric_${System.currentTimeMillis()}",
            ".jpg",
            externalCacheDir
        )
        currentPhotoUri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            photoFile
        )
        currentPhotoUri?.let { cameraLauncher.launch(it) }
    }

    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    private fun showFabricPreview(uri: Uri) {
        binding.layoutUploadPlaceholder.visibility = View.GONE
        binding.ivFabricPreview.visibility = View.VISIBLE
        Glide.with(this)
            .load(uri)
            .centerCrop()
            .into(binding.ivFabricPreview)
    }

    private fun validateInputs(): Boolean {
        return true
    }

    private fun updateProgressUI(status: com.adamos.aidesigner.model.GenerationStatus) {
        if (status.isGenerating) {
            binding.layoutProgress.visibility = View.VISIBLE
            binding.progressIndicator.setProgressCompat(status.progress, true)
            binding.tvProgressMessage.text = status.message
            binding.btnGenerate.isEnabled = false
            binding.btnGenerate.text = "Generating..."
            binding.cardError.visibility = View.GONE
        } else {
            binding.layoutProgress.visibility = View.GONE
            binding.btnGenerate.isEnabled = true
            binding.btnGenerate.text = "Generate Designs"
        }

        if (status.error != null) {
            binding.cardError.visibility = View.VISIBLE
            binding.tvErrorMessage.text = status.error
        }
    }

    private fun showSettingsDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("AI Engine Info")
            .setMessage("The app uses state-of-the-art Generative AI to visualize fashion designs based on your fabric and body criteria.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun saveDesignToDevice(design: com.adamos.aidesigner.model.DesignResult) {
        val toast = Toast.makeText(this, "Preparing high-quality download...", Toast.LENGTH_SHORT)
        toast.show()

        Glide.with(this)
            .asBitmap()
            .load(design.imageUrl)
            .timeout(30000)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    saveBitmapToGallery(resource, "Design_${design.id.take(8)}")
                }

                override fun onLoadCleared(placeholder: Drawable?) {}

                override fun onLoadFailed(errorDrawable: Drawable?) {
                    Toast.makeText(this@MainActivity, "Download failed. Please check your network.", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun saveBitmapToGallery(bitmap: Bitmap, filename: String) {
        val outputStream: OutputStream?
        val imageUri: Uri?

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "$filename.jpg")
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/AI_Designer")
                }
                imageUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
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
                runOnUiThread {
                    Toast.makeText(this, "Design saved successfully!", Toast.LENGTH_LONG).show()
                }
            } ?: throw Exception("Could not open output stream")
        } catch (e: Exception) {
            runOnUiThread {
                Toast.makeText(this, "Save failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
