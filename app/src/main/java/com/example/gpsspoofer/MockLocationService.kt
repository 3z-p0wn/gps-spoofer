package com.example.gpsspoofer

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.Binder
import android.location.LocationManager
import android.location.Location
import android.location.provider.ProviderProperties
import android.util.Log
import android.content.Context
import kotlinx.coroutines.*
import android.annotation.SuppressLint
import android.os.SystemClock


class MockLocationService : Service() {

    companion object {
        const val TAG = "MockLocationService"
        var instance: MockLocationService? = null
    }

    private val binder = LocalBinder()
    var isMocking = false
    private lateinit var locationManager: LocationManager

    private var lat: Double = 0.0
    private var lon: Double = 0.0

    override fun onCreate() {
        super.onCreate()
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        Log.d(TAG, "Servicio creado")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onDestroy() {
        stopMockingLocation()
        super.onDestroy()
        Log.d(TAG, "Servicio destruido")
    }


    @OptIn(DelicateCoroutinesApi::class)
    @SuppressLint("MissingPermission")
    fun startMockingLocation(latitude: Double, longitude: Double) {
        // Will be added to location history if not existing.
        lat = latitude
        lon = longitude

        if (!isMocking) {
            isMocking = true
            GlobalScope.launch(Dispatchers.IO) {
                mockLocation()
            }
            Log.d(TAG, "Falsificando ubicación")
        }
    }

    fun stopMockingLocation() {
        if (isMocking) {
            isMocking = false
            Log.d(TAG, "Falsificación detenida")
        }
    }

    private fun addTestProvider(): Boolean {
        var successfullyAdded: Boolean
        try {
            locationManager.addTestProvider(
                LocationManager.GPS_PROVIDER,
                true,
                false,
                false,
                false,
                false,
                false,
                false,
                ProviderProperties.POWER_USAGE_HIGH,
                ProviderProperties.ACCURACY_FINE
            )
            successfullyAdded = true
            return successfullyAdded
        } catch (se: SecurityException) {
            // val ctx = gpsspoofer.shared.applicationContext
            Log.d(TAG, "Error, selecciona esta aplicación para localización ficticia")

            successfullyAdded = false
            return successfullyAdded
        }
    }

    private suspend fun mockLocation() {
        val providerAdded = addTestProvider()
        if (!providerAdded)
            return

        locationManager.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true)

        while (isMocking) {
            val mockLocation = Location(LocationManager.GPS_PROVIDER).apply {
                // Set your mock coordinates here
                latitude = lat
                longitude = lon
                altitude = 12.5
                time = System.currentTimeMillis()
                accuracy = 2f
                elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
            }

            locationManager.setTestProviderLocation(
                LocationManager.GPS_PROVIDER,
                mockLocation
            )
            Log.d(TAG, "Ubicación: $lat, $lon")
            // Sleep for a duration to simulate location update frequency
            delay(200L)
        }
    }

    inner class LocalBinder : Binder() {
        fun getService(): MockLocationService {
            return this@MockLocationService
        }
    }
}


