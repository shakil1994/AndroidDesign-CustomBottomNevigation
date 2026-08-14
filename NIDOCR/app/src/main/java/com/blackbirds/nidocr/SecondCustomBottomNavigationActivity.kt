package com.blackbirds.nidocr

import android.os.Bundle
import android.widget.ImageView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.blackbirds.nidocr.databinding.ActivityCustomBottomBinding
import com.blackbirds.nidocr.databinding.ActivitySecondCustomBottomNavigationBinding
import com.blackbirds.nidocr.fragments.Home.HomeFragment
import com.blackbirds.nidocr.fragments.Notification.NotificationFragment
import com.blackbirds.nidocr.fragments.Profile.ProfileFragment

class SecondCustomBottomNavigationActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySecondCustomBottomNavigationBinding

    private val homeFragment = HomeFragment()
    private val notificationFragment = NotificationFragment()
    private val profileFragment = ProfileFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecondCustomBottomNavigationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupBottomNavigation()

        setupBackButton()

        // Show Home by default
        if (savedInstanceState == null) {
            selectNavigation(binding.ivHome)
            openFragment(homeFragment)
        }
    }

    // =========================================================
    // WINDOW INSETS
    // =========================================================
    private fun setupWindowInsets() {

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // =========================================================
    // BOTTOM NAVIGATION
    // =========================================================
    private fun setupBottomNavigation() {

        // Home
        binding.ivHome.setOnClickListener {

            selectNavigation(binding.ivHome)

            openFragment(homeFragment)
        }


        // Notification
        binding.ivNotification.setOnClickListener {

            selectNavigation(binding.ivNotification)

            openFragment(notificationFragment)
        }


        // Profile
        binding.ivProfile.setOnClickListener {

            selectNavigation(binding.ivProfile)

            openFragment(profileFragment)
        }
    }

    // =========================================================
    // OPEN FRAGMENT
    // =========================================================
    private fun openFragment(fragment: Fragment) {

        supportFragmentManager
            .beginTransaction()
            .replace(
                R.id.fragmentContainer,
                fragment
            )
            .commit()
    }

    // =========================================================
    // SELECT NAVIGATION ITEM
    // =========================================================
    private fun selectNavigation(selectedView: ImageView) {

        val selectedColor = ContextCompat.getColor(
            this,
            R.color.navigation_selected
        )

        val grayColor = ContextCompat.getColor(
            this,
            R.color.navigation_unselected
        )

        // Default colors
        binding.ivHome.setColorFilter(grayColor)

        binding.ivNotification.setColorFilter(grayColor)

        binding.ivProfile.setColorFilter(grayColor)

        // Selected icon
        selectedView.setColorFilter(selectedColor)
    }


    // =========================================================
    // BACK BUTTON
    // =========================================================
    private fun setupBackButton() {

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    val currentFragment =
                        supportFragmentManager.findFragmentById(
                            R.id.fragmentContainer
                        )


                    if (currentFragment !is HomeFragment) {

                        // -------------------------------------
                        // Currently Notification/Profile
                        // Go to Home
                        // -------------------------------------

                        selectNavigation(
                            binding.ivHome
                        )

                        openFragment(
                            homeFragment
                        )

                    } else {

                        // -------------------------------------
                        // Already on Home
                        // Exit application
                        // -------------------------------------

                        isEnabled = false

                        onBackPressedDispatcher
                            .onBackPressed()
                    }
                }
            }
        )
    }
}