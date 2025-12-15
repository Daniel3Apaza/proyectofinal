package com.dan.proyecto_final.screen.walker.walks

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.dan.proyecto_final.vm.WalkerProfileViewModel

@Composable
fun PaseadorProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: WalkerProfileViewModel = viewModel(),
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val photoUri = viewModel.photoUri
    val walker = viewModel.currentWalker

    val fullPhotoUrl = walker?.photoUrl?.takeIf { it.startsWith("http") }

    LaunchedEffect(Unit) {
        viewModel.loadWalker()
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        viewModel.updatePhotoUri(uri)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onBack) { Text("Volver") }
        }

        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(Color.DarkGray)
                .clickable { launcher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            when {
                photoUri != null -> {
                    Image(
                        painter = rememberAsyncImagePainter(photoUri),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                fullPhotoUrl != null -> {
                    Image(
                        painter = rememberAsyncImagePainter(fullPhotoUrl),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                else -> Text("Subir foto", color = Color.White)
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                viewModel.uploadPhoto(
                    context = context,
                    onSuccess = {
                        Toast.makeText(context, "Foto actualizada", Toast.LENGTH_SHORT).show()
                    },
                    onError = { errorMsg ->
                        Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar foto")
        }

        Spacer(Modifier.height(20.dp))

        Text("Nombre: ${walker?.name ?: ""}")
        Text("Email: ${walker?.email ?: ""}")
    }
}
