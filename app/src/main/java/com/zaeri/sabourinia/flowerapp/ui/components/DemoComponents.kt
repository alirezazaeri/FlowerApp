package com.zaeri.sabourinia.flowerapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.zaeri.sabourinia.flowerapp.ui.state.InferenceState
import java.util.Locale

@Composable
fun ImageActions(
    enabled: Boolean,
    onGallery: () -> Unit,
    onCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onGallery, enabled = enabled, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Gallery")
        }
        OutlinedButton(onClick = onCamera, enabled = enabled, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Camera")
        }
    }
}

@Composable
fun InferenceContent(
    state: InferenceState,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        InferenceState.Idle -> DemoInfoCard(modifier)
        InferenceState.Loading -> Card(modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("Processing locally…")
            }
        }
        is InferenceState.Error -> Card(
            modifier = modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text(
                    text = state.message,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onReset) { Text("Try another image") }
            }
        }
        is InferenceState.Success -> Card(modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.preview?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Selected flower image",
                        modifier = Modifier.fillMaxWidth().height(240.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("Prediction", style = MaterialTheme.typography.labelLarge)
                }
                Text(state.label, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Confidence: ${String.format(Locale.US, "%.2f", state.confidence * 100)}%"
                )
                Text(
                    "Model inference: ${String.format(Locale.US, "%.2f", state.inferenceLatencyMillis)} ms",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedButton(onClick = onReset) { Text("Classify another image") }
            }
        }
    }
}

@Composable
private fun DemoInfoCard(modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Model details", style = MaterialTheme.typography.titleMedium)
            Text("• 224 × 224 RGB input")
            Text("• 102 flower classes")
            Text("• TensorFlow Lite on-device inference")
            Text("• Images are processed locally and are not uploaded")
        }
    }
}
