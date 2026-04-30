package com.pdavis.trfc

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private val ioExecutor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val statusText = findViewById<TextView>(R.id.statusText)
        statusText.text = getString(R.string.backend_status_checking)

        ioExecutor.execute {
            val status = checkBackendHealth()
            runOnUiThread {
                statusText.text = status
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ioExecutor.shutdownNow()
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
}
