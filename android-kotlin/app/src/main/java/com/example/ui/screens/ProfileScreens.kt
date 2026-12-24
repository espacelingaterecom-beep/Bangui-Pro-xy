package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.BanguiReference
import com.example.data.SessionEntity
import com.example.data.ThemeMode
import com.example.ui.LocalAppStrings
import com.example.ui.components.BanguiDropdownField
import com.example.ui.components.ThemeModeSelector
import com.example.ui.components.TradeCatalogPickerField

@Composable
fun ClientSignupScreen(
    session: SessionEntity,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onSelectTheme: (ThemeMode) -> Unit = {},
    onSave: (name: String, quartier: String, repere: String, frequentNeed: String) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    val isEditing = session.clientName.isNotBlank() && session.clientQuartier.isNotBlank()
    if (isEditing) {
        androidx.activity.compose.BackHandler(onBack = onBack)
    }

    var name by rememberSaveable(session.clientName) { mutableStateOf(session.clientName) }
    var quartier by rememberSaveable(session.clientQuartier) { mutableStateOf(session.clientQuartier) }
    var repere by rememberSaveable(session.clientRepere) { mutableStateOf(session.clientRepere) }
    var frequentNeed by rememberSaveable(session.clientFrequentNeed) { mutableStateOf(session.clientFrequentNeed) }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (isEditing) s.myProfileTitle else s.createAccountTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = s.profileSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (session.phone.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = "Numéro connecté : ${session.phone}",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                    value = name,
                    onValueChange = {
                        name = it
                        errorText = null
                    },
                    label = { Text("Votre nom") },
                    placeholder = { Text("Ex. Mireille Mbata") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("client_name_input"),
                )

                BanguiDropdownField(
                    label = "Quartier",
                    value = quartier,
                    options = BanguiReference.QUARTIERS.map { it.name },
                    placeholder = "Choisissez votre quartier",
                    onSelect = {
                        quartier = it
                        errorText = null
                    },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                    testTag = "client_quartier_dropdown",
                )

                OutlinedTextField(
                    value = repere,
                    onValueChange = { repere = it },
                    label = { Text("Repère (facultatif)") },
                    placeholder = { Text("Ex. près du marché") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("client_repere_input"),
                )

                TradeCatalogPickerField(
                    label = "Besoin le plus fréquent (facultatif)",
                    value = frequentNeed,
                    placeholder = "Aucun filtre par défaut",
                    includeAllOption = true,
                    allOptionLabel = "Tous les métiers & services",
                    onSelect = { frequentNeed = it },
                    testTag = "client_need_dropdown",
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
                        if (name.trim().isBlank() || quartier.isBlank()) {
                            errorText = "Indiquez votre nom et votre quartier."
                        } else {
                            errorText = null
                            onSave(name, quartier, repere, frequentNeed)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_client_profile_button"),
                ) {
                    Text(s.save)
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

        Spacer(Modifier.height(4.dp))
        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("logout_button"),
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(s.logout)
        }
    }
}
