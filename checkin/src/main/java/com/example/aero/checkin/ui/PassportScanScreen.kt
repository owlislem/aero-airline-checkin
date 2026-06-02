package com.example.aero.checkin.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aero.checkin.R
import com.example.aero.checkin.entity.PassportVerificationResponse
import com.example.aero.checkin.viewmodel.PassportScanState
import com.example.aero.checkin.viewmodel.PassportScanViewModel
import com.example.aero.core.state.UiState
import com.example.aero.core.ui.AeroTopBar
import com.example.aero.core.ui.LoadingView
import com.example.aero.core.ui.PrimaryActionButton
import java.io.File
import java.util.concurrent.Executor

private const val TAG = "PassportScanScreen"

@Composable
fun PassportScanRoute(
    bookingReference: String,
    viewModel: PassportScanViewModel = hiltViewModel(),
    onContinue: () -> Unit
) {
    LaunchedEffect(bookingReference) {
        viewModel.loadTrip(bookingReference)
    }
    val tripState by viewModel.tripState.collectAsState()
    val scanState by viewModel.scanState.collectAsState()
    val passportInfo by viewModel.passportInfo.collectAsState()
    val verificationState by viewModel.verificationState.collectAsState()
    val context = LocalContext.current
    var hasNavigated by remember { mutableStateOf(false) }

    LaunchedEffect(scanState) {
        when (scanState) {
            PassportScanState.CONFIRMED -> {
                val state = verificationState
                // Only navigate if verification succeeded AND verified flag is true
                if (!hasNavigated && state is UiState.Success && state.data.verified) {
                    hasNavigated = true
                    if (Log.isLoggable("PassportScanRoute", Log.DEBUG)) {
                        Log.d("PassportScanRoute", "PASSPORT_VERIFY: Navigation allowed - verified=true")
                    }
                    onContinue()
                } else if (!hasNavigated && state is UiState.Success && !state.data.verified) {
                    if (Log.isLoggable("PassportScanRoute", Log.DEBUG)) {
                        Log.d("PassportScanRoute", "PASSPORT_VERIFY: Navigation blocked - verified=false, reason: ${state.data.message}")
                    }
                }
            }
            else -> {}
        }
    }

    when (val state = tripState) {
        is UiState.Success -> {
            val trip = state.data
            PassportScanScreen(
                passengerName = trip.passengerName,
                bookingReference = trip.bookingReference,
                scanState = scanState,
                verificationState = verificationState,
                onCapturePassport = { uri ->
                    viewModel.onPhotoCaptured()
                    viewModel.scanPassport(context, uri, bookingReference)
                },
                onRetry = {
                    viewModel.resetScanState()
                    hasNavigated = false
                },
                onContinue = {
                    viewModel.confirmScan()
                }
            )
        }
        else -> LoadingView()
    }
}

@Composable
fun PassportScanScreen(
    passengerName: String,
    bookingReference: String,
    scanState: PassportScanState,
    verificationState: UiState<*>?,
    onCapturePassport: (Uri) -> Unit,
    onRetry: () -> Unit,
    onContinue: () -> Unit
) {
    val isProcessing = scanState == PassportScanState.SCAN_PROCESSING
    val isVerified = verificationState is UiState.Success && (verificationState.data as? PassportVerificationResponse)?.verified == true
    val isVerificationError = verificationState is UiState.Error || (verificationState is UiState.Success && (verificationState.data as? PassportVerificationResponse)?.verified == false)
    val showCamera = scanState == PassportScanState.CAMERA_OPEN
    val showCaptured = scanState == PassportScanState.CAPTURED_PHOTO || isProcessing || scanState == PassportScanState.SCAN_SUCCESS || scanState == PassportScanState.SCAN_ERROR

    Scaffold(
        topBar = { AeroTopBar(stringResource(R.string.passport_scan)) },
        bottomBar = {
            Box(Modifier.background(MaterialTheme.colorScheme.surface).padding(18.dp)) {
                PrimaryActionButton(
                    text = when {
                        isVerified -> stringResource(R.string.continue_action)
                        isProcessing -> stringResource(R.string.processing_action)
                        showCaptured && !isProcessing -> stringResource(R.string.retry_scan)
                        else -> stringResource(R.string.scan_passport)
                    },
                    onClick = {
                        when {
                            isVerified -> onContinue()
                            showCaptured && !isProcessing -> onRetry()
                        }
                    },
                    // Only enable Continue when verified, Retry when captured/error
                    enabled = isVerified || (showCaptured && !isProcessing && isVerificationError)
                )
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            PassportScanPanel(
                passengerName = passengerName,
                bookingReference = bookingReference,
                showCamera = showCamera,
                showCaptured = showCaptured,
                isProcessing = isProcessing,
                isVerified = isVerified,
                isVerificationError = isVerificationError,
                verificationState = verificationState,
                onCapturePassport = onCapturePassport,
                modifier = Modifier.padding(padding)
            )
            if (isProcessing) {
                LoadingView(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun PassportScanPanel(
    passengerName: String,
    bookingReference: String,
    showCamera: Boolean,
    showCaptured: Boolean,
    isProcessing: Boolean,
    isVerified: Boolean,
    isVerificationError: Boolean,
    verificationState: UiState<*>?,
    onCapturePassport: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.passport_position_hint),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge
        )

        if (showCamera) {
            CameraPreview(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.72f)
                    .clip(RoundedCornerShape(28.dp))
                    .border(3.dp, MaterialTheme.colorScheme.tertiary, RoundedCornerShape(28.dp)),
                onImageCaptureReady = { capture ->
                    imageCapture = capture
                }
            )

            Box(
                modifier = Modifier
                    .size(86.dp)
                    .border(5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                    .padding(8.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .clickable {
                        imageCapture?.let { capture ->
                            val file = File(context.cacheDir, "passport-${System.currentTimeMillis()}.jpg")
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
                            capture.takePicture(
                                outputOptions,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            file
                                        )
                                        onCapturePassport(uri)
                                    }

                                    override fun onError(exc: ImageCaptureException) {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.error_capture_failed, exc.message ?: ""),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                        }
                    }
            )

            Text(
                stringResource(R.string.mrz_visibility_hint),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        } else if (showCaptured) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.72f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    when {
                        isProcessing -> {
                            Text(
                                stringResource(R.string.scan_processing),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        isVerified -> {
                            Text(
                                stringResource(R.string.passport_document),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                stringResource(R.string.passport_scanned_success),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        isVerificationError -> {
                            Text(
                                stringResource(R.string.scan_failed),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        else -> {
                            Text(
                                stringResource(R.string.passport_document),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        // Only show verification message if there's an error or if verification succeeded
        if (verificationState is UiState.Success) {
            val response = verificationState.data as? PassportVerificationResponse
            if (response != null) {
                if (!response.verified) {
                    // Show error message for failed verification. Prefer the server's
                    // message and, when provided, hint which fields to re-check.
                    val baseMessage = response.message.ifBlank {
                        stringResource(R.string.passport_mismatch_default)
                    }
                    val fieldHint = mismatchedFieldsHint(response.mismatchedFields)
                    val mismatchMessage = if (fieldHint != null) {
                        stringResource(R.string.passport_mismatch_check_fields, baseMessage, fieldHint)
                    } else {
                        baseMessage
                    }
                    Text(
                        mismatchMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                } else {
                    // Show success message only when verified
                    Text(
                        response.message,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (verificationState is UiState.Error) {
            // Show user-friendly error message (already converted in ViewModel)
            Text(
                verificationState.message,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}


@Composable
private fun mismatchedFieldsHint(fields: List<String>?): String? {
    val nonEmpty = fields?.takeIf { it.isNotEmpty() } ?: return null
    val labels = mapOf(
        "firstName" to stringResource(R.string.field_first_name),
        "lastName" to stringResource(R.string.field_last_name),
        "passportNumber" to stringResource(R.string.field_passport_number),
        "nationality" to stringResource(R.string.field_nationality),
        "dateOfBirth" to stringResource(R.string.field_date_of_birth),
        "expiryDate" to stringResource(R.string.field_expiry_date)
    )
    return nonEmpty.joinToString(", ") { labels[it] ?: it }
}

@Composable
private fun CameraPreview(
    modifier: Modifier = Modifier,
    onImageCaptureReady: (ImageCapture) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember { mutableStateOf(
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    ) }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, context.getString(R.string.camera_permission_denied), Toast.LENGTH_SHORT).show()
        }
    }

    val previewView = remember { PreviewView(context).apply {
        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        scaleType = PreviewView.ScaleType.FILL_CENTER
    } }
    val imageCapture = remember { ImageCapture.Builder().build() }
    var cameraInitialized by remember { mutableStateOf(false) }

    // Request permission on first composition if not granted
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Only initialize camera after permission is granted
    LaunchedEffect(hasCameraPermission) {
        if (!hasCameraPermission) return@LaunchedEffect
        
        try {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    
                    // Create preview use case
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    // Try back camera first, fall back to front camera if not available
                    var cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageCapture
                        )
                        Log.d(TAG, "Back camera bound successfully")
                    } catch (exc: Exception) {
                        Log.w(TAG, "Back camera failed, trying front camera: ${exc.message}")
                        cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageCapture
                        )
                        Log.d(TAG, "Front camera bound successfully")
                    }
                    
                    cameraInitialized = true
                    onImageCaptureReady(imageCapture)
                } catch (exc: Exception) {
                    Log.e(TAG, "Camera initialization failed: ${exc.message}", exc)
                    Toast.makeText(context, context.getString(R.string.error_camera_init_failed, exc.message ?: ""), Toast.LENGTH_SHORT).show()
                }
            }, ContextCompat.getMainExecutor(context))
        } catch (exc: Exception) {
            Log.e(TAG, "Camera provider error: ${exc.message}", exc)
            Toast.makeText(context, context.getString(R.string.error_camera_provider_failed, exc.message ?: ""), Toast.LENGTH_SHORT).show()
        }
    }

    if (!hasCameraPermission) {
        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surface)
                .clip(RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    stringResource(R.string.camera_permission_required),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    stringResource(R.string.camera_permission_rationale),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.grant_permission))
                }
            }
        }
    } else {
        Box(
            modifier = modifier
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
