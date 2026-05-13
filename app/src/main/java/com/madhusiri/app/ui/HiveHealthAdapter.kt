package com.madhusiri.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.madhusiri.app.R
import com.madhusiri.app.data.local.entity.HiveEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HiveHealthAdapter : RecyclerView.Adapter<HiveHealthAdapter.LogViewHolder>() {

    private var logs: List<HiveEntity> = emptyList()

    fun submitList(newLogs: List<HiveEntity>) {
        logs = newLogs
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hive_health_log, parent, false)
        return LogViewHolder(view)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        val log = logs[position]
        holder.bind(log)
    }

    override fun getItemCount() = logs.size

    class LogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val progressScore: ProgressBar = itemView.findViewById(R.id.progress_health_score)
        private val textScoreNum: TextView = itemView.findViewById(R.id.text_health_score_number)
        private val textDate: TextView = itemView.findViewById(R.id.text_date)
        private val textHoney: TextView = itemView.findViewById(R.id.text_honey_production)
        private val textNotes: TextView = itemView.findViewById(R.id.text_notes)

        fun bind(log: HiveEntity) {
            progressScore.progress = log.healthScore.toInt()
            textScoreNum.text = "${log.healthScore.toInt()}/10"
            
            val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
            textDate.text = dateFormat.format(Date(log.lastInspectionDate))
            
            textHoney.text = "Honey: ${log.honeyProductionKg} kg"
            textNotes.text = log.notes ?: "No notes"
        }
    }
}
