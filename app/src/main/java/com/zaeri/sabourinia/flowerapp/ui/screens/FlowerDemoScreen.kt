package com.zaeri.sabourinia.flowerapp.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaeri.sabourinia.flowerapp.ui.components.ImageActions
import com.zaeri.sabourinia.flowerapp.ui.components.InferenceContent
import com.zaeri.sabourinia.flowerapp.ui.state.InferenceState
import com.zaeri.sabourinia.flowerapp.ui.state.ModelStatus
import com.zaeri.sabourinia.flowerapp.utils.TemporaryCameraFileManager
import com.zaeri.sabourinia.flowerapp.viewmodel.FlowerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowerDemoScreen(viewModel: FlowerViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val fileManager = remember(context.cacheDir) { TemporaryCameraFileManager(context.cacheDir) }
    val scope = rememberCoroutineScope()
    var pendingCameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    var showCameraSettings by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(fileManager) {
        withContext(Dispatchers.IO) { fileManager.cleanStaleFiles() }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.classify(uri.toString())
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { captured ->
        val file = pendingCameraPath?.let(::File)
        val uri = pendingCameraUri
        pendingCameraPath = null
        pendingCameraUri = null

        if (captured && file != null && uri != null) {
            viewModel.classify(uri, temporaryCameraFile = file)
        } else {
            scope.launch(Dispatchers.IO) { fileManager.delete(file) }
        }
    }

    val createAndLaunchCamera = {
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) { fileManager.create() }
            }.onSuccess { file ->
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )
                pendingCameraPath = file.absolutePath
                pendingCameraUri = uri.toString()
                cameraLauncher.launch(uri)
            }.onFailure {
                viewModel.showError("A temporary camera file could not be created.")
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showCameraSettings = false
            createAndLaunchCamera()
        } else {
            val activity = context as? Activity
            val canRequestAgain = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(
                    it,
                    Manifest.permission.CAMERA
                )
            } == true
            showCameraSettings = !canRequestAgain
            viewModel.showError(
                if (canRequestAgain) {
                    "Camera permission is required to take a photo."
                } else {
                    "Camera access is disabled. Enable it in app settings to take a photo."
                }
            )
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Flower Identifier") }) }
    ) { padding ->
        DemoBody(
            contentPadding = padding,
            modelStatus = uiState.modelStatus,
            inferenceState = uiState.inference,
            onGallery = {
                showCameraSettings = false
                galleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onCamera = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                ) {
                    showCameraSettings = false
                    createAndLaunchCamera()
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onReset = {
                showCameraSettings = false
                viewModel.reset()
            },
            showCameraSettings = showCameraSettings,
            onOpenCameraSettings = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                )
            }
        )
    }
}

@Composable
private fun DemoBody(
    contentPadding: PaddingValues,
    modelStatus: ModelStatus,
    inferenceState: InferenceState,
    onGallery: () -> Unit,
    onCamera: () -> Unit,
    onReset: () -> Unit,
    showCameraSettings: Boolean,
    onOpenCameraSettings: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val actionsEnabled = modelStatus is ModelStatus.Ready && inferenceState !is InferenceState.Loading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "A minimal engineering demo for private, offline flower recognition.",
            style = MaterialTheme.typography.bodyLarge
        )
        ModelStatusLine(modelStatus)
        ImageActions(
            enabled = actionsEnabled,
            onGallery = onGallery,
            onCamera = onCamera
        )
        InferenceContent(
            state = inferenceState,
            onReset = onReset,
            modifier = Modifier.fillMaxWidth()
        )
        if (showCameraSettings) {
            OutlinedButton(
                onClick = onOpenCameraSettings,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open app settings")
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Machine learning project",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "github.com/alirezazaeri/Flower-Classification",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )
        androidx.compose.material3.TextButton(
            onClick = {
                uriHandler.openUri("https://github.com/alirezazaeri/Flower-Classification")
            }
        ) {
            Text("Open related ML repository")
        }
        Text(
            "Authors: Alireza Zaeri and Fatemeh Sabourinia",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ModelStatusLine(status: ModelStatus) {
    when (status) {
        ModelStatus.Checking -> {
            Icon(Icons.Default.HourglassTop, contentDescription = null)
            Text("Validating bundled model…")
        }
        is ModelStatus.Ready -> {
            Icon(Icons.Default.CheckCircle, contentDescription = null)
            Text("Model ready • ${status.info.classCount} classes • offline")
        }
        is ModelStatus.Unavailable -> {
            Icon(Icons.Default.Error, contentDescription = null)
            Text(status.message, color = MaterialTheme.colorScheme.error)
        }
    }
}
