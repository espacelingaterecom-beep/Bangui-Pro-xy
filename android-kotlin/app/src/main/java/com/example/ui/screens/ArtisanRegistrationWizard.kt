package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ArtisanEntity
import com.example.data.ArtisanProfileInput
import com.example.data.BanguiReference
import com.example.data.ThemeMode
import com.example.ui.LocalAppStrings
import com.example.ui.components.AddPhotoButton
import com.example.ui.components.BanguiDropdownField
import com.example.ui.components.PortfolioPhotoGrid
import com.example.ui.components.ThemeModeSelector
import com.example.ui.components.TradeCatalogPickerField
import com.example.ui.components.formatFcfa
import com.example.ui.theme.MoovMoneyColor
import com.example.ui.theme.OrangeMoneyColor
import com.example.ui.theme.SavannaGreen
import java.io.File

private val START_HOUR_OPTIONS = listOf("06:00", "06:30", "07:00", "07:30", "08:00", "08:30", "09:00", "10:00")
private val END_HOUR_OPTIONS = listOf("16:00", "17:00", "17:30", "18:00", "18:30", "19:00", "20:00", "21:00", "22:00")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArtisanSignupScreen(
    existing: ArtisanEntity?,
    sessionPhone: String = "",
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onSelectTheme: (ThemeMode) -> Unit = {},
    onCopySinglePhoto: (uri: Uri, onResult: (String?) -> Unit) -> Unit,
    onPickPhotos: (uris: List<Uri>, current: List<String>, onResult: (List<String>) -> Unit) -> Unit,
    onSave: (ArtisanProfileInput) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    var currentStep by rememberSaveable(existing?.id) { mutableIntStateOf(0) }
    var maxVisitedStep by rememberSaveable(existing?.id) { mutableIntStateOf(if (existing != null) 3 else 0) }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    // Step 1: Identity & ID document
    var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var phone by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.phone?.ifBlank { sessionPhone } ?: sessionPhone)
    }
    var birthYearInput by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.birthYear?.toString().orEmpty())
    }
    var workshopAddress by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.workshopAddress.orEmpty())
    }
    var idDocumentType by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.idDocumentType?.ifBlank { BanguiReference.ID_DOCUMENT_TYPES.first() } ?: BanguiReference.ID_DOCUMENT_TYPES.first())
    }
    var idDocumentNumber by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.idDocumentNumber.orEmpty())
    }
    var idDocumentPhotoPath by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.idDocumentPhotoPath.orEmpty())
    }

    // Step 2: Trade, experience & covered areas
    var trade by rememberSaveable(existing?.id) { mutableStateOf(existing?.trade.orEmpty()) }
    var yearsExperience by rememberSaveable(existing?.id) { mutableIntStateOf(existing?.yearsExperience ?: 3) }
    var specialtiesCsv by rememberSaveable(existing?.id) { mutableStateOf(existing?.specialtiesCsv.orEmpty()) }
    var customSpecialty by rememberSaveable { mutableStateOf("") }
    var quartier by rememberSaveable(existing?.id) { mutableStateOf(existing?.quartier.orEmpty()) }
    var coveredQuartiersCsv by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.coveredQuartiersCsv.orEmpty())
    }
    var bio by rememberSaveable(existing?.id) { mutableStateOf(existing?.bio.orEmpty()) }

    // Step 3: Schedule, pricing & Mobile Money
    var workingDaysCsv by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.workingDaysCsv?.ifBlank { "Lun|Mar|Mer|Jeu|Ven|Sam" } ?: "Lun|Mar|Mer|Jeu|Ven|Sam")
    }
    var workingHoursStart by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.workingHoursStart?.ifBlank { "07:30" } ?: "07:30")
    }
    var workingHoursEnd by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.workingHoursEnd?.ifBlank { "18:00" } ?: "18:00")
    }
    var acceptsUrgent by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.acceptsUrgent ?: false)
    }
    var rateInput by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.baseRateFcfa?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var diagnosticInput by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.diagnosticFeeFcfa?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var urgentSurchargeInput by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.urgentSurchargeFcfa?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var acceptedPaymentsCsv by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.acceptedPaymentMethodsCsv?.ifBlank { "Orange Money|Espèces" } ?: "Orange Money|Espèces")
    }
    var orangeMoneyNumber by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.orangeMoneyNumber.orEmpty())
    }
    var moovMoneyNumber by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.moovMoneyNumber.orEmpty())
    }

    // Step 4: Portfolio photos
    var photoPaths by remember(existing?.id) { mutableStateOf(existing?.photoPaths.orEmpty()) }

    val specialties = specialtiesCsv.split('|').filter { it.isNotBlank() }
    val coveredQuartiers = coveredQuartiersCsv.split('|').filter { it.isNotBlank() }
    val workingDays = workingDaysCsv.split('|').filter { it.isNotBlank() }
    val acceptedPayments = acceptedPaymentsCsv.split('|').filter { it.isNotBlank() }

    val idPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onCopySinglePhoto(uri) { savedPath ->
                if (!savedPath.isNullOrBlank()) {
                    idDocumentPhotoPath = savedPath
                    errorText = null
                }
            }
        }
    }

    val portfolioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3),
    ) { uris ->
        if (uris.isNotEmpty()) {
            onPickPhotos(uris, photoPaths) { updated -> photoPaths = updated }
        }
    }

    BackHandler(enabled = currentStep > 0 || existing != null) {
        if (currentStep > 0) {
            errorText = null
            currentStep -= 1
        } else {
            onBack()
        }
    }

    fun validateStep(step: Int): String? = when (step) {
        0 -> when {
            name.trim().length < 3 -> "Indiquez votre nom et prénom complets."
            phone.filter { it.isDigit() }.length < 8 -> "Indiquez un numéro de téléphone valide."
            workshopAddress.trim().isBlank() -> "Précisez l’adresse ou le repère de votre atelier."
            idDocumentNumber.trim().length < 4 -> "Renseignez le numéro de votre pièce d’identité."
            existing == null && idDocumentPhotoPath.isBlank() -> "Ajoutez une photo de votre pièce justificative."
            birthYearInput.isNotBlank() && (birthYearInput.toIntOrNull() !in 1940..2008) ->
                "Année de naissance invalide (1940 – 2008)."
            else -> null
        }

        1 -> when {
            trade.isBlank() -> "Choisissez votre métier principal."
            quartier.isBlank() -> "Choisissez votre quartier principal."
            coveredQuartiers.isEmpty() && quartier.isBlank() -> "Sélectionnez au moins un quartier couvert."
            else -> null
        }

        2 -> when {
            workingDays.isEmpty() -> "Sélectionnez au moins un jour d’ouverture."
            (rateInput.toIntOrNull() ?: 0) <= 0 -> "Indiquez un tarif de départ supérieur à 0 FCFA."
            acceptedPayments.isEmpty() -> "Sélectionnez au moins un moyen de paiement."
            "Orange Money" in acceptedPayments && orangeMoneyNumber.filter { it.isDigit() }.length < 8 ->
                "Indiquez votre numéro Orange Money."
            "Moov Money" in acceptedPayments && moovMoneyNumber.filter { it.isDigit() }.length < 8 ->
                "Indiquez votre numéro Moov Money."
            else -> null
        }

        else -> null
    }

    val scrollState = rememberScrollState()
    val stepLabels = listOf(s.stepIdentity, s.stepTrade, s.stepRates, s.stepPortfolio)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (existing != null) s.myProfileTitle else s.artisanSpaceTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = SavannaGreen,
        )
        if (existing != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = if (existing.isValidated) SavannaGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Statut : ${existing.validation.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }

        WizardStepperBar(
            labels = stepLabels,
            currentStep = currentStep,
            maxVisitedStep = maxVisitedStep,
            onSelectStep = { target ->
                if (target <= maxVisitedStep) {
                    errorText = null
                    currentStep = target
                }
            },
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            AnimatedContent(
                targetState = currentStep,
                label = "artisan_wizard_step",
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (step) {
                        0 -> {
                            Text(
                                text = "1. Identité & pièce justificative",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SavannaGreen,
                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it; errorText = null },
                                label = { Text("Nom et prénom complets *") },
                                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("artisan_name_input"),
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it; errorText = null },
                                label = { Text("${s.contactPhoneOptional} *") },
                                placeholder = { Text("+236 75 00 00 00") },
                                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("artisan_phone_input"),
                            )
                            OutlinedTextField(
                                value = birthYearInput,
                                onValueChange = { raw -> birthYearInput = raw.filter { it.isDigit() }.take(4); errorText = null },
                                label = { Text(s.birthYearLabel) },
                                placeholder = { Text("Ex. 1990") },
                                leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("artisan_birth_year_input"),
                            )
                            OutlinedTextField(
                                value = workshopAddress,
                                onValueChange = { workshopAddress = it; errorText = null },
                                label = { Text("${s.workshopAddressLabel} *") },
                                placeholder = { Text("Ex. Près du marché Gobongo") },
                                leadingIcon = { Icon(Icons.Rounded.HomeWork, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("artisan_workshop_input"),
                            )
                            HorizontalDivider()
                            BanguiDropdownField(
                                label = "${s.idDocTypeLabel} *",
                                value = idDocumentType,
                                options = BanguiReference.ID_DOCUMENT_TYPES,
                                placeholder = "Type de pièce",
                                onSelect = { idDocumentType = it; errorText = null },
                                leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                                testTag = "artisan_id_type_dropdown",
                            )
                            OutlinedTextField(
                                value = idDocumentNumber,
                                onValueChange = { idDocumentNumber = it; errorText = null },
                                label = { Text("${s.idDocNumberLabel} *") },
                                placeholder = { Text("Ex. CF-2022-48192") },
                                leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("artisan_id_number_input"),
                            )
                            Text(s.idDocPhotoLabel + if (existing == null) " *" else "", style = MaterialTheme.typography.labelLarge)
                            if (idDocumentPhotoPath.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, SavannaGreen.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    AsyncImage(
                                        model = File(idDocumentPhotoPath),
                                        contentDescription = s.idDocPhotoLabel,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                            .clip(RoundedCornerShape(14.dp)),
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    idPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pick_id_photo_button"),
                            ) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (idDocumentPhotoPath.isBlank()) s.addIdPhoto else s.replaceIdPhoto)
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = SavannaGreen, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = s.idDocPrivateNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        1 -> {
                            Text(
                                text = "2. Savoir-faire & zones couvertes",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SavannaGreen,
                            )
                            TradeCatalogPickerField(
                                label = "${s.tradeLabel} *",
                                value = trade,
                                placeholder = "Rechercher parmi ${BanguiReference.CATEGORIES.size} métiers et services…",
                                onSelect = {
                                    trade = it
                                    errorText = null
                                },
                                testTag = "artisan_trade_dropdown",
                            )

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(s.experienceYearsLabel, style = MaterialTheme.typography.labelLarge)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { if (yearsExperience > 0) yearsExperience -= 1 },
                                            modifier = Modifier.testTag("experience_minus_button"),
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Diminuer")
                                        }
                                        Text(
                                            text = "$yearsExperience ans",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = SavannaGreen,
                                            modifier = Modifier.width(64.dp),
                                            textAlign = TextAlign.Center,
                                        )
                                        IconButton(
                                            onClick = { if (yearsExperience < 45) yearsExperience += 1 },
                                            modifier = Modifier.testTag("experience_plus_button"),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Augmenter")
                                        }
                                    }
                                }
                            }

                            Text(s.specialtiesLabel, style = MaterialTheme.typography.labelLarge)
                            val suggestions = (BanguiReference.specialtiesFor(trade) + specialties).distinct()
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                suggestions.forEach { tag ->
                                    val selected = tag in specialties
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            val updated = if (selected) specialties - tag else (specialties + tag).distinct()
                                            specialtiesCsv = updated.joinToString("|")
                                        },
                                        label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SavannaGreen,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedTextField(
                                    value = customSpecialty,
                                    onValueChange = { customSpecialty = it },
                                    placeholder = { Text(s.addSpecialtyHint) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedButton(
                                    onClick = {
                                        val clean = customSpecialty.trim()
                                        if (clean.isNotBlank() && clean !in specialties) {
                                            specialtiesCsv = (specialties + clean).joinToString("|")
                                            customSpecialty = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(52.dp),
                                ) {
                                    Text("+")
                                }
                            }

                            BanguiDropdownField(
                                label = "Quartier principal *",
                                value = quartier,
                                options = BanguiReference.QUARTIERS.map { it.name },
                                placeholder = "Votre quartier d’attache",
                                onSelect = { selectedQ ->
                                    quartier = selectedQ
                                    if (selectedQ !in coveredQuartiers) {
                                        coveredQuartiersCsv = (coveredQuartiers + selectedQ).distinct().joinToString("|")
                                    }
                                    errorText = null
                                },
                                leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                                testTag = "artisan_quartier_dropdown",
                            )

                            Text("${s.coveredQuartiersLabel} *", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                BanguiReference.QUARTIERS.forEach { q ->
                                    val selected = q.name in coveredQuartiers || q.name == quartier
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            if (q.name == quartier) return@FilterChip
                                            val updated = if (q.name in coveredQuartiers) {
                                                coveredQuartiers - q.name
                                            } else {
                                                (coveredQuartiers + q.name).distinct()
                                            }
                                            coveredQuartiersCsv = updated.joinToString("|")
                                        },
                                        label = { Text(q.name, style = MaterialTheme.typography.labelSmall) },
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = bio,
                                onValueChange = { bio = it },
                                label = { Text(s.bioLabel) },
                                placeholder = { Text("Ex. Dépannage rapide, matériel fourni, devis clair...") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("artisan_bio_input"),
                            )
                        }

                        2 -> {
                            Text(
                                text = "3. Horaires, tarifs & Mobile Money",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SavannaGreen,
                            )
                            Text("${s.workingDaysLabel} *", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                BanguiReference.WORKING_DAYS.forEach { day ->
                                    val selected = day in workingDays
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            val updated = if (selected) workingDays - day else (workingDays + day)
                                            workingDaysCsv = BanguiReference.WORKING_DAYS.filter { it in updated }.joinToString("|")
                                            errorText = null
                                        },
                                        label = { Text(day, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SavannaGreen,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                }
                            }
                            Text(s.workingHoursLabel, style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                BanguiDropdownField(
                                    label = "Ouverture",
                                    value = workingHoursStart,
                                    options = START_HOUR_OPTIONS,
                                    placeholder = "07:30",
                                    onSelect = { workingHoursStart = it },
                                    leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "artisan_hours_start",
                                )
                                BanguiDropdownField(
                                    label = "Fermeture",
                                    value = workingHoursEnd,
                                    options = END_HOUR_OPTIONS,
                                    placeholder = "18:00",
                                    onSelect = { workingHoursEnd = it },
                                    leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "artisan_hours_end",
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = s.acceptsUrgentLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(
                                    checked = acceptsUrgent,
                                    onCheckedChange = { acceptsUrgent = it },
                                    modifier = Modifier.testTag("artisan_urgent_switch"),
                                )
                            }

                            HorizontalDivider()
                            OutlinedTextField(
                                value = rateInput,
                                onValueChange = { raw -> rateInput = raw.filter { it.isDigit() }; errorText = null },
                                label = { Text("Tarif de départ en FCFA *") },
                                placeholder = { Text("Ex. 8000") },
                                leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("artisan_rate_input"),
                            )
                            OutlinedTextField(
                                value = diagnosticInput,
                                onValueChange = { raw -> diagnosticInput = raw.filter { it.isDigit() } },
                                label = { Text(s.diagnosticFeeLabel) },
                                placeholder = { Text("Ex. 2500 (0 si gratuit)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("artisan_diagnostic_input"),
                            )
                            if (acceptsUrgent) {
                                OutlinedTextField(
                                    value = urgentSurchargeInput,
                                    onValueChange = { raw -> urgentSurchargeInput = raw.filter { it.isDigit() } },
                                    label = { Text(s.urgentSurchargeLabel) },
                                    placeholder = { Text("Ex. 3000") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("artisan_urgent_fee_input"),
                                )
                            }

                            HorizontalDivider()
                            Text("${s.acceptedPaymentsLabel} *", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                BanguiReference.PAYMENT_METHODS.forEach { method ->
                                    val selected = method in acceptedPayments
                                    val accent = when (method) {
                                        "Orange Money" -> OrangeMoneyColor
                                        "Moov Money" -> MoovMoneyColor
                                        else -> SavannaGreen
                                    }
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            val updated = if (selected) acceptedPayments - method else (acceptedPayments + method)
                                            acceptedPaymentsCsv = BanguiReference.PAYMENT_METHODS.filter { it in updated }.joinToString("|")
                                            errorText = null
                                        },
                                        label = { Text(method, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = accent,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                }
                            }
                            if ("Orange Money" in acceptedPayments) {
                                OutlinedTextField(
                                    value = orangeMoneyNumber,
                                    onValueChange = { orangeMoneyNumber = it; errorText = null },
                                    label = { Text("${s.orangeMoneyLabel} *") },
                                    placeholder = { Text("+236 75 00 00 00") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("artisan_orange_money_input"),
                                )
                            }
                            if ("Moov Money" in acceptedPayments) {
                                OutlinedTextField(
                                    value = moovMoneyNumber,
                                    onValueChange = { moovMoneyNumber = it; errorText = null },
                                    label = { Text("${s.moovMoneyLabel} *") },
                                    placeholder = { Text("+236 72 00 00 00") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("artisan_moov_money_input"),
                                )
                            }
                        }

                        3 -> {
                            Text(
                                text = "4. Portfolio & soumission du dossier",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SavannaGreen,
                            )
                            Text(
                                text = "Photos de vos réalisations (3 maximum, recommandé pour rassurer vos clients).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            PortfolioPhotoGrid(
                                photoPaths = photoPaths,
                                trade = trade,
                                showRemove = true,
                                onRemove = { idx -> photoPaths = photoPaths.filterIndexed { i, _ -> i != idx } },
                            )
                            AddPhotoButton(
                                count = photoPaths.size,
                                maxCount = 3,
                                label = "Ajouter des photos",
                                onClick = {
                                    portfolioPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                            )

                            HorizontalDivider()
                            Text(s.summaryTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    SummaryLine("Nom", name)
                                    SummaryLine("Pièce", "$idDocumentType · $idDocumentNumber")
                                    SummaryLine("Métier", "$trade · $yearsExperience ans")
                                    SummaryLine("Zones", (listOf(quartier) + coveredQuartiers).filter { it.isNotBlank() }.distinct().joinToString(", "))
                                    SummaryLine("Horaires", "${workingDays.joinToString(", ")} · $workingHoursStart–$workingHoursEnd")
                                    SummaryLine("Tarif de base", formatFcfa(rateInput.toIntOrNull() ?: 0))
                                    SummaryLine("Paiements", acceptedPayments.joinToString(", "))
                                }
                            }
                        }
                    }

                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (currentStep > 0) {
                            OutlinedButton(
                                onClick = {
                                    errorText = null
                                    currentStep -= 1
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wizard_prev_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.previousStep)
                            }
                        }
                        if (currentStep < 3) {
                            Button(
                                onClick = {
                                    val err = validateStep(currentStep)
                                    if (err != null) {
                                        errorText = err
                                    } else {
                                        errorText = null
                                        val next = currentStep + 1
                                        if (next > maxVisitedStep) maxVisitedStep = next
                                        currentStep = next
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SavannaGreen, contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wizard_next_button"),
                            ) {
                                Text(s.nextStep)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        } else {
                            Button(
                                onClick = {
                                    val err = validateStep(0) ?: validateStep(1) ?: validateStep(2)
                                    if (err != null) {
                                        errorText = err
                                    } else {
                                        errorText = null
                                        onSave(
                                            ArtisanProfileInput(
                                                name = name,
                                                phone = phone,
                                                birthYear = birthYearInput.toIntOrNull(),
                                                workshopAddress = workshopAddress,
                                                idDocumentType = idDocumentType,
                                                idDocumentNumber = idDocumentNumber,
                                                idDocumentPhotoPath = idDocumentPhotoPath,
                                                trade = trade,
                                                yearsExperience = yearsExperience,
                                                specialties = specialties,
                                                quartier = quartier,
                                                coveredQuartiers = (listOf(quartier) + coveredQuartiers).distinct(),
                                                bio = bio,
                                                workingDays = workingDays,
                                                workingHoursStart = workingHoursStart,
                                                workingHoursEnd = workingHoursEnd,
                                                acceptsUrgent = acceptsUrgent,
                                                baseRateFcfa = rateInput.toIntOrNull() ?: 0,
                                                diagnosticFeeFcfa = diagnosticInput.toIntOrNull() ?: 0,
                                                urgentSurchargeFcfa = if (acceptsUrgent) urgentSurchargeInput.toIntOrNull() ?: 0 else 0,
                                                acceptedPaymentMethods = acceptedPayments,
                                                orangeMoneyNumber = orangeMoneyNumber,
                                                moovMoneyNumber = moovMoneyNumber,
                                                photoPaths = photoPaths,
                                            )
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SavannaGreen, contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(52.dp)
                                    .testTag("save_artisan_profile_button"),
                            ) {
                                Text(if (existing != null) s.save else s.submitDossier)
                            }
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
        ) {
            ThemeModeSelector(
                current = themeMode,
                onSelect = onSelectTheme,
                modifier = Modifier.padding(16.dp),
            )
        }

        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("artisan_logout_button"),
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(s.logout)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun WizardStepperBar(
    labels: List<String>,
    currentStep: Int,
    maxVisitedStep: Int,
    onSelectStep: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { idx, label ->
            val isCurrent = idx == currentStep
            val isDone = idx < currentStep || (idx <= maxVisitedStep && idx != currentStep)
            val reachable = idx <= maxVisitedStep
            val bg = when {
                isCurrent -> SavannaGreen
                isDone -> SavannaGreen.copy(alpha = 0.2f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val fg = when {
                isCurrent -> Color.White
                isDone -> SavannaGreen
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = reachable) { onSelectStep(idx) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(bg, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (idx < currentStep) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = SavannaGreen, modifier = Modifier.size(16.dp))
                    } else {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = fg,
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = if (isCurrent) SavannaGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value.ifBlank { "—" },
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
