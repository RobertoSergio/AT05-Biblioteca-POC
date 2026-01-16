package com.example.myapplication.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.Models.Run
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RunAdapter(
    private var runs: List<Run>,
    private val listener: OnRunClickListener
) : RecyclerView.Adapter<RunAdapter.RunViewHolder>() {

    interface OnRunClickListener {
        fun onRunClick(run: Run)
    }

    class RunViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtTitle: TextView = itemView.findViewById(itemView.resources.getIdentifier("txtRunTitle", "id", itemView.context.packageName))
        val txtDate: TextView = itemView.findViewById(itemView.resources.getIdentifier("txtRunDate", "id", itemView.context.packageName))
        val txtDistance: TextView = itemView.findViewById(itemView.resources.getIdentifier("txtRunDistance", "id", itemView.context.packageName))
        val txtDuration: TextView = itemView.findViewById(itemView.resources.getIdentifier("txtRunDuration", "id", itemView.context.packageName))
        val txtPace: TextView = itemView.findViewById(itemView.resources.getIdentifier("txtRunPace", "id", itemView.context.packageName))
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RunViewHolder {
        val layoutId = parent.context.resources.getIdentifier("item_run", "layout", parent.context.packageName)
        val view = LayoutInflater.from(parent.context)
            .inflate(layoutId, parent, false)
        return RunViewHolder(view)
    }

    override fun onBindViewHolder(holder: RunViewHolder, position: Int) {
        val run = runs[position]

        holder.txtTitle.text = run.title
        holder.txtDate.text = formatDate(run.date)

        holder.txtDistance.text = "${String.format("%.2f", run.distance)} km"

        // CORREÇÃO: Converter milissegundos para segundos primeiro
        val totalSeconds = run.duration / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        holder.txtDuration.text = String.format("%02d:%02d", minutes, seconds)

        holder.txtPace.text = formatPace(run.pace)

        holder.itemView.setOnClickListener {
            listener.onRunClick(run)
        }
    }

    override fun getItemCount() = runs.size

    fun updateData(newRuns: List<Run>) {
        runs = newRuns
        notifyDataSetChanged()
    }

    private fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateString
        }
    }

    private fun formatPace(pace: Double): String {
        val totalSeconds = pace.toInt()
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%d'%02d\" /km", minutes, seconds)
    }
}