package ru.danilin52.historyreference.ui.events

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import ru.danilin52.historyreference.R
import ru.danilin52.historyreference.data.EventCategory
import ru.danilin52.historyreference.data.HistoricalEvent
import ru.danilin52.historyreference.data.HistoryRepository
import ru.danilin52.historyreference.data.media.MediaStorage
import ru.danilin52.historyreference.ui.components.PhotoPickerField
import ru.danilin52.historyreference.ui.components.categoryLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormScreen(
    repository: HistoryRepository,
    eventId: Long?,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit
) {
    val eventFlow = remember(eventId) {
        eventId?.let(repository::event) ?: flowOf(null)
    }
    val existingEvent by eventFlow.collectAsStateWithLifecycle(initialValue = null)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var initialized by remember(eventId) { mutableStateOf(eventId == null) }
    var date by remember(eventId) { mutableStateOf("") }
    var title by remember(eventId) { mutableStateOf("") }
    var description by remember(eventId) { mutableStateOf("") }
    var category by remember(eventId) { mutableStateOf(EventCategory.OTHER) }
    var place by remember(eventId) { mutableStateOf("") }
    var importanceText by remember(eventId) { mutableStateOf("5") }
    var imageUrl by remember(eventId) { mutableStateOf("") }
    var photoPath by remember(eventId) { mutableStateOf<String?>(null) }
    var originalPhotoPath by remember(eventId) { mutableStateOf<String?>(null) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(existingEvent) {
        val event = existingEvent ?: return@LaunchedEffect
        if (!initialized) {
            date = event.date
            title = event.title
            description = event.description
            category = event.category
            place = event.place
            importanceText = event.importance.toString()
            imageUrl = event.imageUrl.orEmpty()
            photoPath = event.photoPath
            originalPhotoPath = event.photoPath
            initialized = true
        }
    }

    val importance = importanceText.toIntOrNull()
    val validDate = DATE_PATTERN.matches(date.trim())
    val formIsValid = initialized &&
        validDate &&
        title.isNotBlank() &&
        description.isNotBlank() &&
        place.isNotBlank() &&
        importance in 1..10

    fun cancelEditing() {
        if (photoPath != null && photoPath != originalPhotoPath) {
            MediaStorage.delete(context, photoPath)
        }
        onBack()
    }

    BackHandler(onBack = ::cancelEditing)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (eventId == null) R.string.event_new_title
                            else R.string.event_edit_title
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = ::cancelEditing) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    TextButton(
                        enabled = formIsValid,
                        onClick = {
                            val newPhotoPath = photoPath
                            val oldPhotoPath = originalPhotoPath
                            val value = HistoricalEvent(
                                id = existingEvent?.id ?: 0,
                                date = date.trim(),
                                title = title.trim(),
                                description = description.trim(),
                                category = category,
                                place = place.trim(),
                                importance = requireNotNull(importance),
                                imageUrl = imageUrl.trim().ifBlank { null },
                                photoPath = newPhotoPath
                            )
                            scope.launch {
                                val savedId = if (eventId == null) {
                                    repository.createEvent(value)
                                } else {
                                    repository.updateEvent(value)
                                    value.id
                                }
                                if (oldPhotoPath != null && oldPhotoPath != newPhotoPath) {
                                    MediaStorage.delete(context, oldPhotoPath)
                                }
                                onSaved(savedId)
                            }
                        }
                    ) {
                        Text(stringResource(R.string.action_save))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.event_form_date_label)) },
                    placeholder = { Text(stringResource(R.string.event_form_date_placeholder)) },
                    supportingText = {
                        if (date.isNotEmpty() && !validDate) {
                            Text(stringResource(R.string.event_form_date_error))
                        }
                    },
                    isError = date.isNotEmpty() && !validDate,
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.event_form_title_label)) },
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.event_form_description_label)) },
                    minLines = 4
                )
            }
            item {
                Box {
                    OutlinedButton(onClick = { categoryMenuExpanded = true }) {
                        Text(
                            stringResource(
                                R.string.event_form_category,
                                categoryLabel(category)
                            )
                        )
                    }
                    DropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false }
                    ) {
                        EventCategory.entries.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(categoryLabel(item)) },
                                onClick = {
                                    category = item
                                    categoryMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = place,
                    onValueChange = { place = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.event_form_place_label)) },
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = importanceText,
                    onValueChange = { importanceText = it.filter(Char::isDigit).take(2) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.event_form_importance_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = importanceText.isNotEmpty() && importance !in 1..10,
                    singleLine = true
                )
            }
            item {
                PhotoPickerField(
                    photoPath = photoPath,
                    fallbackUrl = imageUrl.trim().ifBlank { null },
                    originalPhotoPath = originalPhotoPath,
                    onPhotoChanged = { photoPath = it }
                )
            }
            item {
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.event_form_image_url_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true
                )
            }
        }
    }
}

private val DATE_PATTERN = Regex("\\d{4}-\\d{2}-\\d{2}")
