@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ArtisanEntity
import com.example.data.NeedPostEntity
import com.example.data.ReviewEntity
import org.json.JSONArray

typealias PhotoCopier = (Uri, (String?) -> Unit) -> Unit

// Stockage local, en attendant la base de données en ligne.
private fun prefs(c: Context) = c.getSharedPreferences("social", Context.MODE_PRIVATE)
private fun readList(c: Context, key: String): List<String> {
    val a = JSONArray(prefs(c).getString(key, "[]"))
    return List(a.length()) { a.getString(it) }
}
private fun writeList(c: Context, key: String, list: List<String>) =
    prefs(c).edit().putString(key, JSONArray(list).toString()).apply()

private data class FeedItem(val id: String, val author: String, val subtitle: String, val text: String, val artisan: ArtisanEntity? = null, val photo: String = "")

private fun rating(reviews: List<ReviewEntity>, id: String): String {
    val notes = reviews.filter { it.artisanId == id && !it.isHidden }
    return if (notes.isEmpty()) "Pas encore noté"
    else "★ %.1f (%d avis)".format(notes.map { it.rating }.average(), notes.size)
}

private fun wallPosts(c: Context) = readList(c, "posts").map { JSONArray(it) }.map {
    FeedItem(it.getString(0), it.getString(2), "Publication", it.getString(3), photo = it.optString(4)) to it.getString(1)
}

@Composable
private fun Composer(key: String, name: String, onCopyPhoto: PhotoCopier, onPosted: () -> Unit) {
    val c = LocalContext.current
    var draft by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) onCopyPhoto(uri) { photo = it ?: "" }
    }
    Column(Modifier.padding(horizontal = 4.dp)) {
        OutlinedTextField(draft, { draft = it }, Modifier.fillMaxWidth(), label = { Text("Quoi de neuf ?") })
        if (photo.isNotEmpty()) AsyncImage(photo, null, Modifier.fillMaxWidth().height(140.dp), contentScale = ContentScale.Crop)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }) { Text("Photo") }
            Button(enabled = draft.isNotBlank() || photo.isNotEmpty(), onClick = {
                val post = JSONArray(listOf("post:${System.currentTimeMillis()}", key, name, draft.trim(), photo)).toString()
                writeList(c, "posts", listOf(post) + readList(c, "posts"))
                draft = ""
                photo = ""
                onPosted()
            }) { Text("Publier") }
        }
    }
}

@Composable
fun TwoTabs(first: String, second: String, a: @Composable () -> Unit, b: @Composable () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = tab) {
            listOf(first, second).forEachIndexed { i, label ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label) })
            }
        }
        Box(Modifier.weight(1f)) { if (tab == 0) a() else b() }
    }
}

@Composable
private fun Avatar(key: String, name: String, size: Int = 44) {
    val photo = prefs(LocalContext.current).getString("avatar:$key", null)
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (photo == null) Text(name.take(1).uppercase())
        else AsyncImage(photo, name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

@Composable
fun ProfilePage(
    key: String,
    name: String,
    onCopyPhoto: PhotoCopier? = null,
    reviews: List<ReviewEntity> = emptyList(),
    viewerKey: String = key,
    viewerName: String = name,
) {
    val c = LocalContext.current
    val isArtisan = key.startsWith("artisan:")
    val artisanId = key.removePrefix("artisan:")
    var followers by remember(key) { mutableStateOf(readList(c, "followers:$key")) }
    var wallVersion by remember { mutableIntStateOf(0) }
    val wall = remember(key, wallVersion) { wallPosts(c).filter { it.second == key }.map { it.first } }
    var version by remember(key) { mutableIntStateOf(0) }
    var target by remember { mutableStateOf("avatar") }
    var bio by remember(key) { mutableStateOf(prefs(c).getString("bio:$key", "") ?: "") }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) onCopyPhoto?.invoke(uri) { path ->
            if (path != null) {
                prefs(c).edit().putString("$target:$key", path).apply()
                version++
            }
        }
    }
    fun pick(what: String) {
        target = what
        picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
    }
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            key(version) {
                Box(Modifier.fillMaxWidth().height(150.dp).background(MaterialTheme.colorScheme.secondaryContainer)) {
                    prefs(c).getString("cover:$key", null)?.let {
                        AsyncImage(it, "Couverture", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                }
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Avatar(key, name, 88)
                    Text(name, style = MaterialTheme.typography.headlineSmall)
                    if (onCopyPhoto == null) Text(bio)
                    if (isArtisan) {
                        Text("${followers.size} abonné(s) · ${wall.size} publication(s)")
                        Text(rating(reviews, artisanId))
                        if (viewerKey != key) Button(onClick = {
                            followers = if (viewerKey in followers) followers - viewerKey else followers + viewerKey
                            writeList(c, "followers:$key", followers)
                        }) { Text(if (viewerKey in followers) "Abonné ✓" else "S’abonner") }
                    }
                }
            }
        }
        if (onCopyPhoto != null) item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { pick("avatar") }) { Text("Changer la photo de profil") }
                OutlinedButton(onClick = { pick("cover") }) { Text("Changer la couverture") }
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(200); prefs(c).edit().putString("bio:$key", bio).apply() },
                    label = { Text("Petite bio") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (isArtisan) {
            if (onCopyPhoto != null) item { Composer(key, name, onCopyPhoto) { wallVersion++ } }
            items(wall, key = { it.id }) { FeedCard(it, key, viewerName, null) }
            items(reviews.filter { it.artisanId == artisanId && !it.isHidden }, key = { "avis:${it.id}" }) {
                Text("${"★".repeat(it.rating)} ${it.authorName} : ${it.comment}", Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
            }
        }
    }
}

@Composable
fun CommunityFeed(
    myKey: String,
    myName: String,
    artisans: List<ArtisanEntity>,
    needs: List<NeedPostEntity>,
    onOpenArtisan: ((String) -> Unit)? = null,
    reviews: List<ReviewEntity> = emptyList(),
    onCopyPhoto: PhotoCopier? = null,
) {
    val c = LocalContext.current
    var version by remember { mutableIntStateOf(0) }
    val own = remember(version) { wallPosts(c).filter { it.second.startsWith("artisan:") } }
    val keys = own.associate { it.first.id to it.second }
    val items = own.map { it.first } +
        needs.map { FeedItem(it.id, it.authorName, "Recherche : ${it.trade}", "${it.title}\n${it.description}") } +
        artisans.map { FeedItem("artisan:${it.id}", it.name, "${it.trade} · ${it.quartier} · ${rating(reviews, it.id)}", prefs(c).getString("bio:artisan:${it.id}", null) ?: "Disponible pour vos travaux.", it) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (onCopyPhoto != null) item { Composer(myKey, myName, onCopyPhoto) { version++ } }
        items(items, key = { it.id }) { item ->
            FeedCard(item, keys[item.id] ?: item.id, myName, onOpenArtisan)
        }
    }
}

@Composable
private fun FeedCard(item: FeedItem, authorKey: String, myName: String, onOpenArtisan: ((String) -> Unit)?) {
    val c = LocalContext.current
    var comments by remember { mutableStateOf(readList(c, "c:${item.id}")) }
    var liked by remember { mutableStateOf(prefs(c).getBoolean("like:${item.id}", false)) }
    var open by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val artisan = item.artisan
            Row(
                Modifier.fillMaxWidth().clickable(enabled = artisan != null && onOpenArtisan != null) { onOpenArtisan?.invoke(artisan!!.id) },
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(authorKey, item.author)
                Column {
                    Text(item.author, style = MaterialTheme.typography.titleMedium)
                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (artisan != null) prefs(c).getString("cover:${item.id}", null)?.let {
                AsyncImage(it, null, Modifier.fillMaxWidth().height(140.dp), contentScale = ContentScale.Crop)
            }
            if (item.photo.isNotEmpty()) AsyncImage(item.photo, null, Modifier.fillMaxWidth().height(220.dp), contentScale = ContentScale.Crop)
            Text(item.text)
            Row {
                TextButton(onClick = { liked = !liked; prefs(c).edit().putBoolean("like:${item.id}", liked).apply() }) {
                    Text(if (liked) "♥ Aimé" else "♡ J’aime")
                }
                TextButton(onClick = { open = !open }) { Text("Commenter (${comments.size})") }
            }
            if (open) {
                comments.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
                OutlinedTextField(text, { text = it }, Modifier.fillMaxWidth(), label = { Text("Votre commentaire") })
                TextButton(enabled = text.isNotBlank(), onClick = {
                    comments = comments + "$myName : ${text.trim()}"
                    writeList(c, "c:${item.id}", comments)
                    text = ""
                }) { Text("Envoyer") }
            }
        }
    }
}
