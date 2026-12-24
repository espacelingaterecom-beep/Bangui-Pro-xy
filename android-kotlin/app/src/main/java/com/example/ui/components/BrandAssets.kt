package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Carpenter
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.LocalCarWash
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SolarPower
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BanguiReference
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.FlagRed
import com.example.ui.theme.OubanguiBlue
import com.example.ui.theme.SavannaGreen
import java.text.NumberFormat
import java.util.Locale

/**
 * Formats integer amounts in Central African CFA francs using French spacing.
 */
fun formatFcfa(amount: Int): String {
    val nf = NumberFormat.getIntegerInstance(Locale.FRANCE)
    return "${nf.format(amount).replace('\u00A0', ' ')} FCFA"
}

/**
 * Returns initials from a full name (e.g., "Jean-Paul Yangou" -> "JY").
 */
fun initialsOf(name: String): String {
    val parts = name.trim().split(" ", "-").filter { it.isNotBlank() }
    if (parts.isEmpty()) return "BP"
    if (parts.size == 1) return parts[0].take(2).uppercase(Locale.FRANCE)
    return "${parts.first().first()}${parts.last().first()}".uppercase(Locale.FRANCE)
}

/**
 * Maps each service sector key to a representative Material icon.
 */
fun sectorIcon(sectorKey: String): ImageVector = when (sectorKey) {
    "btp" -> Icons.Rounded.Handyman
    "auto" -> Icons.Rounded.DirectionsCar
    "tech" -> Icons.Rounded.SolarPower
    "food" -> Icons.Rounded.Restaurant
    "events" -> Icons.Rounded.Celebration
    "home" -> Icons.Rounded.CleaningServices
    "beauty" -> Icons.Rounded.ContentCut
    "edu" -> Icons.Rounded.School
    "care" -> Icons.Rounded.MedicalServices
    "pro" -> Icons.Rounded.AccountBalance
    else -> Icons.Rounded.Build
}

/**
 * Maps each Bangui artisan trade or service to a crisp Material vector icon.
 */
fun tradeIcon(trade: String): ImageVector = when (trade) {
    // Flagship & BTP
    "Plombier", "Plomberie", "Foreur / Puisatier" -> Icons.Rounded.Plumbing
    "Électricienne", "Électricien", "Électricité" -> Icons.Rounded.ElectricBolt
    "Maçon", "Maçonnerie", "Carreleur", "Terrassier", "Plâtrier / Staffeur", "Étancheur" -> Icons.Rounded.Handyman
    "Peintre en bâtiment", "Peintre auto" -> Icons.Rounded.FormatPaint
    "Menuisier bois", "Charpentier / Couvreur" -> Icons.Rounded.Carpenter
    "Menuisier alu & vitrier", "Soudeur / Ferronnier", "Chaudronnier", "Constructeur métallique" -> Icons.Rounded.Build
    // Auto & Transport
    "Mécanicien", "Mécanique", "Électricien auto", "Tôlier / Carrossier", "Vulcanisateur / Pneus", "Chauffeur privé", "Dépanneur / Remorqueur" -> Icons.Rounded.DirectionsCar
    "Mécanicien moto" -> Icons.Rounded.TwoWheeler
    "Laveur auto" -> Icons.Rounded.LocalCarWash
    "Livreur / Coursier", "Déménageur", "Transporteur / Fret" -> Icons.Rounded.LocalShipping
    // Énergie, Froid & Tech
    "Climaticien", "Frigoriste" -> Icons.Rounded.AcUnit
    "Installateur solaire", "Technicien groupe électrogène" -> Icons.Rounded.SolarPower
    "Réparateur téléphones" -> Icons.Rounded.Smartphone
    "Technicien informatique", "Technicien réseau / Wi-Fi" -> Icons.Rounded.Computer
    "Réparateur TV & électroménager", "Antenniste / Parabole" -> Icons.Rounded.Tv
    "Installateur caméra / alarme" -> Icons.Rounded.Security
    "Développeur web & mobile" -> Icons.Rounded.Code
    "Graphiste / Designer" -> Icons.Rounded.Brush
    // Cuisine & Traiteur
    "Service traiteur", "Cuisinier à domicile", "Grillardin / Barbecue", "Serveur événementiel", "Boucher / Charcutier" -> Icons.Rounded.Restaurant
    "Pâtissier / Cake designer", "Boulanger" -> Icons.Rounded.Cake
    "Barman / Cocktails", "Préparatrice jus & cocktails" -> Icons.Rounded.LocalBar
    // Événementiel & Média
    "Photographe" -> Icons.Rounded.CameraAlt
    "Vidéaste / Cadreur" -> Icons.Rounded.Videocam
    "DJ / Sonorisation", "Musicien / Groupe live" -> Icons.Rounded.MusicNote
    "Décorateur événementiel", "Organisateur de mariage", "Animateur / MC", "Location chaises & bâches", "Fleuriste" -> Icons.Rounded.Celebration
    "Imprimeur / Sérigraphe" -> Icons.Rounded.Print
    // Maison, Ménage & Jardin
    "Aide-ménagère", "Agent d’entretien bureaux", "Désinsectiseur / Dératiseur", "Nettoyeur citernes & piscines" -> Icons.Rounded.CleaningServices
    "Blanchisseur / Repasseur" -> Icons.Rounded.LocalLaundryService
    "Jardinier / Paysagiste" -> Icons.Rounded.Yard
    "Gardien / Agent de sécurité" -> Icons.Rounded.Security
    "Serrurier", "Installateur moustiquaires" -> Icons.Rounded.Lock
    "Tapissier / Décorateur intérieur" -> Icons.Rounded.Chair
    // Beauté, Mode & Bien-être
    "Coiffeuse", "Coiffeur", "Coiffure", "Barbier" -> Icons.Rounded.ContentCut
    "Maquilleuse / Esthéticienne", "Prothésiste ongulaire", "Masseur / Bien-être" -> Icons.Rounded.Spa
    "Couturier / Tailleur", "Styliste / Modéliste", "Brodeur", "Cordonnier / Maroquinier" -> Icons.Rounded.Checkroom
    // Éducation & Coaching
    "Répétiteur / Cours particuliers", "Professeur de langues", "Formateur informatique", "Formateur artisanal" -> Icons.Rounded.School
    "Coach sportif / Fitness" -> Icons.Rounded.FitnessCenter
    "Moniteur d’auto-école" -> Icons.Rounded.DirectionsCar
    "Professeur de musique" -> Icons.Rounded.MusicNote
    // Famille, Santé & Animaux
    "Nounou / Garde d’enfants" -> Icons.Rounded.ChildCare
    "Auxiliaire de vie", "Infirmier à domicile", "Kinésithérapeute" -> Icons.Rounded.MedicalServices
    "Vétérinaire", "Toilettage animaux", "Dresseur canin" -> Icons.Rounded.Pets
    // Commerce, Conseil & Admin
    "Comptable / Fiscaliste", "Courtier / Commissionnaire", "Assistant administratif" -> Icons.Rounded.AccountBalance
    "Juriste / Conseil juridique" -> Icons.Rounded.Gavel
    "Traducteur / Interprète", "Secrétaire / Rédacteur public" -> Icons.Rounded.Translate
    "Agent immobilier" -> Icons.Rounded.HomeWork
    "Gestionnaire réseaux sociaux" -> Icons.Rounded.Smartphone
    "Réparateur vélos" -> Icons.Rounded.DirectionsBike
    "Sculpteur / Artisan d’art", "Horloger / Bijoutier" -> Icons.Rounded.Brush
    else -> BanguiReference.sectorForTrade(trade)?.let { sectorIcon(it.key) } ?: Icons.Rounded.Build
}

/**
 * Returns a distinctive gradient pair representing each trade or sector for avatars and portfolio tiles.
 */
fun tradeGradient(trade: String): Pair<Color, Color> = when (trade) {
    "Plombier", "Plomberie" -> Color(0xFF003082) to Color(0xFF2874C8)
    "Électricienne", "Électricien", "Électricité" -> Color(0xFFB56E00) to Color(0xFFFFB300)
    "Maçon", "Maçonnerie" -> Color(0xFF8C2D19) to Color(0xFFC24F2E)
    "Coiffeuse", "Coiffeur", "Coiffure" -> Color(0xFF8E1B4D) to Color(0xFFD24A7A)
    "Mécanicien", "Mécanique" -> Color(0xFF1F6E3D) to Color(0xFF289728)
    else -> when (BanguiReference.sectorForTrade(trade)?.key) {
        "btp" -> Color(0xFF8C2D19) to Color(0xFFC24F2E)
        "auto" -> Color(0xFF1F6E3D) to Color(0xFF289728)
        "tech" -> Color(0xFF0D47A1) to Color(0xFF00838F)
        "food" -> Color(0xFFBF360C) to Color(0xFFEF6C00)
        "events" -> Color(0xFF4A148C) to Color(0xFF8E24AA)
        "home" -> Color(0xFF00695C) to Color(0xFF26A69A)
        "beauty" -> Color(0xFF8E1B4D) to Color(0xFFD24A7A)
        "edu" -> Color(0xFF1A237E) to Color(0xFF3949AB)
        "care" -> Color(0xFFAD1457) to Color(0xFFEC407A)
        "pro" -> Color(0xFF263238) to Color(0xFF546E7A)
        else -> OubanguiBlue to SavannaGreen
    }
}

/**
 * Refined version of BanguiPinLogo with exact optical centering of the wrench icon.
 */
@Composable
fun BanguiPinLogo(
    modifier: Modifier = Modifier,
    width: Dp = 84.dp,
    contentDescription: String? = "Logo Bangui Pro’xy",
) {
    val height = width * (76f / 64f)
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            },
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val sx = this.size.width / 64f
            val sy = this.size.height / 76f
            val pinPath = Path().apply {
                moveTo(32f * sx, 2f * sy)
                cubicTo(16f * sx, 2f * sy, 4f * sx, 14f * sy, 4f * sx, 30f * sy)
                cubicTo(4f * sx, 50f * sy, 32f * sx, 74f * sy, 32f * sx, 74f * sy)
                cubicTo(32f * sx, 74f * sy, 60f * sx, 50f * sy, 60f * sx, 30f * sy)
                cubicTo(60f * sx, 14f * sy, 48f * sx, 2f * sy, 32f * sx, 2f * sy)
                close()
            }
            drawPath(path = pinPath, color = OubanguiBlue)
            drawPath(
                path = pinPath,
                color = BanguiGold,
                style = Stroke(width = 3.2f * sx),
            )
            drawCircle(
                color = Color.White,
                radius = 19f * sx,
                center = Offset(32f * sx, 30f * sy),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(width = width, height = height * (60f / 76f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Build,
                contentDescription = null,
                tint = FlagRed,
                modifier = Modifier.size(width * 0.36f),
            )
        }
    }
}

/**
 * Horizontal pill bar styled after the Central African Republic flag.
 */
@Composable
fun CarFlagBar(
    modifier: Modifier = Modifier,
    barWidth: Dp = 144.dp,
    barHeight: Dp = 8.dp,
) {
    Canvas(
        modifier = modifier
            .width(barWidth)
            .height(barHeight)
            .clip(RoundedCornerShape(99.dp))
            .semantics { contentDescription = "Ruban aux couleurs de la Centrafrique" },
    ) {
        val stripeH = size.height / 4f
        drawRect(color = OubanguiBlue, topLeft = Offset(0f, 0f), size = Size(size.width, stripeH))
        drawRect(color = Color.White, topLeft = Offset(0f, stripeH), size = Size(size.width, stripeH))
        drawRect(color = SavannaGreen, topLeft = Offset(0f, stripeH * 2f), size = Size(size.width, stripeH))
        drawRect(color = BanguiGold, topLeft = Offset(0f, stripeH * 3f), size = Size(size.width, stripeH))
        val redW = size.width * 0.14f
        drawRect(
            color = FlagRed,
            topLeft = Offset((size.width - redW) / 2f, 0f),
            size = Size(redW, size.height),
        )
    }
}

@Composable
fun ArtisanAvatar(
    name: String,
    trade: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val (start, end) = tradeGradient(trade)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(start, end))),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initialsOf(name),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = (size.value * 0.34f).sp,
                fontWeight = FontWeight.ExtraBold,
            ),
        )
    }
}
