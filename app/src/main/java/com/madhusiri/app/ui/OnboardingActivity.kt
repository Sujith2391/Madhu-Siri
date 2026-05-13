package com.madhusiri.app.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.madhusiri.app.MainActivity
import com.madhusiri.app.databinding.ActivityOnboardingBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        if (locationGranted) {
            proceedToMain()
        } else {
            Toast.makeText(this, "Location permission is required", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPrefs = getSharedPreferences("MadhuSiriPrefs", Context.MODE_PRIVATE)
        if (sharedPrefs.contains("USER_ROLE")) {
            proceedToMain()
            return
        }

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.cardFarmer.setOnClickListener {
            saveRole("FARMER")
            checkPermissionsAndProceed()
        }

        binding.cardBeekeeper.setOnClickListener {
            saveRole("BEEKEEPER")
            checkPermissionsAndProceed()
        }
    }

    private fun saveRole(role: String) {
        val sharedPrefs = getSharedPreferences("MadhuSiriPrefs", Context.MODE_PRIVATE)
        sharedPrefs.edit().putString("USER_ROLE", role).apply()
    }

    private fun checkPermissionsAndProceed() {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val allGranted = permissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) {
            proceedToMain()
        } else {
            requestPermissionLauncher.launch(permissions.toTypedArray())
        }
    }

    private fun proceedToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
