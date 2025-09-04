package com.example.gpsspoofer

import android.content.ComponentName
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.gpsspoofer.ui.theme.GPSSpooferTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import android.content.Intent
import android.content.Context
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.content.ContextCompat


class MainActivity : ComponentActivity() {
    private var mockService: MockLocationService? = null
    private var isBound = false
    
    private val connection = object: ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MockLocationService.LocalBinder
            mockService = binder.getService()
            isBound = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }

    fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun startMocking(lat: Double, lon: Double) {
        if (isBound && hasPermission()) {
            mockService?.startMockingLocation(lat,lon)
            if (mockService?.isMocking == true)
                Toast.makeText(this, "Falsificando ubicación...", Toast.LENGTH_SHORT).show()
        } else if (!isBound && hasPermission())
            Toast.makeText(this, "Servicio no vinculado", Toast.LENGTH_SHORT).show()
        else
            Toast.makeText(this, "Sin permisos de localización", Toast.LENGTH_SHORT).show()
    }

    fun stopMocking() {
        if (isBound && hasPermission()) {
            mockService?.stopMockingLocation()
            if (mockService?.isMocking == false)
                Toast.makeText(this, "Falsificación detenida...", Toast.LENGTH_SHORT).show()
        } else if (!isBound && hasPermission())
            Toast.makeText(this, "Servicio no vinculado", Toast.LENGTH_SHORT).show()
        else
            Toast.makeText(this, "Sin permisos de localización", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GPSSpooferTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LocationForm(
                        modifier = Modifier.padding(innerPadding),
                        //{ lat, lon -> mockService?.startMocking(lat, lon)},
                        //{mockService?.stopMocking()}
                        this,
                        {lat, lon -> startMocking(lat,lon)},
                        { stopMocking() }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Intent(this, MockLocationService::class.java).also { intent -> 
            bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }
}

@Composable
fun LocationForm(modifier: Modifier = Modifier, activity: MainActivity, onStart: (Double, Double) -> Unit, onStop: () -> Unit) {

    var longitud by remember { mutableStateOf("") }
    var latitud by remember { mutableStateOf("") }


    Column (
        modifier = Modifier.padding(25.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Coordenadas:",
            modifier = modifier
        )
        
        OutlinedTextField(
            value = latitud,
            onValueChange = {latitud = it},
            label = { Text("Latitud") }
        )
        OutlinedTextField(
            value = longitud,
            onValueChange = {longitud = it},
            label = { Text("Longitud") }
        )

        Row {
            OutlinedButton(onClick = {
                val lat = latitud.toDoubleOrNull()
                val lon = longitud.toDoubleOrNull()

                if (lat != null && lon != null) {
                    // Iniciamos mock
                    onStart(lat, lon)
                }

            }) {
                Text("Spoof!")
            }

            Spacer(Modifier.width(20.dp))

            OutlinedButton(onClick = { onStop() }) { // Parar mock
                Text("Stop")
            }

        }
    }
}

