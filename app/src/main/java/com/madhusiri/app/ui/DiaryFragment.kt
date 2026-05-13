package com.madhusiri.app.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.madhusiri.app.R
import com.madhusiri.app.data.local.entity.HiveEntity
import com.madhusiri.app.databinding.DialogAddLogBinding
import com.madhusiri.app.databinding.FragmentDiaryBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DiaryFragment : Fragment() {

    private var _binding: FragmentDiaryBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: DiaryViewModel by viewModels()
    private lateinit var adapter: HiveHealthAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        observeViewModel()
        
        binding.fabAddLog.setOnClickListener {
            showAddLogDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = HiveHealthAdapter()
        binding.recyclerDiary.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@DiaryFragment.adapter
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allLogs.collect { logs ->
                    adapter.submitList(logs)
                }
            }
        }
    }

    private fun showAddLogDialog() {
        val dialogBinding = DialogAddLogBinding.inflate(LayoutInflater.from(context))

        AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val honeyStr = dialogBinding.inputHoney.text.toString()
                val honey = honeyStr.toDoubleOrNull() ?: 0.0
                val score = dialogBinding.seekbarHealth.progress
                val notes = dialogBinding.inputNotes.text.toString()

                val newLog = HiveEntity(
                    name = "My Hive", // Default name
                    latitude = 0.0,
                    longitude = 0.0,
                    lastInspectionDate = System.currentTimeMillis(),
                    honeyProductionKg = honey,
                    healthScore = score.toFloat(),
                    notes = notes
                )

                viewModel.insertLog(newLog)
                Toast.makeText(context, getString(R.string.log_saved_offline), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
