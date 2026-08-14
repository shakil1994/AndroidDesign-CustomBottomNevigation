package com.blackbirds.nidocr

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.blackbirds.nidocr.databinding.ActivityNotificationBinding
import com.blackbirds.nidocr.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
        setupWindowInsets()
        setupBottomNavigation()

    }

    private fun setupWindowInsets() {

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->

            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)

            insets
        }
    }

    private fun setupBottomNavigation() {

        // Home is selected
        selectNavigation(binding.ivProfile)

        // Home
        binding.ivHome.setOnClickListener {
            startActivity(Intent(this, CustomBottomActivity::class.java))

            overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )

            // Already on Home
        }

        // Notification
        binding.ivNotification.setOnClickListener {


            startActivity(Intent(this, NotificationActivity::class.java))

            overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
        }

        // Profile
        binding.ivProfile.setOnClickListener {

            selectNavigation(binding.ivProfile)
        }
    }

    private fun selectNavigation(selectedView: ImageView) {

        val selectedColor = ContextCompat.getColor(
            this,
            R.color.navigation_selected
        )

        val grayColor = ContextCompat.getColor(
            this,
            R.color.navigation_unselected
        )

        val blackColor = ContextCompat.getColor(
            this,
            R.color.navigation_unselected
        )

        binding.ivHome.setColorFilter(grayColor)
        binding.ivNotification.setColorFilter(blackColor)
        binding.ivProfile.setColorFilter(grayColor)

        selectedView.setColorFilter(selectedColor)
    }
}