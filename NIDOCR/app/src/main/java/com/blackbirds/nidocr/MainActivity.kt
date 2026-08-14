package com.blackbirds.nidocr

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import java.nio.ByteBuffer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    /*private lateinit var viewFinder: PreviewView
    private lateinit var tvResults: TextView
    private lateinit var tvStatus: TextView
    private var imageCapture: ImageCapture? = null

    // Storage for extracted data
    private var isScanningFront = true
    private val extractedData = mutableMapOf<String, String>()*/

    private lateinit var viewFinder: PreviewView
    private lateinit var tvResults: TextView
    private lateinit var tvStatus: TextView
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService

    // Data Storage
    private var isScanningFront = true
    private val nidData = mutableMapOf<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        /*viewFinder = findViewById(R.id.viewFinder)
        tvResults = findViewById(R.id.tvResults)
        tvStatus = findViewById(R.id.tvStatus)
        val btnCapture = findViewById<Button>(R.id.btnCapture)

        requestPermissionLauncher.launch(Manifest.permission.CAMERA)

        btnCapture.setOnClickListener { takePhoto() }*/

        // Simple Programmatic Layout (You can use XML instead)
        setupUI()

        cameraExecutor = Executors.newSingleThreadExecutor()

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun setupUI() {
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        viewFinder = PreviewView(this).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 800)
        }

        tvStatus = TextView(this).apply {
            text = "STEP 1: SCAN FRONT SIDE"
            textSize = 18f
            setTextColor(android.graphics.Color.RED)
            gravity = android.view.Gravity.CENTER
        }

        val btnCapture = Button(this).apply { text = "CAPTURE PHOTO" }

        tvResults = TextView(this).apply {
            text = "Data will appear here..."
            setPadding(0, 20, 0, 0)
        }

        layout.addView(viewFinder)
        layout.addView(tvStatus)
        layout.addView(btnCapture)
        layout.addView(tvResults)
        setContentView(layout)

        btnCapture.setOnClickListener { takePhoto() }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(viewFinder.surfaceProvider)
            }
            imageCapture = ImageCapture.Builder().build()
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
            } catch (e: Exception) {
                Toast.makeText(this, "Camera init failed", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val capture = imageCapture ?: return
        capture.takePicture(ContextCompat.getMainExecutor(this), object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bitmap = image.toBitmap()
                processImage(bitmap)
                image.close()
            }
        })
    }

    private fun processImage(bitmap: Bitmap) {
        val recognizer = TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
        val inputImage = InputImage.fromBitmap(bitmap, 0)

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                if (isScanningFront) {
                    parseFront(visionText.text)
                    isScanningFront = false
                    tvStatus.text = "STEP 2: SCAN BACK SIDE"
                    Toast.makeText(this, "Front Side Captured!", Toast.LENGTH_SHORT).show()
                } else {
                    parseBack(visionText.text)
                    displayFinalData()
                }
            }
    }

    private fun parseFront(text: String) {
        // Split by new line and trim spaces
        val lines = text.split("\n").map { it.trim() }

        // Pattern for NID number: 10 (Smart), 13 (Old), or 17 (Old + Year) digits
        val nidNumberRegex = Regex("(\\d{10}|\\d{13}|\\d{17})")

        lines.forEachIndexed { i, line ->
            when {
                // -- NAME (BANGLA) --
                line == "নাম" || line == "নাম:" -> {
                    nidData["name_ban"] = lines.getOrNull(i + 1) ?: ""
                }
                line.startsWith("নাম:") -> {
                    nidData["name_ban"] = line.replace("নাম:", "").trim()
                }

                // -- NAME (ENGLISH) --
                line == "Name" || line == "Name:" -> {
                    nidData["name_en"] = lines.getOrNull(i + 1) ?: ""
                }
                line.startsWith("Name:") -> {
                    nidData["name_en"] = line.replace("Name:", "").trim()
                }

                // -- FAMILY NAMES --
                line.contains("পিতা") -> {
                    nidData["father"] = line.substringAfter(":").trim().ifEmpty { lines.getOrNull(i+1) ?: "" }
                }
                line.contains("মাতা") -> {
                    nidData["mother"] = line.substringAfter(":").trim().ifEmpty { lines.getOrNull(i+1) ?: "" }
                }

                // -- DATE OF BIRTH --
                line.contains("Date of Birth", ignoreCase = true) -> {
                    // Extracts the date part like "01 Jan 1990"
                    nidData["dob"] = line.substringAfter("Birth").replace(":", "").trim()
                }

                // -- NID NUMBER --
                line.contains("ID NO", ignoreCase = true) || line.contains("NID No", ignoreCase = true) -> {
                    val match = nidNumberRegex.find(line) ?: nidNumberRegex.find(lines.getOrNull(i + 1) ?: "")
                    if (match != null) nidData["nid_no"] = match.value
                }
            }
        }
    }

    private fun parseBack(text: String) {
        // Join all text into one string for easier searching
        val cleanText = text.replace("\n", " ")

        if (cleanText.contains("ঠিকানা")) {
            // Extract everything after "ঠিকানা" but before "রক্তের গ্রুপ" (Blood Group)
            val addressPart = cleanText
                .substringAfter("ঠিকানা")
                .substringAfter(":") // In case there is a colon
                .substringBefore("রক্তের গ্রুপ")
                .substringBefore("Blood Group")
                .trim()

            nidData["address"] = addressPart
        }
    }

    private fun displayFinalData() {
        tvResults.text = """
            Extract Result:
            ---------------------------
            NID No: ${nidData["nid_no"] ?: "Not Found"}
            নাম (বাংলা): ${nidData["name_ban"]}
            Name (Eng): ${nidData["name_en"]}
            Father: ${nidData["father"]}
            Mother: ${nidData["mother"]}
            DOB: ${nidData["dob"]}
            Address: ${nidData["address"]}
        """.trimIndent()
    }

    private fun ImageProxy.toBitmap(): Bitmap {
        val buffer: ByteBuffer = planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) startCamera()
    }

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    /*private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> if (isGranted) startCamera() }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(viewFinder.surfaceProvider) }
            imageCapture = ImageCapture.Builder().build()
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
            } catch (e: Exception) { }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val capture = imageCapture ?: return
        capture.takePicture(ContextCompat.getMainExecutor(this), object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bitmap = image.toBitmap()
                processNID(bitmap)
                image.close()
            }
        })
    }

    private fun processNID(bitmap: Bitmap) {
        val recognizer = TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
        val inputImage = InputImage.fromBitmap(bitmap, 0)

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val rawText = visionText.text
                if (isScanningFront) {
                    parseFrontSide(rawText)
                    isScanningFront = false
                    tvStatus.text = "Step 2: Scan Back Side (Address)"
                    Toast.makeText(this, "Front Side Captured!", Toast.LENGTH_SHORT).show()
                } else {
                    parseBackSide(rawText)
                    displayFinalData()
                }
            }
    }

    private fun parseFrontSide(text: String) {
        val lines = text.split("\n").map { it.trim() }
        lines.forEachIndexed { i, line ->
            when {
                line.contains("নাম") -> extractedData["name_bn"] = lines.getOrNull(i + 1) ?: ""
                line.contains("Name") -> extractedData["name_en"] = lines.getOrNull(i + 1) ?: ""
                line.contains("পিতা") -> extractedData["father"] = lines.getOrNull(i + 1) ?: ""
                line.contains("মাতা") -> extractedData["mother"] = lines.getOrNull(i + 1) ?: ""
                line.contains("Date of Birth") -> extractedData["dob"] = line.replace("Date of Birth", "").trim()
            }
        }
    }

    private fun parseBackSide(text: String) {
        // Look for "ঠিকানা" and capture everything until "Blood Group"
        if (text.contains("ঠিকানা")) {
            val addressPart = text.substringAfter("ঠিকানা:").substringBefore("Blood Group").trim()
            extractedData["address"] = addressPart
        }
    }

    private fun displayFinalData() {
        val finalDisplay = """
            Name (Bangla): ${extractedData["name_bn"]}
            Name (English): ${extractedData["name_en"]}
            Father's Name: ${extractedData["father"]}
            Mother's Name: ${extractedData["mother"]}
            Date of Birth: ${extractedData["dob"]}
            Address: ${extractedData["address"]}
        """.trimIndent()
        tvResults.text = finalDisplay
        tvStatus.text = "Scanning Complete"
    }

    private fun ImageProxy.toBitmap(): Bitmap {
        val buffer: ByteBuffer = planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }*/
}