package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.ArtisanEntity
import com.example.ui.LocalAppStrings
import com.example.ui.theme.OubanguiBlue
import com.example.ui.theme.SavannaGreen
import com.example.util.ContactHelper
import java.io.File

/**
 * Zero-permission direct contact action bar (Call, SMS, WhatsApp, Share).
 */
@Composable
fun QuickContactBar(
    artisan: ArtisanEntity,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val greeting = "Bonjour ${artisan.name}, je vous contacte via Bangui Pro’xy pour un service de ${artisan.trade}."

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ContactActionButton(
            icon = Icons.Rounded.Call,
            label = s.callAction,
            tint = OubanguiBlue,
            enabled = artisan.phone.isNotBlank(),
            onClick = {
                if (!ContactHelper.dial(context, artisan.phone)) {
                    onFeedback("Impossible d’ouvrir le composeur téléphonique.")
                }
            },
            testTag = "contact_call_button",
            modifier = Modifier.weight(1f),
        )
        ContactActionButton(
            icon = Icons.Rounded.Sms,
            label = s.smsAction,
            tint = Color(0xFFD98A00),
            enabled = artisan.phone.isNotBlank(),
            onClick = {
                if (!ContactHelper.sendSms(context, artisan.phone, greeting)) {
                    onFeedback("Impossible d’ouvrir l’application SMS.")
                }
            },
            testTag = "contact_sms_button",
            modifier = Modifier.weight(1f),
        )
        ContactActionButton(
            icon = Icons.Rounded.Chat,
            label = s.whatsappAction,
            tint = SavannaGreen,
            enabled = artisan.phone.isNotBlank(),
            onClick = {
                if (!ContactHelper.openWhatsApp(context, artisan.phone, greeting)) {
                    onFeedback("WhatsApp non disponible sur cet appareil.")
                }
            },
            testTag = "contact_whatsapp_button",
            modifier = Modifier.weight(1f),
        )
        ContactActionButton(
            icon = Icons.Rounded.Share,
            label = s.shareProfile,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            enabled = true,
            onClick = {
                if (!ContactHelper.shareArtisan(context, artisan)) {
                    onFeedback("Partage indisponible.")
                }
            },
            testTag = "contact_share_button",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ContactActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = if (enabled) 0.11f else 0.05f),
        border = BorderStroke(1.dp, tint.copy(alpha = if (enabled) 0.28f else 0.10f)),
        modifier = modifier
            .height(60.dp)
            .testTag(testTag),
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint.copy(alpha = if (enabled) 1f else 0.4f),
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (enabled) tint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                maxLines = 1,
            )
        }
    }
}

/**
 * Before / After mission photo gallery with fullscreen zoom viewer and zero-permission Photo Picker.
 */
@Composable
fun BeforeAfterGallery(
    beforePaths: List<String>,
    afterPaths: List<String>,
    canAddAfterPhotos: Boolean,
    onAddAfterPhotos: ((List<Uri>) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    var viewerPath by remember { mutableStateOf<Pair<String, String>?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3),
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAddAfterPhotos?.invoke(uris)
        }
    }

    viewerPath?.let { (label, path) ->
        Dialog(
            onDismissRequest = { viewerPath = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f)),
            ) {
                AsyncImage(
                    model = File(path),
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    IconButton(onClick = { viewerPath = null }) {
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f), modifier = Modifier.size(38.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Close, contentDescription = "Fermer", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    if (beforePaths.isEmpty() && afterPaths.isEmpty() && !canAddAfterPhotos) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (beforePaths.isNotEmpty()) {
            PhotoStripSection(
                label = s.beforePhotosLabel,
                badgeColor = OubanguiBlue,
                paths = beforePaths,
                onTapPhoto = { viewerPath = s.beforePhotosLabel to it },
            )
        }

        if (afterPaths.isNotEmpty() || canAddAfterPhotos) {
            if (afterPaths.isNotEmpty()) {
                PhotoStripSection(
                    label = s.afterPhotosLabel,
                    badgeColor = SavannaGreen,
                    paths = afterPaths,
                    onTapPhoto = { viewerPath = s.afterPhotosLabel to it },
                )
            } else {
                Text(
                    text = s.noAfterPhotosYet,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (canAddAfterPhotos && afterPaths.size < 3 && onAddAfterPhotos != null) {
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_after_photos_button"),
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("  ${s.addAfterPhotos} (${afterPaths.size}/3)")
                }
            }
        }
    }
}

@Composable
private fun PhotoStripSection(
    label: String,
    badgeColor: Color,
    paths: List<String>,
    onTapPhoto: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = badgeColor.copy(alpha = 0.12f),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = badgeColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            paths.take(3).forEachIndexed { idx, path ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onTapPhoto(path) }
                        .testTag("gallery_photo_$idx"),
                ) {
                    AsyncImage(
                        model = File(path),
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            repeat((3 - paths.size).coerceAtLeast(0)) {
                Box(modifier = Modifier.weight(1f))
            }
        }
    }
}
