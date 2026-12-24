package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ArtisanEntity
import com.example.data.BanguiReference
import com.example.ui.components.AddPhotoButton
import com.example.ui.components.BanguiDropdownField
import com.example.ui.components.PortfolioPhotoGrid
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionRequestScreen(
    artisan: ArtisanEntity,
    defaultQuartier: String,
    defaultRepere: String,
    onPickPhotos: (uris: List<Uri>, current: List<String>, onResult: (List<String>) -> Unit) -> Unit,
    onSubmit: (
        description: String,
        scheduledDateTime: String,
        quartier: String,
        repere: String,
        urgency: String,
        budgetFcfa: Int?,
        photos: List<String>,
    ) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var description by rememberSaveable { mutableStateOf("") }
    var quartier by rememberSaveable { mutableStateOf(defaultQuartier.ifBlank { "Miskine" }) }
    var repere by rememberSaveable { mutableStateOf(defaultRepere) }
    var urgency by rememberSaveable { mutableStateOf(BanguiReference.URGENCY_OPTIONS.first()) }
    var budgetInput by rememberSaveable { mutableStateOf("") }
    var photoPaths by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedHour by rememberSaveable { mutableIntStateOf(10) }
    var selectedMinute by rememberSaveable { mutableIntStateOf(0) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    val formattedDateTime = remember(selectedDateMillis, selectedHour, selectedMinute) {
        val millis = selectedDateMillis ?: return@remember ""
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, selectedHour)
            set(Calendar.MINUTE, selectedMinute)
        }
        val dateStr = SimpleDateFormat("d MMM yyyy", Locale.FRANCE).format(Date(cal.timeInMillis))
        val timeStr = String.format(Locale.FRANCE, "%02d h %02d", selectedHour, selectedMinute)
        "$dateStr à $timeStr"
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3),
    ) { uris ->
        if (uris.isNotEmpty()) {
            onPickPhotos(uris, photoPaths) { updated -> photoPaths = updated }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMillis = state.selectedDateMillis
                    showDatePicker = false
                    showTimePicker = true
                }) { Text("Suivant") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Annuler") }
            },
        ) {
            DatePicker(state = state)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Heure souhaitée") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    selectedHour = timeState.hour
                    selectedMinute = timeState.minute
                    errorText = null
                    showTimePicker = false
                }) { Text("Valider") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Annuler") }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
            }
            Column {
                Text(
                    text = "Demande à ${artisan.name}",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "${artisan.trade} · ${artisan.quartier}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        errorText = null
                    },
                    label = { Text("Décrivez le problème") },
                    placeholder = { Text("Ex. Fuite sous l’évier de la cuisine...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mission_description_input"),
                )

                Text(
                    text = "Photos du problème (3 maximum)",
                    style = MaterialTheme.typography.labelLarge,
                )
                PortfolioPhotoGrid(
                    photoPaths = photoPaths,
                    trade = artisan.trade,
                    showRemove = true,
                    onRemove = { idx -> photoPaths = photoPaths.filterIndexed { i, _ -> i != idx } },
                )
                AddPhotoButton(
                    count = photoPaths.size,
                    maxCount = 3,
                    label = "Joindre des photos",
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                )

                // Date & Time Selector
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("mission_datetime_button"),
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 4.dp))
                    Text(
                        text = formattedDateTime.ifBlank { "Choisir date et heure souhaitées" },
                    )
                }

                BanguiDropdownField(
                    label = "Quartier",
                    value = quartier,
                    options = BanguiReference.QUARTIERS.map { it.name },
                    placeholder = "Choisir un quartier",
                    onSelect = { quartier = it },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                    testTag = "mission_quartier_dropdown",
                )

                OutlinedTextField(
                    value = repere,
                    onValueChange = {
                        repere = it
                        errorText = null
                    },
                    label = { Text("Adresse ou repère") },
                    placeholder = { Text("Ex. près du marché, portail vert") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mission_repere_input"),
                )

                Text(
                    text = "Urgence",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BanguiReference.URGENCY_OPTIONS.forEach { option ->
                        FilterChip(
                            selected = urgency == option,
                            onClick = { urgency = option },
                            label = { Text(option, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                OutlinedTextField(
                    value = budgetInput,
                    onValueChange = { raw -> budgetInput = raw.filter { it.isDigit() } },
                    label = { Text("Budget estimé en FCFA (facultatif)") },
                    leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mission_budget_input"),
                )

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Button(
                    onClick = {
                        if (description.trim().isBlank() || formattedDateTime.isBlank() || repere.trim().isBlank()) {
                            errorText = "Indiquez le problème, la date et le repère."
                        } else {
                            errorText = null
                            onSubmit(
                                description,
                                formattedDateTime,
                                quartier,
                                repere,
                                urgency,
                                budgetInput.toIntOrNull(),
                                photoPaths,
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("send_mission_button"),
                ) {
                    Text("Envoyer la demande")
                }
            }
        }
    }
}
