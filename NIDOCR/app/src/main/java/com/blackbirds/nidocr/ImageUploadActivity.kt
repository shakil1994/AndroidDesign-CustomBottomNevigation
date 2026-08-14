package com.blackbirds.nidocr

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.FileProvider
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.blackbirds.nidocr.databinding.ActivityImageUploadBinding
import com.bumptech.glide.Glide
import com.yalantis.ucrop.UCrop
import com.yalantis.ucrop.UCropActivity
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ImageUploadActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImageUploadBinding

    private var selectedImageUri: Uri? = null
    private lateinit var photoFile: File

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImageUploadBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.layoutUserImage.setOnClickListener {
            showImagePickerDialog()
        }

        // Load saved image from SharedPreferences if exists
        loadImageFromSharedPrefs()
    }

    private fun showImagePickerDialog() {

        val dialogView = layoutInflater.inflate(R.layout.layout_dialog_image_picker, null)
        val dialog = AlertDialog.Builder(this, R.style.CustomDialogStyle)
            .setView(dialogView)
            .create()

        val txtCamera = dialogView.findViewById<AppCompatTextView>(R.id.txtCamera)
        val txtGallery = dialogView.findViewById<AppCompatTextView>(R.id.txtGallery)

        txtCamera.setOnClickListener {
            checkCameraPermission()
            dialog.dismiss()
        }

        txtGallery.setOnClickListener {
            checkGalleryPermission()
            dialog.dismiss()
        }

        dialog.show()
    }

    // --- Camera Methods ---
    private fun checkCameraPermission() {
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent()
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun dispatchTakePictureIntent() {
        photoFile = try {
            createImageFile()
        } catch (ex: Exception) {
            Log.e("MainActivity", "Error creating image file", ex)
            return
        }

        selectedImageUri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            photoFile
        )

        takePictureLauncher.launch(selectedImageUri!!)

        Log.d("TAG", "dispatchTakePictureIntent: $selectedImageUri")
    }

    private fun createImageFile(): File {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES)
        Log.d("ImageUploadActivity", "createImageFile: $timeStamp")
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
    }

    // --- New Gallery Methods ---
    private fun checkGalleryPermission() {
        // For Android 10 (API 29) and above, READ_EXTERNAL_STORAGE is not needed for selecting
        // files using ACTION_GET_CONTENT, but we check for older versions.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q ||
            checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        ) {
            dispatchChooseGalleryIntent()
        } else {
            requestGalleryPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    private fun dispatchChooseGalleryIntent() {
        // The "image/*" type specifies that we only want to show image files.
        chooseGalleryLauncher.launch("image/*")
    }

    // New: Launcher for handling gallery permission request
    private val requestGalleryPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                dispatchChooseGalleryIntent()
            } else {
                Toast.makeText(
                    this,
                    "Gallery permission is required to choose images.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    // New: Launcher for handling the Choose from Gallery intent result
    private val chooseGalleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                startCrop(uri)
            } else {
                Toast.makeText(this, "No image selected.", Toast.LENGTH_SHORT).show()
            }
        }

    private fun startCrop(sourceUri: Uri) {
        val destinationUri = Uri.fromFile(
            File(cacheDir, "cropped_${System.currentTimeMillis()}.jpg")
        )

        val options = UCrop.Options().apply {
            setCompressionQuality(80)
            setCircleDimmedLayer(true)   // Circle crop (for avatar)
            setHideBottomControls(false) // 👈 Show rotate/scale controls
            setFreeStyleCropEnabled(true)
            setAllowedGestures(UCropActivity.SCALE, UCropActivity.ROTATE, UCropActivity.ALL)
        }

        val intent = UCrop.of(sourceUri, destinationUri)
            .withAspectRatio(1f, 1f)   // Square crop for profile pic
            .withMaxResultSize(512, 512)
            .withOptions(options)
            .getIntent(this)

        cropImageLauncher.launch(intent)
    }

    // --- Activity Result Launchers ---
    // Launcher for handling camera permission request
    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                dispatchTakePictureIntent()
            } else {
                Toast.makeText(
                    this,
                    "Camera permission is required to take pictures.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
            if (success) {
                //binding.imgUserAvatar.setImageURI(selectedImageUri)
                selectedImageUri?.let { uri ->
                    startCrop(uri)
                }
            } else {
                Log.e("MainActivity", "Picture capture failed or was canceled.")
                Toast.makeText(this, "Picture not taken.", Toast.LENGTH_SHORT).show()
            }
        }

    private val cropImageLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val resultUri = UCrop.getOutput(result.data!!)
                if (resultUri != null) {
                    selectedImageUri = resultUri
                    //binding.imgUserAvatar.setImageURI(resultUri)
                    Glide.with(this)
                        .load(resultUri)
                        .into(binding.imgUserAvatar)

                    // Save to SharedPreferences
                    saveImageToSharedPrefs(resultUri)
                    Log.e("ImageUploadActivity", "Shakil: $resultUri")

                    // 👉 upload this to Firebase
                    //uploadImageToFirebase(resultUri)
                }
            } else if (result.resultCode == UCrop.RESULT_ERROR) {
                val cropError = UCrop.getError(result.data!!)
                Toast.makeText(this, "Crop failed: ${cropError?.message}", Toast.LENGTH_SHORT)
                    .show()
            }
        }

    private fun saveImageToSharedPrefs(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()
            val encodedImage = Base64.encodeToString(byteArray, Base64.DEFAULT)

            val sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)
            sharedPreferences.edit {
                putString("user_image", encodedImage)
            }
            
            Toast.makeText(this, "Image saved locally", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("ImageUploadActivity", "Error saving image", e)
        }
    }

    private fun loadImageFromSharedPrefs() {
        val sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val encodedImage = sharedPreferences.getString("user_image", null)
        if (encodedImage != null) {
            val imageBytes = Base64.decode(encodedImage, Base64.DEFAULT)
            val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            binding.imgUserAvatar.setImageBitmap(decodedImage)
        }
    }
}
