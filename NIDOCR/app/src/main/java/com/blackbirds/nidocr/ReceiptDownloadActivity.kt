package com.blackbirds.nidocr

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.blackbirds.nidocr.Model.Receipt
import com.blackbirds.nidocr.databinding.ActivityImageUploadBinding
import com.blackbirds.nidocr.databinding.ActivityReceiptDownloadBinding

class ReceiptDownloadActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReceiptDownloadBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityReceiptDownloadBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupReceipt()

        setupClickListeners()

    }

    private fun setupReceipt() {

        val receipt = Receipt(

            walletNumber = "01313799237",

            emsId = "202090",

            studentName = "MD. SHAKHAWAT HOSSEN",

            transactionId = "722465234653276",

            dateTime = "04-08-2026 10:51 AM",

            amount = "1000 TK"
        )

        binding.tvWallet.text =
            receipt.walletNumber

        binding.tvEms.text =
            receipt.emsId

        binding.tvStudent.text =
            receipt.studentName

        binding.tvTransaction.text =
            receipt.transactionId

        binding.tvDate.text =
            receipt.dateTime

        binding.tvAmount.text =
            receipt.amount
    }


    private fun setupClickListeners() {

        binding.ivClose.setOnClickListener {

            finish()
        }


        binding.ivDownload.setOnClickListener {

            showDownloadOptions()
        }
    }


    private fun showDownloadOptions() {

        val options = arrayOf(
            "Save as PNG",
            "Save as PDF",
            "Share Receipt"
        )

        androidx.appcompat.app.AlertDialog.Builder(this)

            .setTitle("Download Receipt")

            .setItems(options) { _, which ->

                when (which) {

                    0 -> saveReceiptAsPng()

                    1 -> saveReceiptAsPdf()

                    2 -> shareReceipt()
                }
            }

            .show()
    }


    // =========================================================
    // PNG
    // =========================================================

    private fun createReceiptBitmap(): Bitmap {

//        val view = binding.main
//
//        val width = view.width
//
//        val height = view.height
//
//        val bitmap = Bitmap.createBitmap(
//            width,
//            height,
//            Bitmap.Config.ARGB_8888
//        )
//
//        val canvas = Canvas(bitmap)
//
//        view.draw(canvas)
//
//        return bitmap

        val view = binding.main

        val bitmap = Bitmap.createBitmap(
            view.width,
            view.height,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)

        view.draw(canvas)

        return bitmap
    }


    private fun saveReceiptAsPng() {

        hideReceiptButtons()

        // Make sure layout is updated before capturing
        binding.main.post {

            val bitmap = createReceiptBitmap()

            val fileName =
                "EDU_ONE_RECEIPT_${System.currentTimeMillis()}.png"

            val contentValues = ContentValues().apply {

                put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    fileName
                )

                put(
                    MediaStore.Images.Media.MIME_TYPE,
                    "image/png"
                )

                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/EDU ONE"
                )
            }

            val resolver = contentResolver

            val uri = resolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )

            try {

                uri?.let {

                    resolver.openOutputStream(it)?.use { output ->

                        bitmap.compress(
                            Bitmap.CompressFormat.PNG,
                            100,
                            output
                        )
                    }

                    Toast.makeText(
                        this,
                        "Receipt saved successfully",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                uri?.let {
                    resolver.delete(
                        it,
                        null,
                        null
                    )
                }

                Toast.makeText(
                    this,
                    "Failed to save receipt",
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                // Show buttons again
                showReceiptButtons()
            }
        }
    }


    // =========================================================
    // PDF
    // =========================================================

    private fun saveReceiptAsPdf() {

        hideReceiptButtons()

        binding.main.post {

            val bitmap = createReceiptBitmap()

            val pdfDocument = PdfDocument()

            val pageInfo =
                PdfDocument.PageInfo.Builder(
                    bitmap.width,
                    bitmap.height,
                    1
                ).create()

            val page =
                pdfDocument.startPage(pageInfo)

            page.canvas.drawBitmap(
                bitmap,
                0f,
                0f,
                null
            )

            pdfDocument.finishPage(page)

            val fileName =
                "EDU_ONE_RECEIPT_${System.currentTimeMillis()}.pdf"

            val contentValues = ContentValues().apply {

                put(
                    MediaStore.Downloads.DISPLAY_NAME,
                    fileName
                )

                put(
                    MediaStore.Downloads.MIME_TYPE,
                    "application/pdf"
                )

                put(
                    MediaStore.Downloads.RELATIVE_PATH,
                    "Download/EDU ONE"
                )
            }

            val resolver = contentResolver

            val uri =
                resolver.insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    contentValues
                )

            try {

                uri?.let {

                    resolver.openOutputStream(it)?.use { output ->

                        pdfDocument.writeTo(output)
                    }

                    Toast.makeText(
                        this,
                        "PDF saved successfully",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                uri?.let {
                    resolver.delete(
                        it,
                        null,
                        null
                    )
                }

                Toast.makeText(
                    this,
                    "Failed to save PDF",
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                pdfDocument.close()

                // Show buttons again
                showReceiptButtons()
            }
        }
    }


    private fun shareReceipt() {
        hideReceiptButtons()

        val bitmap = createReceiptBitmap()

        val fileName = "EDU_ONE_RECEIPT.png"

        val file = java.io.File(
            cacheDir,
            fileName
        )

        try {

            val outputStream =
                java.io.FileOutputStream(file)

            bitmap.compress(
                Bitmap.CompressFormat.PNG,
                100,
                outputStream
            )

            outputStream.flush()
            outputStream.close()

            val uri = androidx.core.content.FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                file
            )

            val shareIntent = android.content.Intent(
                android.content.Intent.ACTION_SEND
            ).apply {

                type = "image/png"

                putExtra(
                    android.content.Intent.EXTRA_STREAM,
                    uri
                )

                putExtra(
                    android.content.Intent.EXTRA_TEXT,
                    "EDU ONE Digital Receipt"
                )

                addFlags(
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            startActivity(
                android.content.Intent.createChooser(
                    shareIntent,
                    "Share Receipt"
                )
            )

        } catch (e: Exception) {

            e.printStackTrace()

            Toast.makeText(
                this,
                "Unable to share receipt",
                Toast.LENGTH_SHORT
            ).show()
        }
        finally {
            showReceiptButtons()
        }
    }

    private fun hideReceiptButtons() {
        binding.ivClose.visibility = View.GONE
        binding.ivDownload.visibility = View.GONE
    }

    private fun showReceiptButtons() {
        binding.ivClose.visibility = View.VISIBLE
        binding.ivDownload.visibility = View.VISIBLE
    }
}