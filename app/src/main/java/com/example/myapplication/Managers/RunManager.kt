package com.example.myapplication.Managers

import android.content.Context
import com.example.myapplication.DataBase.DatabaseHelper
import com.example.myapplication.Models.Run

class RunManager(private val context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun addRun(
        title: String,
        distance: Double,
        duration: Int,
        pace: Double,
        calories: Double,
        routeData: String? = null,
        notes: String? = null
    ): Boolean {
        val authManager = AuthManager(context)
        val userId = authManager.getCurrentUserId()

        if (userId == -1) return false

        val run = Run(
            userId = userId,
            title = title,
            distance = distance,
            duration = duration,
            pace = pace,
            calories = calories,
            date = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()),
            routeData = routeData,
            notes = notes
        )

        return dbHelper.addRun(run) != -1L
    }

    fun getUserRuns(): List<Run> {
        val authManager = AuthManager(context)
        val userId = authManager.getCurrentUserId()

        if (userId == -1) return emptyList()

        return dbHelper.getRunsByUser(userId)
    }

    fun getRunById(runId: Int): Run? {
        return dbHelper.getRunById(runId)
    }

    fun deleteRun(runId: Int): Boolean {
        return dbHelper.deleteRun(runId) > 0
    }

    fun updateRun(runId: Int, title: String, notes: String?): Boolean {
        val run = dbHelper.getRunById(runId)
        if (run != null) {
            val updatedRun = run.copy(title = title, notes = notes)
            return dbHelper.updateRun(updatedRun) > 0
        }
        return false
    }
}