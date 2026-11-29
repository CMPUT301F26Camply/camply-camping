package com.example.camply.campsite.view

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.camply.shared.view.CamplyScreen
import com.example.camply.shared.view.CenteredMessage
import com.example.camply.shared.view.PrimaryButton
import com.example.camply.shared.view.SecondaryButton
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory

/**
 * QR code scanner screen for entrants (US 01.12.01).
 *
 * Shows the device camera, asks for camera permission when needed, and reports the text of the
 * first QR code it reads. Checking what the text means, and opening the campsite, is left to the caller.
 */
class QRcodeScannerView {

    /**
     * Displays the scanner.
     *
     * @param errorMessage Message shown under the camera when the last scan was not accepted, or null.
     * @param onScanned Called once with the text of a scanned QR code. Scanning pauses until the owner taps "Scan again".
     * @param onDismissError Called when the entrant taps "Scan again", so the caller can clear its error.
     * @param onBack Called when leaving the scanner.
     */
    @Composable
    fun Display(
        errorMessage: String?,
        onScanned: (String) -> Unit,
        onDismissError: () -> Unit,
        onBack: () -> Unit
    ) {
        val context = LocalContext.current
        var hasPermission by remember {
            mutableStateOf(
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                        PackageManager.PERMISSION_GRANTED
            )
        }
        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted -> hasPermission = granted }

        LaunchedEffect(Unit) {
            if (!hasPermission) {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        CamplyScreen(title = "Scan QR code") {
            if (hasPermission) {
                ScannerPreview(
                    modifier = Modifier.weight(1f),
                    errorMessage = errorMessage,
                    onScanned = onScanned,
                    onDismissError = onDismissError
                )
            } else {
                CenteredMessage(
                    "Camera access is needed to scan a campsite QR code.",
                    "Allow camera"
                ) { permissionLauncher.launch(Manifest.permission.CAMERA) }
            }

            Spacer(Modifier.height(12.dp))

            SecondaryButton(
                text = "Back",
                onClick = onBack
            )
        }
    }

    @Composable
    private fun ScannerPreview(
        modifier: Modifier,
        errorMessage: String?,
        onScanned: (String) -> Unit,
        onDismissError: () -> Unit
    ) {
        val lifecycleOwner = LocalLifecycleOwner.current
        var scanner by remember { mutableStateOf<DecoratedBarcodeView?>(null) }
        var scanHandled by remember { mutableStateOf(false) }

        DisposableEffect(lifecycleOwner, scanner) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> if (!scanHandled) scanner?.resume()
                    Lifecycle.Event.ON_PAUSE -> scanner?.pause()
                    else -> {}
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                scanner?.pause()
            }
        }

        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Point your camera at a campsite QR code.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            AndroidView(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                factory = { context ->
                    DecoratedBarcodeView(context).apply {
                        barcodeView.decoderFactory = DefaultDecoderFactory(listOf(BarcodeFormat.QR_CODE))
                        setStatusText("")
                        decodeContinuous(BarcodeCallback { result ->
                            val text = result.text
                            if (!scanHandled && !text.isNullOrBlank()) {
                                scanHandled = true
                                pause()
                                onScanned(text)
                            }
                        })
                        resume()
                        scanner = this
                    }
                }
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                PrimaryButton(
                    text = "Scan again",
                    onClick = {
                        scanHandled = false
                        scanner?.resume()
                        onDismissError()
                    }
                )
            }
        }
    }
}