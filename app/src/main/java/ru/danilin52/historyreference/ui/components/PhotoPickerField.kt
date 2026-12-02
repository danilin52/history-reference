package ru.danilin52.historyreference.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ru.danilin52.historyreference.R
import ru.danilin52.historyreference.data.media.MediaStorage
import java.io.File

@Composable
fun PhotoPickerField(
    photoPath: String?,
    onPhotoChanged: (String?) -> Unit,
    modifier: Modifier = Modifier,
    fallbackUrl: String? = null,
    originalPhotoPath: String? = null
) {
    val context = LocalContext.current
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun applyPhoto(path: String?) {
        val previous = photoPath
        if (previous != null && previous != path && previous != originalPhotoPath) {
            MediaStorage.delete(context, previous)
        }
        onPhotoChanged(path)
        error = null
    }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val imported = MediaStorage.importImage(context, uri)
            if (imported == null) {
                error = context.getString(R.string.photo_error_import)
            } else {
                applyPhoto(imported)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (success && file != null && file.length() > 0) {
            applyPhoto(file.absolutePath)
        } else {
            file?.delete()
            if (!success) {
                error = context.getString(R.string.photo_error_camera_cancelled)
            }
        }
    }

    fun launchCamera() {
        val file = MediaStorage.createPhotoFile(context)
        pendingCameraFile = file
        runCatching {
            cameraLauncher.launch(MediaStorage.fileProviderUri(context, file))
        }.onFailure {
            file.delete()
            pendingCameraFile = null
            error = context.getString(R.string.photo_error_no_camera)
        }
    }

    val previewModel = MediaStorage.model(photoPath ?: fallbackUrl)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            stringResource(R.string.photo_section_title),
            style = MaterialTheme.typography.titleSmall
        )

        if (previewModel != null) {
            AsyncImage(
                model = previewModel,
                contentDescription = stringResource(R.string.cd_photo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.photo_not_selected),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    pickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.photo_pick))
            }
            OutlinedButton(
                onClick = ::launchCamera,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.photo_take))
            }
        }

        if (photoPath != null) {
            TextButton(onClick = { applyPhoto(null) }) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.photo_delete))
            }
        }

        Text(
            text = stringResource(R.string.photo_hint),
            style = MaterialTheme.typography.bodySmall
        )

        error?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
