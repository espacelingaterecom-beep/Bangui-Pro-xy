package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.UserRole
import com.example.ui.LocalAppStrings
import com.example.ui.components.BanguiPinLogo
import com.example.ui.components.CarFlagBar
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.SimulationChip
import com.example.ui.theme.SavannaGreen

@Composable
fun PortalScreen(
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onChooseClient: () -> Unit,
    onChooseArtisan: () -> Unit,
    onLogoTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.50f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            )
            .safeDrawingPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 620.dp
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = if (isWide) 720.dp else 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    SimulationChip(text = s.demoOffline)
                    LanguageToggleChip(current = language, onSelect = onSelectLanguage)
                }

                Spacer(Modifier.height(28.dp))

                BanguiPinLogo(
                    width = 92.dp,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onLogoTap,
                        )
                        .testTag("portal_logo"),
                )
                Spacer(Modifier.height(14.dp))

                Text(
                    text = s.appTitle,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = s.tagline,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                CarFlagBar(barWidth = 140.dp, barHeight = 8.dp)

                Spacer(Modifier.height(28.dp))

                Text(
                    text = s.portalChooseSpace,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        PortalEntryCard(
                            title = s.portalClientTitle,
                            subtitle = s.portalClientSubtitle,
                            icon = Icons.Rounded.PersonSearch,
                            accentColor = MaterialTheme.colorScheme.primary,
                            containerTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                            onClick = onChooseClient,
                            testTag = "portal_client_card",
                            modifier = Modifier.weight(1f),
                        )
                        PortalEntryCard(
                            title = s.portalArtisanTitle,
                            subtitle = s.portalArtisanSubtitle,
                            icon = Icons.Rounded.Handyman,
                            accentColor = SavannaGreen,
                            containerTint = SavannaGreen.copy(alpha = 0.12f),
                            onClick = onChooseArtisan,
                            testTag = "portal_artisan_card",
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        PortalEntryCard(
                            title = s.portalClientTitle,
                            subtitle = s.portalClientSubtitle,
                            icon = Icons.Rounded.PersonSearch,
                            accentColor = MaterialTheme.colorScheme.primary,
                            containerTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                            onClick = onChooseClient,
                            testTag = "portal_client_card",
                            modifier = Modifier.fillMaxWidth(),
                        )
                        PortalEntryCard(
                            title = s.portalArtisanTitle,
                            subtitle = s.portalArtisanSubtitle,
                            icon = Icons.Rounded.Handyman,
                            accentColor = SavannaGreen,
                            containerTint = SavannaGreen.copy(alpha = 0.12f),
                            onClick = onChooseArtisan,
                            testTag = "portal_artisan_card",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = s.portalSwitchHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }

                if (language == AppLanguage.SANGO) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = s.sangoNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun PortalEntryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    containerTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(containerTint)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor,
                modifier = Modifier.size(54.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = accentColor,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun RoleLoginScreen(
    targetRole: UserRole,
    language: AppLanguage,
    isOtpSent: Boolean,
    pendingPhoneDigits: String,
    onSelectLanguage: (AppLanguage) -> Unit,
    onRequestOtp: (String) -> Unit,
    onVerifyOtp: (UserRole) -> Unit,
    onResetOtp: () -> Unit,
    onBackToPortal: () -> Unit,
    onLogoTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackToPortal)
    val s = LocalAppStrings.current
    val isArtisan = targetRole == UserRole.ARTISAN
    val accentColor = if (isArtisan) SavannaGreen else MaterialTheme.colorScheme.primary
    val loginTitle = if (isArtisan) s.artisanLoginTitle else s.clientLoginTitle
    val spaceBadgeLabel = if (isArtisan) s.portalArtisanTitle else s.portalClientTitle
    val spaceIcon = if (isArtisan) Icons.Rounded.Handyman else Icons.Rounded.PersonSearch
    val enterLabel = if (isArtisan) s.enterArtisan else s.enterClient

    var phoneInput by rememberSaveable(targetRole) { mutableStateOf(pendingPhoneDigits) }
    var otpInput by rememberSaveable(targetRole) { mutableStateOf("") }
    var errorText by rememberSaveable(targetRole) { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.18f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            )
            .safeDrawingPadding()
            .imePadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToPortal,
                        modifier = Modifier.testTag("back_to_portal_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.backToPortal,
                            tint = accentColor,
                        )
                    }
                    SimulationChip(text = s.smsSimulation)
                }
                LanguageToggleChip(current = language, onSelect = onSelectLanguage)
            }

            Spacer(Modifier.height(18.dp))

            BanguiPinLogo(
                width = 76.dp,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onLogoTap,
                    )
                    .testTag("login_logo"),
            )
            Spacer(Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(99.dp),
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = spaceIcon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = spaceBadgeLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = loginTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isArtisan) s.portalArtisanSubtitle else s.portalClientSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
            ) {
                AnimatedContent(
                    targetState = isOtpSent,
                    label = "role_login_step",
                ) { sent ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (!sent) {
                            Text(s.phoneLabel, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = s.phoneHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.height(56.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                    ) {
                                        Text(
                                            text = "🇨🇫 +236",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { raw ->
                                        phoneInput = raw.filter { it.isDigit() }.take(8)
                                        errorText = null
                                    },
                                    placeholder = { Text("70 00 00 00") },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("phone_input"),
                                )
                            }
                            if (errorText != null) {
                                Text(
                                    text = errorText!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Button(
                                onClick = {
                                    val digits = phoneInput.filter { it.isDigit() }
                                    if (digits.length == 8) {
                                        errorText = null
                                        otpInput = ""
                                        onRequestOtp(digits)
                                    } else {
                                        errorText = "Entrez les 8 chiffres de votre numéro."
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("request_otp_button"),
                            ) {
                                Text(s.requestCode)
                            }
                        } else {
                            Text(s.otpLabel, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "+236 ${pendingPhoneDigits.chunked(2).joinToString(" ")} — 4 chiffres au choix.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { raw ->
                                    otpInput = raw.filter { it.isDigit() }.take(4)
                                    errorText = null
                                },
                                placeholder = { Text("• • • •") },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_input"),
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
                                    if (otpInput.length == 4) {
                                        errorText = null
                                        onVerifyOtp(targetRole)
                                    } else {
                                        errorText = "Entrez 4 chiffres."
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag(if (isArtisan) "enter_artisan_button" else "enter_client_button"),
                            ) {
                                Text(enterLabel)
                            }
                            TextButton(
                                onClick = {
                                    errorText = null
                                    onResetOtp()
                                },
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .testTag("change_phone_button"),
                            ) {
                                Text(s.changePhone)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            TextButton(
                onClick = onBackToPortal,
                modifier = Modifier.testTag("switch_portal_text_button"),
            ) {
                Text(s.backToPortal, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
