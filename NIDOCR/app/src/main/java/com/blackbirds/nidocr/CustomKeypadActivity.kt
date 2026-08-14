package com.blackbirds.nidocr

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CustomKeypadActivity : AppCompatActivity() {

    private var inputPin = ""
    private val maxPinLength = 4
    private lateinit var indicatorContainer: LinearLayout
    private lateinit var keypadGrid: GridLayout
    private lateinit var edtPin: AppCompatEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_custom_keypad)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        indicatorContainer = findViewById(R.id.indicatorContainer)
        keypadGrid = findViewById(R.id.keypadGrid)
        edtPin = findViewById(R.id.edtPin)

        // 1. IMPORTANT: Prevent system keyboard from appearing
        edtPin.showSoftInputOnFocus = false

        // 2. Show custom keypad when EditText is clicked
        edtPin.setOnClickListener {
            keypadGrid.visibility = View.VISIBLE
        }

// Optional: Also show when it gains focus via tab/navigation
        edtPin.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) keypadGrid.visibility = View.VISIBLE
        }

        setupIndicators()
        renderDynamicKeypad()
    }

    private fun setupIndicators() {
//        for (i in 0 until maxPinLength) {
//            val dot = View(this).apply {
//                layoutParams = LinearLayout.LayoutParams(40, 40).apply { setMargins(15, 0, 15, 0) }
//                setBackgroundResource(android.R.drawable.presence_invisible) // Placeholder
//                background.setTint(Color.LTGRAY)
//            }
//            indicatorContainer.addView(dot)
//        }

        indicatorContainer.removeAllViews() // Clear any existing ones
        for (i in 0 until maxPinLength) {
            val dot = View(this).apply {
                // Ensure width and height are set in pixels (e.g., 40px)
                val params = LinearLayout.LayoutParams(40, 40)
                params.setMargins(15, 0, 15, 0)
                layoutParams = params

                setBackgroundColor(Color.LTGRAY) // Initial state
            }
            indicatorContainer.addView(dot)
        }
    }

    private fun renderDynamicKeypad() {
        keypadGrid.removeAllViews()

        // Create a shuffled list of numbers 0-9
        val numbers = (0..9).shuffled().toMutableList()

        // Prepare list of keys: Shuffled numbers + "Clear" and "Delete"
        val keys = mutableListOf<String>()
        for (i in 0..8) keys.add(numbers[i].toString())
        keys.add("C") // Clear
        keys.add(numbers[9].toString())
        keys.add("⌫") // Backspace

        for (key in keys) {
            val button = Button(this).apply {
                text = key
                textSize = 22f
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 200
                    height = 200
                    setMargins(10, 10, 10, 10)
                }
                setBackgroundColor(Color.WHITE)
                setTextColor(Color.BLACK)
                setOnClickListener { onKeyClicked(key) }
            }
            keypadGrid.addView(button)
        }
    }

    private fun onKeyClicked(key: String) {
//        when (key) {
//            "⌫" -> if (inputPin.isNotEmpty()) inputPin = inputPin.dropLast(1)
//            "C" -> inputPin = ""
//            else -> if (inputPin.length < maxPinLength) inputPin += key
//        }
//
//        updateUI()
//
//        if (inputPin.length == maxPinLength) {
//            validatePin()
//        }

        when (key) {
            "⌫" -> {
                if (inputPin.isNotEmpty()) {
                    inputPin = inputPin.dropLast(1)
                }
            }
            "C" -> {
                inputPin = ""
            }
            else -> {
                if (inputPin.length < maxPinLength) {
                    inputPin += key
                }
            }
        }

        // Update the EditText text
        edtPin.setText(inputPin)

        // Move cursor to the end so it looks natural
        edtPin.setSelection(inputPin.length)

        // Check if PIN is complete
        if (inputPin.length == maxPinLength) {
            validatePin()
        }
    }

    private fun updateUI() {
//        for (i in 0 until indicatorContainer.childCount) {
//            val dot = indicatorContainer.getChildAt(i)
//            if (i < inputPin.length) {
//                dot.background.setTint(Color.BLUE) // Filled
//            } else {
//                dot.background.setTint(Color.LTGRAY) // Empty
//            }
//        }

        for (i in 0 until indicatorContainer.childCount) {
            val dot = indicatorContainer.getChildAt(i)

            if (i < inputPin.length) {
                // Filled state: Active Blue
                dot.setBackgroundColor(Color.BLUE)
            } else {
                // Empty state: Light Gray
                dot.setBackgroundColor(Color.LTGRAY)
            }

            // Force the dot to redraw itself
            dot.invalidate()
        }
    }

    private fun validatePin() {
//        if (inputPin == "1234") {
//            Toast.makeText(this, "Success!", Toast.LENGTH_SHORT).show()
//        } else {
//            Toast.makeText(this, "Wrong PIN!", Toast.LENGTH_SHORT).show()
//            inputPin = ""
//            updateUI()
//            renderDynamicKeypad() // Reshuffle on failure for extra security
//        }

        if (inputPin == "1234") {
            Toast.makeText(this, "Access Granted", Toast.LENGTH_SHORT).show()
            findViewById<GridLayout>(R.id.keypadGrid).visibility = View.GONE
        } else {
            Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show()
            inputPin = ""
            findViewById<AppCompatEditText>(R.id.edtPin).setText("")
            // Optional: Reshuffle the keypad for security
            renderDynamicKeypad()
        }
    }
}