package com.example.myapplication.Pages

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.Managers.AuthManager
import com.example.myapplication.Managers.RunManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var magnetometer: Sensor? = null

    private lateinit var compassArrow: ImageView
    private lateinit var tvDirection: TextView
    private lateinit var tvDistance: TextView
    private lateinit var tvTimer: TextView
    private lateinit var tvNorth: TextView
    private lateinit var tvSouth: TextView
    private lateinit var tvEast: TextView
    private lateinit var tvWest: TextView
    private lateinit var btnStartStop: Button
    private lateinit var btnProfile: Button

    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private val rotationMatrix = FloatArray(9)
    private val orientation = FloatArray(3)

    private var isMonitoring = false
    private var startTime: Long = 0
    private var timerHandler = Handler(Looper.getMainLooper())
    private var timerRunnable: Runnable? = null

    private var totalNorth = 0.0
    private var totalSouth = 0.0
    private var totalEast = 0.0
    private var totalWest = 0.0
    private var totalDistance = 0.0
    private var lastAzimuth = 0f
    private var stepCount = 0
    private var lastStepTime = 0L
    private val stepThreshold = 15.0
    private val stepDelayNs = 250000000L
    private val stepLength = 0.75

    private lateinit var authManager: AuthManager
    private lateinit var runManager: RunManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layoutId = resources.getIdentifier("activity_main", "layout", packageName)
        setContentView(layoutId)

        authManager = AuthManager(this)
        runManager = RunManager(this)

        initViews()
        setupSensors()
        setupButtons()

        if (!authManager.isLoggedIn()) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun initViews() {
        compassArrow = findViewById(resources.getIdentifier("compassArrow", "id", packageName))
        tvDirection = findViewById(resources.getIdentifier("tvDirection", "id", packageName))
        tvDistance = findViewById(resources.getIdentifier("tvDistance", "id", packageName))
        tvTimer = findViewById(resources.getIdentifier("tvTimer", "id", packageName))
        tvNorth = findViewById(resources.getIdentifier("tvNorth", "id", packageName))
        tvSouth = findViewById(resources.getIdentifier("tvSouth", "id", packageName))
        tvEast = findViewById(resources.getIdentifier("tvEast", "id", packageName))
        tvWest = findViewById(resources.getIdentifier("tvWest", "id", packageName))
        btnStartStop = findViewById(resources.getIdentifier("btnStartStop", "id", packageName))
        btnProfile = findViewById(resources.getIdentifier("btnProfile", "id", packageName))
    }

    private fun setupSensors() {
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        magnetometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    private fun setupButtons() {
        btnStartStop.setOnClickListener {
            if (isMonitoring) {
                stopMonitoring()
                saveRun()
                resetMonitoring()
                btnStartStop.text = "INICIAR"
            } else {
                startMonitoring()
                btnStartStop.text = "PARAR"
            }
        }

        btnProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }

    private fun startMonitoring() {
        isMonitoring = true
        btnStartStop.text = "PARAR"

        startTime = System.currentTimeMillis()
        startTimer()

        resetStatistics()

    }

    private fun stopMonitoring() {
        isMonitoring = false
        btnStartStop.text = "INICIAR"

        stopTimer()
    }

    private fun resetMonitoring() {
        isMonitoring = false
        totalDistance = 0.0
        totalNorth = 0.0
        totalSouth = 0.0
        totalEast = 0.0
        totalWest = 0.0
        stepCount = 0
        updateStatisticsDisplay()
        tvTimer.text = "00:00:00"
    }

    private fun startTimer() {
        timerRunnable = object : Runnable {
            override fun run() {
                val elapsed = System.currentTimeMillis() - startTime
                val hours = (elapsed / 3600000) % 24
                val minutes = (elapsed / 60000) % 60
                val seconds = (elapsed / 1000) % 60
                tvTimer.text =
                    String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
                timerHandler.postDelayed(this, 1000)
            }
        }
        timerHandler.post(timerRunnable!!)
    }

    private fun stopTimer() {
        timerRunnable?.let {
            timerHandler.removeCallbacks(it)
        }
    }

    private fun resetStatistics() {
        totalNorth = 0.0
        totalSouth = 0.0
        totalEast = 0.0
        totalWest = 0.0
        totalDistance = 0.0
        stepCount = 0
        updateStatisticsDisplay()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            when (event.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    System.arraycopy(event.values, 0, gravity, 0, 3)
                    if (isMonitoring) {
                        detectSteps(event.values, event.timestamp)
                    }
                }

                Sensor.TYPE_MAGNETIC_FIELD -> {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    updateCompass()
                }
            }
        }
    }

    private fun detectSteps(accelValues: FloatArray, timestamp: Long) {
        if (!isMonitoring) return

        val x = accelValues[0]
        val y = accelValues[1]
        val z = accelValues[2]

        val acceleration = sqrt(x * x + y * y + z * z)

        if (timestamp - lastStepTime > stepDelayNs && acceleration > stepThreshold) {
            stepCount++
            lastStepTime = timestamp
            calculateDisplacement()
        }
    }

    private fun updateCompass() {
        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
            SensorManager.getOrientation(rotationMatrix, orientation)

            val azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
            val degrees = (azimuth + 360) % 360

            // Rotaciona a seta da bússola
            compassArrow.rotation = -degrees
            updateDirectionText(degrees)

            if (isMonitoring) {
                lastAzimuth = degrees
            }
        }
    }

    private fun updateDirectionText(degrees: Float) {
        val direction = when {
            degrees >= 337.5 || degrees < 22.5 -> "N"
            degrees >= 22.5 && degrees < 67.5 -> "NE"
            degrees >= 67.5 && degrees < 112.5 -> "L"
            degrees >= 112.5 && degrees < 157.5 -> "SE"
            degrees >= 157.5 && degrees < 202.5 -> "S"
            degrees >= 202.5 && degrees < 247.5 -> "SO"
            degrees >= 247.5 && degrees < 292.5 -> "O"
            else -> "NO"
        }

        tvDirection.text = direction
    }

    private fun calculateDisplacement() {
        val radians = Math.toRadians(lastAzimuth.toDouble())
        val dx = stepLength * sin(radians)
        val dy = stepLength * cos(radians)

        when {
            lastAzimuth >= 315 || lastAzimuth < 45 -> totalNorth += abs(dy)
            lastAzimuth >= 45 && lastAzimuth < 135 -> totalEast += abs(dx)
            lastAzimuth >= 135 && lastAzimuth < 225 -> totalSouth += abs(dy)
            lastAzimuth >= 225 && lastAzimuth < 315 -> totalWest += abs(dx)
        }

        totalDistance += stepLength
        updateStatisticsDisplay()
    }

    private fun updateStatisticsDisplay() {
        tvDistance.text = String.format(Locale.getDefault(), "%.1f m", totalDistance)
        tvNorth.text = String.format(Locale.getDefault(), "%.1f m", totalNorth)
        tvSouth.text = String.format(Locale.getDefault(), "%.1f m", totalSouth)
        tvEast.text = String.format(Locale.getDefault(), "%.1f m", totalEast)
        tvWest.text = String.format(Locale.getDefault(), "%.1f m", totalWest)
    }

    private fun saveRun() {
        if (totalDistance == 0.0) {
            Toast.makeText(this, "Nenhuma distância percorrida", Toast.LENGTH_SHORT).show()
            return
        }

        val duration = System.currentTimeMillis() - startTime
        val minutes = (duration / 60000) % 60
        val seconds = (duration / 1000) % 60

        val distanceKm = totalDistance / 1000
        val pace = if (distanceKm > 0) (minutes * 60 + seconds) / distanceKm else 0.0
        val calories = distanceKm * 60

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val title = "Corrida ${dateFormat.format(Date())}"

        val notes = "N: ${String.format("%.1f", totalNorth)}m, " +
                "S: ${String.format("%.1f", totalSouth)}m, " +
                "L: ${String.format("%.1f", totalEast)}m, " +
                "O: ${String.format("%.1f", totalWest)}m"

        val success = runManager.addRun(
            title = title,
            distance = distanceKm,
            duration = duration.toInt(),
            pace = pace,
            calories = calories,
            notes = notes
        )

        if (success) {
            Toast.makeText(this, "Corrida salva com sucesso!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Erro ao salvar corrida", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onResume() {
        super.onResume()
        // Sempre manter os sensores da bússola registrados
        magnetometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
    }
}