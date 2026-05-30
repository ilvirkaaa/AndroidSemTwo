package com.example.androidsemtwo

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.example.androidsemtwo.presentation.BooksApp
import com.example.androidsemtwo.presentation.BooksViewModel
import com.example.androidsemtwo.presentation.BooksViewModelFactory
import com.example.androidsemtwo.telemetry.FirebaseTelemetry
import com.example.androidsemtwo.ui.theme.AndroidSemTwoTheme
import javax.inject.Inject

class MainActivity : ComponentActivity() {
    @Inject
    lateinit var viewModelFactory: BooksViewModelFactory

    @Inject
    lateinit var telemetry: FirebaseTelemetry

    private val viewModel: BooksViewModel by viewModels {
        viewModelFactory
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        // The FCM service checks the permission before displaying notifications.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        (application as AndroidSemTwoApplication).appComponent.inject(this)
        super.onCreate(savedInstanceState)
        telemetry.initialize()
        enableEdgeToEdge()
        setContent {
            AndroidSemTwoTheme {
                BooksApp(
                    viewModel = viewModel,
                    onAppReadyForNotifications = ::requestNotificationPermissionIfNeeded,
                )
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val isGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED

        if (!isGranted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
