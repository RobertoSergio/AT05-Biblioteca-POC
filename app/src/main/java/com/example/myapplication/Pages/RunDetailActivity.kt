package com.example.myapplication.Pages

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.myapplication.Managers.RunManager
import java.text.SimpleDateFormat
import java.util.Locale

class RunDetailActivity : AppCompatActivity() {

    private lateinit var txtTitle: TextView
    private lateinit var txtDate: TextView
    private lateinit var txtDistance: TextView
    private lateinit var txtDuration: TextView
    private lateinit var txtPace: TextView
    private lateinit var txtCalories: TextView
    private lateinit var txtNotes: TextView
    private lateinit var btnDelete: Button
    private lateinit var btnBack: Button

    private lateinit var runManager: RunManager
    private var runId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layoutId = resources.getIdentifier("activity_run_detail", "layout", packageName)
        setContentView(layoutId)

        runId = intent.getIntExtra("RUN_ID", -1)
        runManager = RunManager(this)

        initViews()
        loadRunDetails()
    }

    private fun initViews() {
        txtTitle = findViewById(resources.getIdentifier("txtTitle", "id", packageName))
        txtDate = findViewById(resources.getIdentifier("txtDate", "id", packageName))
        txtDistance = findViewById(resources.getIdentifier("txtDistance", "id", packageName))
        txtDuration = findViewById(resources.getIdentifier("txtDuration", "id", packageName))
        txtPace = findViewById(resources.getIdentifier("txtPace", "id", packageName))
        txtCalories = findViewById(resources.getIdentifier("txtCalories", "id", packageName))
        txtNotes = findViewById(resources.getIdentifier("txtNotes", "id", packageName))
        btnDelete = findViewById(resources.getIdentifier("btnDelete", "id", packageName))
        btnBack = findViewById(resources.getIdentifier("btnBack", "id", packageName))

        btnBack.setOnClickListener { finish() }
        btnDelete.setOnClickListener { showDeleteConfirmation() }
    }

    private fun loadRunDetails() {
        if (runId == -1) {
            Toast.makeText(this, "Corrida não encontrada", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val run = runManager.getRunById(runId)
        if (run != null) {
            txtTitle.text = run.title

            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            try {
                val date = inputFormat.parse(run.date)
                txtDate.text = outputFormat.format(date)
            } catch (e: Exception) {
                txtDate.text = run.date
            }

            txtDistance.text = "${String.format("%.2f", run.distance)} km"

            val totalSeconds = run.duration / 1000
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            txtDuration.text = String.format("%02d:%02d:%02d", hours, minutes, seconds)

            txtPace.text = formatPace(run.pace)
            txtCalories.text = "${(run.calories ?: 0.0).toInt()} kcal"
            txtNotes.text = run.notes ?: "Sem anotações"
        } else {
            Toast.makeText(this, "Corrida não encontrada", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun formatPace(pace: Double): String {
        val totalSeconds = pace.toInt()
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%d'%02d\" /km", minutes, seconds)
    }

    private fun showDeleteConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Excluir Corrida")
            .setMessage("Tem certeza que deseja excluir esta corrida?")
            .setPositiveButton("Excluir") { _, _ ->
                if (runManager.deleteRun(runId)) {
                    Toast.makeText(this, "Corrida excluída", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Erro ao excluir corrida", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}