package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BanguiReference
import com.example.data.ChatMessageEntity
import com.example.data.MessageType
import com.example.data.MissionEntity
import com.example.data.OfferState
import com.example.data.UserRole
import com.example.ui.components.ArtisanAvatar
import com.example.ui.components.MissionStatusChip
import com.example.ui.components.formatFcfa
import com.example.ui.theme.SavannaGreen
import java.io.File

@Composable
fun InboxScreen(
    role: UserRole,
    missions: List<MissionEntity>,
    lastMessageFor: (String) -> ChatMessageEntity?,
    unreadCountFor: (String) -> Int,
    onOpenConversation: (MissionEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "title") {
            Text(
                text = "Messages",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        if (missions.isEmpty()) {
            item(key = "empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp),
                        )
                        Text("Aucune conversation", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Elle s’ouvre automatiquement dès qu’une demande de mission est créée.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(missions, key = { it.id }) { mission ->
                val last = lastMessageFor(mission.id)
                val unread = unreadCountFor(mission.id)
                val title = if (role == UserRole.CLIENT) mission.artisanName else mission.clientName
                val preview = when {
                    last == null -> "Aucun message · ${mission.description}"
                    last.type == MessageType.IMAGE -> "Photo envoyée"
                    last.type == MessageType.OFFER -> "Proposition : ${formatFcfa(last.offerAmountFcfa ?: 0)}"
                    else -> last.content
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenConversation(mission) }
                        .testTag("inbox_item_${mission.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ArtisanAvatar(name = title, trade = mission.artisanTrade, size = 48.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (last != null) {
                                    Text(
                                        text = last.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = preview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (unread > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (unread > 0) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (unread > 0) {
                                    Spacer(Modifier.size(8.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    ) {
                                        Text(
                                            text = unread.toString(),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatScreen(
    role: UserRole,
    mission: MissionEntity,
    messages: List<ChatMessageEntity>,
    onSendText: (String) -> Unit,
    onSendPhotoUri: (Uri) -> Unit,
    onSendPriceOffer: (Int) -> Unit,
    onRespondToOffer: (messageId: String, accept: Boolean, amountFcfa: Int) -> Unit,
    onMarkRead: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(messages.size) {
        onMarkRead()
    }

    var input by rememberSaveable { mutableStateOf("") }
    var showOfferDialog by remember { mutableStateOf(false) }
    var offerInput by rememberSaveable { mutableStateOf(mission.effectivePriceFcfa.toString()) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onSendPhotoUri(uri)
        }
    }

    if (showOfferDialog) {
        AlertDialog(
            onDismissRequest = { showOfferDialog = false },
            title = { Text("Proposer un prix") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Le client pourra accepter ou refuser directement dans la conversation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = offerInput,
                        onValueChange = { raw -> offerInput = raw.filter { it.isDigit() } },
                        label = { Text("Montant en FCFA") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("offer_amount_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = offerInput.toIntOrNull() ?: 0
                        if (amount > 0) {
                            onSendPriceOffer(amount)
                            showOfferDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_offer_button"),
                ) {
                    Text("Envoyer l’offre")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOfferDialog = false }) {
                    Text("Annuler")
                }
            },
        )
    }

    val counterpartName = if (role == UserRole.CLIENT) mission.artisanName else mission.clientName
    val quickReplies = if (role == UserRole.CLIENT) {
        BanguiReference.CLIENT_QUICK_REPLIES
    } else {
        BanguiReference.ARTISAN_QUICK_REPLIES
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        // Chat Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
                }
                ArtisanAvatar(name = counterpartName, trade = mission.artisanTrade, size = 40.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = counterpartName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = mission.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                MissionStatusChip(status = mission.status)
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (messages.isEmpty()) {
                item(key = "empty_chat") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Aucun message. Écrivez le premier.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            items(messages, key = { it.id }) { msg ->
                val isMe = msg.senderRole == role.key
                MessageBubble(
                    message = msg,
                    isMe = isMe,
                    viewerRole = role,
                    onAcceptOffer = {
                        onRespondToOffer(msg.id, true, msg.offerAmountFcfa ?: 0)
                    },
                    onRefuseOffer = {
                        onRespondToOffer(msg.id, false, msg.offerAmountFcfa ?: 0)
                    },
                )
            }
        }

        // Quick Replies Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            quickReplies.forEach { reply ->
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.clickable { onSendText(reply) },
                ) {
                    Text(
                        text = reply,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // Artisan Price Offer shortcut
        if (role == UserRole.ARTISAN) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
            ) {
                OutlinedButton(
                    onClick = { showOfferDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_offer_dialog_button"),
                ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Proposer un prix en FCFA")
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        // Composer bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier.testTag("chat_photo_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = "Envoyer une photo",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Votre message") },
                    singleLine = true,
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input"),
                )
                IconButton(
                    onClick = {
                        if (input.trim().isNotEmpty()) {
                            onSendText(input)
                            input = ""
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .testTag("chat_send_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Envoyer",
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessageEntity,
    isMe: Boolean,
    viewerRole: UserRole,
    onAcceptOffer: () -> Unit,
    onRefuseOffer: () -> Unit,
) {
    val bgColor = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fgColor = if (isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val alignment = if (isMe) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 290.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMe) 16.dp else 4.dp,
                bottomEnd = if (isMe) 4.dp else 16.dp,
            ),
            color = bgColor,
            tonalElevation = if (isMe) 0.dp else 1.dp,
            border = if (isMe) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                when (message.type) {
                    MessageType.TEXT -> {
                        Text(
                            text = message.content,
                            color = fgColor,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    MessageType.IMAGE -> {
                        AsyncImage(
                            model = File(message.content),
                            contentDescription = "Photo envoyée",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                    }

                    MessageType.OFFER -> {
                        val amount = message.offerAmountFcfa ?: 0
                        val state = message.offerState ?: OfferState.PENDING
                        Text(
                            text = "Proposition de prix : ${formatFcfa(amount)}",
                            color = fgColor,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = state.label,
                            color = if (state == OfferState.ACCEPTED && !isMe) SavannaGreen else fgColor.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (state == OfferState.PENDING && viewerRole == UserRole.CLIENT) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = onAcceptOffer,
                                    colors = ButtonDefaults.buttonColors(containerColor = SavannaGreen),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp).testTag("accept_offer_button"),
                                ) {
                                    Text("Accepter")
                                }
                                OutlinedButton(
                                    onClick = onRefuseOffer,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp).testTag("refuse_offer_button"),
                                ) {
                                    Text("Refuser")
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = message.timeLabel,
                        color = fgColor.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelSmall,
                    )
                    if (isMe) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = if (message.isRead) "Lu" else "Envoyé",
                            tint = if (message.isRead) Color(0xFFFFCB00) else fgColor.copy(alpha = 0.65f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}
