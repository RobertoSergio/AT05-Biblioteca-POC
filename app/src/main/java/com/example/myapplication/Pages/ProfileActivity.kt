package com.example.myapplication.Pages

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.Adapters.RunAdapter
import com.example.myapplication.Managers.AuthManager
import com.example.myapplication.Managers.RunManager
import java.text.SimpleDateFormat
import java.util.Locale

class ProfileActivity : AppCompatActivity(), RunAdapter.OnRunClickListener {

    private lateinit var txtUserName: TextView
    private lateinit var txtUserEmail: TextView
    private lateinit var txtTotalRuns: TextView
    private lateinit var txtTotalDistance: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnLogout: Button

    private lateinit var authManager: AuthManager
    private lateinit var runManager: RunManager
    private lateinit var runAdapter: RunAdapter
    private var runs = mutableListOf<com.example.myapplication.Models.Run>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layoutId = resources.getIdentifier("activity_profile", "layout", packageName)
        setContentView(layoutId)

        authManager = AuthManager(this)
        runManager = RunManager(this)

        initViews()
        loadUserData()
        setupRecyclerView()
        loadRuns()
    }

    private fun initViews() {
        txtUserName = findViewById(resources.getIdentifier("txtUserName", "id", packageName))
        txtUserEmail = findViewById(resources.getIdentifier("txtUserEmail", "id", packageName))
        txtTotalRuns = findViewById(resources.getIdentifier("txtTotalRuns", "id", packageName))
        txtTotalDistance = findViewById(resources.getIdentifier("txtTotalDistance", "id", packageName))
        recyclerView = findViewById(resources.getIdentifier("recyclerViewProfileRuns", "id", packageName))
        btnLogout = findViewById(resources.getIdentifier("btnLogout", "id", packageName))

        btnLogout.setOnClickListener {
            authManager.logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun loadUserData() {
        val user = authManager.getCurrentUser()
        user?.let {
            txtUserName.text = it.name
            txtUserEmail.text = it.email
        }
    }

    private fun setupRecyclerView() {
        runAdapter = RunAdapter(runs, this)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = runAdapter
    }

    private fun loadRuns() {
        runs.clear()
        runs.addAll(runManager.getUserRuns())

        val totalRuns = runs.size
        val totalDistance = runs.sumOf { it.distance }

        txtTotalRuns.text = "$totalRuns corridas"
        txtTotalDistance.text = String.format(Locale.getDefault(), "%.2f km", totalDistance)

        runAdapter.notifyDataSetChanged()
    }

    override fun onRunClick(run: com.example.myapplication.Models.Run) {
        val intent = Intent(this, RunDetailActivity::class.java)
        intent.putExtra("RUN_ID", run.id)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        loadRuns()
    }
}