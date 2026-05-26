package com.example

import android.net.VpnService
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.service.ConnectionState
import com.example.ui.VpnAppScreen
import com.example.ui.VpnViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: VpnViewModel by lazy {
        ViewModelProvider(this)[VpnViewModel::class.java]
    }

    // Prepare system dialog result launcher for network connection tunnel consent
    private val vpnPrepareLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // Authorized successfully, trigger connections
            viewModel.toggleConnection()
        } else {
            Toast.makeText(this, "Permission denied. Secure VPN connection cannot start.", Toast.LENGTH_LONG).show()
        }
    }

    private val requestNotificationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startVpnInternal()
        } else {
            Toast.makeText(this, "Notification permission is requested to display safe connection status.", Toast.LENGTH_LONG).show()
            startVpnInternal()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    VpnAppScreen(
                        viewModel = viewModel,
                        onToggleClick = { handleVpnToggle() }
                    )
                }
            }
        }
    }

    private fun handleVpnToggle() {
        val currentState = viewModel.connectionState.value
        // If we are actively protected, we can disconnect immediately
        if (currentState == ConnectionState.CONNECTED) {
            viewModel.toggleConnection()
        } else {
            // Verify and request POST_NOTIFICATIONS on Android 13+
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                val permissionCheck = checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                if (permissionCheck != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestNotificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    return
                }
            }
            startVpnInternal()
        }
    }

    private fun startVpnInternal() {
        val prepareIntent = VpnService.prepare(this)
        if (prepareIntent != null) {
            vpnPrepareLauncher.launch(prepareIntent)
        } else {
            // Already authorized, establish the service immediately
            viewModel.toggleConnection()
        }
    }
}
