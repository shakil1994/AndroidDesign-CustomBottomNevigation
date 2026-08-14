package com.blackbirds.nidocr

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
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
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.text.compareTo
import kotlin.text.get
import kotlin.text.lines

class NIDDataActivity : AppCompatActivity() {

//    private lateinit var tvResults: TextView
//    private lateinit var viewFinder: PreviewView
//    private lateinit var cameraExecutor: ExecutorService
//
//    private val recognizer = TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())

    private lateinit var viewFinder: PreviewView
    private lateinit var tvResults: TextView
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService

    private val recognizer = TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_niddata)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

//        tvResults = findViewById(R.id.tvResults)
//        viewFinder = findViewById(R.id.viewFinder)
//        cameraExecutor = Executors.newSingleThreadExecutor()
//
//        if (allPermissionsGranted()) {
//            startCamera()
//        } else {
//            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, 10)
//        }

        viewFinder = findViewById(R.id.viewFinder)
        tvResults = findViewById(R.id.tvResults)
        val captureButton = findViewById<Button>(R.id.captureButton)

        cameraExecutor = Executors.newSingleThreadExecutor()

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 101)
        }

        captureButton.setOnClickListener { takePhoto() }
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
                Toast.makeText(this, "Camera setup failed", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return

        imageCapture.takePicture(ContextCompat.getMainExecutor(this), object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(imageProxy: ImageProxy) {
                processCapturedImage(imageProxy)
            }

            override fun onError(exception: ImageCaptureException) {
                Toast.makeText(baseContext, "Capture failed", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun processCapturedImage(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    tvResults.text = formatNidData(visionText)
                    Log.d("Shakil", "processCapturedImage: " + formatNidData(visionText))
                }
                .addOnFailureListener {
                    tvResults.text = "Error reading text."
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        }
    }

    private fun formatNidData(visionText: Text): String {
//        val data = mutableMapOf<String, String>()
//        val lines = visionText.textBlocks.flatMap { it.lines }
//
//        for (i in lines.indices) {
//            val text = lines[i].text.trim()
//
//            // Following the layout seen in WhatsApp Image 2026-03-10 at 14.08.05.jpg
//            when {
//                text.contains("নাম", true) && i + 1 < lines.size -> data["নাম"] = lines[i+1].text
//                text.contains("Name", true) && i + 1 < lines.size -> data["Name"] = lines[i+1].text
//                text.contains("Date of Birth", true) -> data["DOB"] = text.replace("Date of Birth", "").trim()
//                text.contains("NID No", true) -> data["NID"] = text.replace("NID No.", "").trim()
//                text.contains("পিতা", true) && i + 1 < lines.size -> data["Father"] = lines[i+1].text
//                text.contains("মাতা", true) && i + 1 < lines.size -> data["Mother"] = lines[i+1].text
//            }
//        }
//
//        return if (data.isEmpty()) "No NID data found. Try again."
//        else data.entries.joinToString("\n") { "${it.key}: ${it.value}" }

        /** ========= 2nd logic=============*/
//        val results = mutableMapOf<String, String>()
//        val blocks = visionText.textBlocks
//        val allLines = blocks.flatMap { it.lines }
//
//        for (i in allLines.indices) {
//            val text = allLines[i].text.trim()
//
//            // Logic based on the layout of "WhatsApp Image 2026-03-10 at 14.08.05.jpg"
//            when {
//                text.contains("নাম", true) && i + 1 < allLines.size -> results["নাম"] = allLines[i+1].text
//                text.contains("Name", true) && i + 1 < allLines.size -> results["Name"] = allLines[i+1].text
//                text.contains("পিতা", true) && i + 1 < allLines.size -> results["Father"] = allLines[i+1].text
//                text.contains("মাতা", true) && i + 1 < allLines.size -> results["Mother"] = allLines[i+1].text
//                text.contains("Date of Birth", true) -> results["DOB"] = text.replace("Date of Birth", "").trim()
//                text.contains("NID No", true) -> results["NID"] = text.replace("NID No.", "").trim()
//            }
//        }
//        return if (results.isEmpty()) "No NID data found. Try again."
//        else results.entries.joinToString("\n") { "${it.key}: ${it.value}" }

        /** ========= 3rd logic=============*/
        val results = mutableMapOf<String, String>()
        val blocks = visionText.textBlocks
        val allLines = blocks.flatMap { it.lines }

        for (i in allLines.indices) {
            val lineText = allLines[i].text.trim()

            // 1. Handle In-line Layout (using ":" as a separator for Temporary NIDs)
            if (lineText.contains(":")) {
                val parts = lineText.split(":", limit = 2)
                val key = parts[0].trim()
                val value = parts[1].trim()

                // Only assign if the value part isn't empty
                if (value.isNotEmpty()) {
                    when {
                        key.contains("নাম", true) -> results["নাম"] = value
                        key.contains("Name", true) -> results["Name"] = value
                        key.contains("পিতা", true) -> results["Father"] = value
                        key.contains("মাতা", true) -> results["Mother"] = value
                        key.contains("Date of Birth", true) -> results["DOB"] = value
                        key.contains("ID NO", true) || key.contains("NID No", true) ->
                            results["NID"] = value.replace(" ", "") // Clean spaces
                    }
                    continue // Move to next line if we found an in-line match
                }
            }

            // 2. Handle Stacked Layout (Label above Value for Smart Cards)
            // Only fills the field if it wasn't already filled by the in-line logic
            when {
                lineText.contains("নাম", true) && i + 1 < allLines.size && !results.containsKey("নাম") ->
                    results["নাম"] = allLines[i + 1].text.trim()

                lineText.equals("Name", true) && i + 1 < allLines.size && !results.containsKey("Name") ->
                    results["Name"] = allLines[i + 1].text.trim()

                lineText.contains("পিতা", true) && i + 1 < allLines.size && !results.containsKey("Father") ->
                    results["Father"] = allLines[i + 1].text.trim()

                lineText.contains("মাতা", true) && i + 1 < allLines.size && !results.containsKey("Mother") ->
                    results["Mother"] = allLines[i + 1].text.trim()

                // Special cases for fields that often keep everything on one line without a colon
                lineText.contains("Date of Birth", true) && !results.containsKey("DOB") ->
                    results["DOB"] = lineText.replace("Date of Birth", "", true).trim()

                lineText.contains("NID No.", true) && !results.containsKey("NID") ->
                    results["NID"] = lineText.replace("NID No.", "", true).trim().replace(" ", "")
            }
        }

        return if (results.isEmpty()) "No NID data found. Try again."
        else results.entries.joinToString("\n") { "${it.key}: ${it.value}" }
    }

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        baseContext, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }

//    private fun startCamera() {
//        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
//
//        cameraProviderFuture.addListener({
//            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
//
//            val preview = Preview.Builder().build().also {
//                it.setSurfaceProvider(viewFinder.surfaceProvider)
//            }
//
//            val imageAnalyzer = ImageAnalysis.Builder()
//                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
//                .build()
//                .also {
//                    it.setAnalyzer(cameraExecutor) { imageProxy ->
//                        processImageProxy(imageProxy)
//                    }
//                }
//
//            try {
//                cameraProvider.unbindAll()
//                cameraProvider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalyzer)
//            } catch (exc: Exception) {
//                Log.e("NID_SCAN", "Use case binding failed", exc)
//            }
//
//        }, ContextCompat.getMainExecutor(this))
//    }
//
//    @OptIn(ExperimentalGetImage::class)
//    private fun processImageProxy(imageProxy: ImageProxy) {
//        val mediaImage = imageProxy.image
//        if (mediaImage != null) {
//            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
//
//            recognizer.process(image)
//                .addOnSuccessListener { visionText ->
//                    val extractedData = parseNid(visionText)
//                    if (extractedData.isNotEmpty()) {
//                        updateUI(extractedData)
//                    }
//                }
//                .addOnCompleteListener {
//                    imageProxy.close()
//                }
//        }
//    }
//
//    private fun parseNid(visionText: Text): Map<String, String> {
//        val results = mutableMapOf<String, String>()
//        val blocks = visionText.textBlocks
//        val allLines = blocks.flatMap { it.lines }
//
//        for (i in allLines.indices) {
//            val text = allLines[i].text.trim()
//
//            // Logic based on the layout of "WhatsApp Image 2026-03-10 at 14.08.05.jpg"
//            when {
//                text.contains("নাম", true) && i + 1 < allLines.size -> results["নাম"] = allLines[i+1].text
//                text.contains("Name", true) && i + 1 < allLines.size -> results["Name"] = allLines[i+1].text
//                text.contains("পিতা", true) && i + 1 < allLines.size -> results["Father"] = allLines[i+1].text
//                text.contains("মাতা", true) && i + 1 < allLines.size -> results["Mother"] = allLines[i+1].text
//                text.contains("Date of Birth", true) -> results["DOB"] = text.replace("Date of Birth", "").trim()
//                text.contains("NID No", true) -> results["NID"] = text.replace("NID No.", "").trim()
//            }
//        }
//        return results
//    }
//
//    private fun updateUI(data: Map<String, String>) {
//        runOnUiThread {
//            val sb = StringBuilder()
//            data.forEach { (key, value) -> sb.append("**$key**: $value\n") }
//            tvResults.text = sb.toString()
//        }
//    }
//
//    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
//        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
//    }
//
//    companion object {
//        private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
//    }
}