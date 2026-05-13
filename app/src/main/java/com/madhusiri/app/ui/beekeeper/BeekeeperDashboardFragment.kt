package com.madhusiri.app.ui.beekeeper

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.madhusiri.app.R
import com.madhusiri.app.databinding.FragmentBeekeeperDashboardBinding
import com.madhusiri.app.ui.DashboardViewModel
import com.madhusiri.app.ui.OnboardingActivity
import com.madhusiri.app.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class BeekeeperDashboardFragment : BaseFragment<FragmentBeekeeperDashboardBinding>(
    FragmentBeekeeperDashboardBinding::inflate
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

        observeViewModel()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.averageHealthScore.collect { score ->
                    binding.textDashboard.text = String.format("%.1f", score)
                }
            }
        }
    }
}
