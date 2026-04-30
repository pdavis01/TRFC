package com.pdavis.trfc

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Looper
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private val ioExecutor = Executors.newSingleThreadExecutor()
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var backendStatusText: TextView
    private lateinit var locationText: TextView
    private lateinit var pingText: TextView

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return

            locationText.text = getString(
                R.string.location_status_ok,
                location.latitude,
                location.longitude
            )

            ioExecutor.execute {
                val pingStatus = postLocationPing(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    speedMps = if (location.hasSpeed()) location.speed.toDouble() else null,
                    headingDeg = if (location.hasBearing()) location.bearing.toDouble() else null
                )

                runOnUiThread {
                    pingText.text = pingStatus
                }
            }
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startLocationUpdates()
        } else {
            locationText.text = getString(R.string.location_status_disabled)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        backendStatusText = findViewById(R.id.statusText)
        locationText = findViewById(R.id.locationText)
        pingText = findViewById(R.id.pingText)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        backendStatusText.text = getString(R.string.backend_status_checking)
        locationText.text = getString(R.string.location_status_waiting)

        ioExecutor.execute {
            val status = checkBackendHealth()
            runOnUiThread {
                backendStatusText.text = status
            }
        }

        requestLocationPermissionAndStart()
    }

    override fun onDestroy() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
        super.onDestroy()
        ioExecutor.shutdownNow()
    }

    private fun requestLocationPermissionAndStart() {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            startLocationUpdates()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(5000L)
            .setMinUpdateIntervalMillis(3000L)
            .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
            .build()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        fusedLocationClient.requestLocationUpdates(
            request,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    private fun checkBackendHealth(): String {
        return try {
            val url = URL("http://10.0.2.2:8000/health")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 3000
                readTimeout = 3000
            }

            val code = connection.responseCode
            connection.disconnect()

            if (code in 200..299) {
                getString(R.string.backend_status_ok)
            } else {
                getString(R.string.backend_status_http_error, code)
            }
        } catch (ex: Exception) {
            getString(R.string.backend_status_unreachable, ex.javaClass.simpleName)
        }
    }

    private fun postLocationPing(
        latitude: Double,
        longitude: Double,
        speedMps: Double?,
        headingDeg: Double?
    ): String {
        return try {
            val payload = JSONObject().apply {
                put("user_id", "dev-emulator")
                put("latitude", latitude)
                put("longitude", longitude)
                if (speedMps != null) put("speed_mps", speedMps)
                if (headingDeg != null) put("heading_deg", headingDeg)
            }

            val connection = (URL("http://10.0.2.2:8000/v1/location/ping").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 3000
                readTimeout = 3000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }

            connection.outputStream.use { out ->
                out.write(payload.toString().toByteArray(Charsets.UTF_8))
            }

            val code = connection.responseCode
            connection.disconnect()

            if (code in 200..299) {
                getString(R.string.location_status_ping_ok)
            } else {
                getString(R.string.location_status_ping_error, code)
            }
        } catch (ex: Exception) {
            getString(R.string.location_status_ping_failed, ex.javaClass.simpleName)
        }
    }
}
