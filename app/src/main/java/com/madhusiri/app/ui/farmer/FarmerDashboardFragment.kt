package com.madhusiri.app.ui.farmer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.madhusiri.app.R
import com.madhusiri.app.databinding.FragmentFarmerDashboardBinding
import com.madhusiri.app.services.AlertService
import com.madhusiri.app.ui.DashboardViewModel
import com.madhusiri.app.ui.OnboardingActivity
import com.madhusiri.app.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FarmerDashboardFragment : BaseFragment<FragmentFarmerDashboardBinding>(
    FragmentFarmerDashboardBinding::inflate
) {

    private val viewModel: DashboardViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val sharedPrefs = requireContext().getSharedPreferences("MadhuSiriPrefs", Context.MODE_PRIVATE)

        binding.btnSwitchRole.setOnClickListener {
            with(sharedPrefs.edit()) {
                remove("USER_ROLE")
                apply()
            }
            startActivity(Intent(requireContext(), OnboardingActivity::class.java))
            requireActivity().finish()
        }

        binding.switchBroadcastAlert.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                triggerSprayingAlert()
                Toast.makeText(context, getString(R.string.dashboard_alert_broadcasted), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, getString(R.string.dashboard_alert_deactivated), Toast.LENGTH_SHORT).show()
            }
        }

        observeWeather()
    }

    private fun observeWeather() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.weatherState.collect { weather ->
                    if (weather != null && weather.isHighWindRisk) {
                        binding.cardWeatherWarning.visibility = View.VISIBLE
                        binding.tvWeatherDesc.text = "Wind speed is above 15km/h (${weather.windSpeedKmh}km/h). Spray drift risk is high."
                    } else {
                        binding.cardWeatherWarning.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun triggerSprayingAlert() {
        val intent = Intent(requireContext(), AlertService::class.java)
        requireContext().startService(intent)
    }
}
