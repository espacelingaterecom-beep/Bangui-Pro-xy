package com.example.data

import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

enum class AppLanguage(val code: String, val badge: String, val label: String) {
    FRENCH("fr", "FR", "Français"),
    SANGO("sg", "SG", "Sängö");

    companion object {
        fun fromCode(code: String?): AppLanguage = entries.firstOrNull { it.code == code } ?: FRENCH
    }
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class UserRole(val key: String, val label: String) {
    CLIENT("client", "Client"),
    ARTISAN("artisan", "Artisan"),
    ADMIN("admin", "Admin");

    companion object {
        fun fromKey(key: String): UserRole = entries.firstOrNull { it.key == key } ?: CLIENT
    }
}

enum class ValidationStatus(val key: String, val label: String) {
    PENDING("pending", "En attente"),
    APPROVED("approved", "Validé"),
    REJECTED("rejected", "Suspendu");

    companion object {
        fun fromKey(key: String?): ValidationStatus = entries.firstOrNull { it.key == key } ?: APPROVED
    }
}

enum class SubscriptionTier(
    val key: String,
    val label: String,
    val monthlyPriceFcfa: Int,
    val boostWeight: Int,
) {
    FREE("free", "Gratuit", 0, 0),
    BOOST("boost", "Pro Boost", 5000, 1),
    CERTIFIED("certified", "Pro Certifié", 10000, 2);

    companion object {
        fun fromKey(key: String?): SubscriptionTier = entries.firstOrNull { it.key == key } ?: FREE
    }
}

enum class MissionStatus(val code: Int, val label: String) {
    EN_ATTENTE(0, "En attente"),
    ACCEPTEE(1, "Acceptée"),
    EN_COURS(2, "En cours"),
    TERMINEE(3, "Terminée"),
    REFUSEE(4, "Refusée"),
    ANNULEE(5, "Annulée"),
    EXPIREE(6, "Expirée");

    companion object {
        fun fromCode(code: Int): MissionStatus = entries.firstOrNull { it.code == code } ?: EN_ATTENTE
    }
}

enum class MessageType(val key: String) {
    TEXT("txt"),
    IMAGE("img"),
    OFFER("offer");

    companion object {
        fun fromKey(key: String): MessageType = entries.firstOrNull { it.key == key } ?: TEXT
    }
}

enum class OfferState(val key: String, val label: String) {
    PENDING("pending", "En attente de réponse"),
    ACCEPTED("accepted", "Acceptée"),
    REFUSED("refused", "Refusée");

    companion object {
        fun fromKey(key: String?): OfferState? = entries.firstOrNull { it.key == key }
    }
}

enum class SortMode(val key: String, val label: String) {
    DISTANCE("d", "Les plus proches"),
    RATING("n", "Les mieux notés"),
}

data class QuartierPoint(
    val name: String,
    val mapX: Float,
    val mapY: Float,
)

data class ServiceSector(
    val key: String,
    val label: String,
    val shortLabel: String,
)

data class TradeCategory(
    val trade: String,
    val categoryLabel: String,
    val sectorKey: String = "btp",
)

object BanguiReference {
    const val MISSION_EXPIRATION_MS: Long = 24L * 60L * 60L * 1000L
    const val SUBSCRIPTION_DURATION_MS: Long = 30L * 24L * 60L * 60L * 1000L

    val QUARTIERS: List<QuartierPoint> = listOf(
        QuartierPoint("Bégoua", 52f, 9f),
        QuartierPoint("Gobongo", 66f, 22f),
        QuartierPoint("Combattant", 38f, 20f),
        QuartierPoint("Miskine", 50f, 31f),
        QuartierPoint("PK5", 36f, 41f),
        QuartierPoint("Centre-ville", 66f, 48f),
        QuartierPoint("Bimbo", 20f, 58f),
    )

    val QUARTIER_MAP: Map<String, QuartierPoint> = QUARTIERS.associateBy { it.name }

    val SERVICE_SECTORS: List<ServiceSector> = listOf(
        ServiceSector("btp", "Bâtiment & Travaux", "Bâtiment"),
        ServiceSector("auto", "Auto, Moto & Transport", "Auto & Transp."),
        ServiceSector("tech", "Énergie, Froid & Tech", "Tech & Froid"),
        ServiceSector("food", "Cuisine & Traiteur", "Traiteur"),
        ServiceSector("events", "Événementiel & Média", "Événements"),
        ServiceSector("home", "Maison, Ménage & Jardin", "Maison"),
        ServiceSector("beauty", "Beauté, Mode & Bien-être", "Beauté & Mode"),
        ServiceSector("edu", "Éducation & Coaching", "Éducation"),
        ServiceSector("care", "Famille, Santé & Animaux", "Famille & Santé"),
        ServiceSector("pro", "Commerce, Conseil & Admin", "Pro & Conseil"),
    )

    val SECTOR_MAP: Map<String, ServiceSector> = SERVICE_SECTORS.associateBy { it.key }

    val CATEGORIES: List<TradeCategory> = listOf(
        // 1. Bâtiment & Travaux (15)
        TradeCategory("Plombier", "Plomberie", "btp"),
        TradeCategory("Électricienne", "Électricité", "btp"),
        TradeCategory("Maçon", "Maçonnerie", "btp"),
        TradeCategory("Peintre en bâtiment", "Peinture", "btp"),
        TradeCategory("Menuisier bois", "Menuiserie bois", "btp"),
        TradeCategory("Menuisier alu & vitrier", "Alu & Vitrerie", "btp"),
        TradeCategory("Carreleur", "Carrelage", "btp"),
        TradeCategory("Charpentier / Couvreur", "Charpente & Toit", "btp"),
        TradeCategory("Soudeur / Ferronnier", "Soudure & Fer", "btp"),
        TradeCategory("Plâtrier / Staffeur", "Plâtre & Staff", "btp"),
        TradeCategory("Étancheur", "Étanchéité", "btp"),
        TradeCategory("Foreur / Puisatier", "Forage & Puits", "btp"),
        TradeCategory("Terrassier", "Terrassement", "btp"),
        TradeCategory("Chaudronnier", "Chaudronnerie", "btp"),
        TradeCategory("Constructeur métallique", "Charpente métal", "btp"),

        // 2. Auto, Moto & Transport (12)
        TradeCategory("Mécanicien", "Mécanique auto", "auto"),
        TradeCategory("Mécanicien moto", "Mécanique moto", "auto"),
        TradeCategory("Électricien auto", "Électricité auto", "auto"),
        TradeCategory("Tôlier / Carrossier", "Carrosserie", "auto"),
        TradeCategory("Peintre auto", "Peinture auto", "auto"),
        TradeCategory("Vulcanisateur / Pneus", "Pneumatique", "auto"),
        TradeCategory("Laveur auto", "Lavage auto", "auto"),
        TradeCategory("Chauffeur privé", "Chauffeur", "auto"),
        TradeCategory("Livreur / Coursier", "Livraison", "auto"),
        TradeCategory("Déménageur", "Déménagement", "auto"),
        TradeCategory("Transporteur / Fret", "Transport", "auto"),
        TradeCategory("Dépanneur / Remorqueur", "Remorquage", "auto"),

        // 3. Énergie, Froid & Tech (12)
        TradeCategory("Climaticien", "Climatisation", "tech"),
        TradeCategory("Frigoriste", "Froid & Frigo", "tech"),
        TradeCategory("Installateur solaire", "Énergie solaire", "tech"),
        TradeCategory("Technicien groupe électrogène", "Groupe électr.", "tech"),
        TradeCategory("Réparateur téléphones", "Réparation GSM", "tech"),
        TradeCategory("Technicien informatique", "Informatique", "tech"),
        TradeCategory("Technicien réseau / Wi-Fi", "Réseaux & Wi-Fi", "tech"),
        TradeCategory("Réparateur TV & électroménager", "Électroménager", "tech"),
        TradeCategory("Antenniste / Parabole", "TV & Parabole", "tech"),
        TradeCategory("Installateur caméra / alarme", "Vidéosurveillance", "tech"),
        TradeCategory("Développeur web & mobile", "Dev Web/Mobile", "tech"),
        TradeCategory("Graphiste / Designer", "Design & Logo", "tech"),

        // 4. Cuisine & Traiteur (9)
        TradeCategory("Service traiteur", "Traiteur", "food"),
        TradeCategory("Cuisinier à domicile", "Cuisine", "food"),
        TradeCategory("Pâtissier / Cake designer", "Pâtisserie", "food"),
        TradeCategory("Boulanger", "Boulangerie", "food"),
        TradeCategory("Grillardin / Barbecue", "Grillades & BBQ", "food"),
        TradeCategory("Serveur événementiel", "Service en salle", "food"),
        TradeCategory("Barman / Cocktails", "Bar & Cocktails", "food"),
        TradeCategory("Boucher / Charcutier", "Boucherie", "food"),
        TradeCategory("Préparatrice jus & cocktails", "Jus locaux", "food"),

        // 5. Événementiel & Média (10)
        TradeCategory("Photographe", "Photographie", "events"),
        TradeCategory("Vidéaste / Cadreur", "Vidéo & Montage", "events"),
        TradeCategory("DJ / Sonorisation", "Sonorisation", "events"),
        TradeCategory("Décorateur événementiel", "Décoration fête", "events"),
        TradeCategory("Organisateur de mariage", "Wedding planner", "events"),
        TradeCategory("Animateur / MC", "Animation & MC", "events"),
        TradeCategory("Location chaises & bâches", "Loc. matériel", "events"),
        TradeCategory("Musicien / Groupe live", "Musique live", "events"),
        TradeCategory("Imprimeur / Sérigraphe", "Imprimerie", "events"),
        TradeCategory("Fleuriste", "Fleurs & Bouquets", "events"),

        // 6. Maison, Ménage & Jardin (10)
        TradeCategory("Aide-ménagère", "Ménage", "home"),
        TradeCategory("Agent d’entretien bureaux", "Nettoyage pro", "home"),
        TradeCategory("Blanchisseur / Repasseur", "Pressing & Linge", "home"),
        TradeCategory("Jardinier / Paysagiste", "Jardinage", "home"),
        TradeCategory("Désinsectiseur / Dératiseur", "3D & Hygiène", "home"),
        TradeCategory("Gardien / Agent de sécurité", "Sécurité", "home"),
        TradeCategory("Serrurier", "Serrurerie", "home"),
        TradeCategory("Installateur moustiquaires", "Moustiquaires", "home"),
        TradeCategory("Nettoyeur citernes & piscines", "Citernes/Piscines", "home"),
        TradeCategory("Tapissier / Décorateur intérieur", "Tapisserie", "home"),

        // 7. Beauté, Mode & Bien-être (9)
        TradeCategory("Coiffeuse", "Coiffure", "beauty"),
        TradeCategory("Barbier", "Barber shop", "beauty"),
        TradeCategory("Maquilleuse / Esthéticienne", "Maquillage", "beauty"),
        TradeCategory("Prothésiste ongulaire", "Manucure & Ongles", "beauty"),
        TradeCategory("Couturier / Tailleur", "Couture", "beauty"),
        TradeCategory("Styliste / Modéliste", "Stylisme", "beauty"),
        TradeCategory("Brodeur", "Broderie", "beauty"),
        TradeCategory("Masseur / Bien-être", "Massage", "beauty"),
        TradeCategory("Cordonnier / Maroquinier", "Cordonnerie", "beauty"),

        // 8. Éducation & Coaching (7)
        TradeCategory("Répétiteur / Cours particuliers", "Soutien scolaire", "edu"),
        TradeCategory("Professeur de langues", "Langues FR/EN/SG", "edu"),
        TradeCategory("Formateur informatique", "Form. Bureautique", "edu"),
        TradeCategory("Coach sportif / Fitness", "Sport & Fitness", "edu"),
        TradeCategory("Moniteur d’auto-école", "Conduite", "edu"),
        TradeCategory("Professeur de musique", "Cours de musique", "edu"),
        TradeCategory("Formateur artisanal", "Apprentissage", "edu"),

        // 9. Famille, Santé & Animaux (7)
        TradeCategory("Nounou / Garde d’enfants", "Garde d’enfants", "care"),
        TradeCategory("Auxiliaire de vie", "Aide seniors", "care"),
        TradeCategory("Infirmier à domicile", "Soins infirmiers", "care"),
        TradeCategory("Kinésithérapeute", "Kinésithérapie", "care"),
        TradeCategory("Vétérinaire", "Soins vétérin.", "care"),
        TradeCategory("Toilettage animaux", "Toilettage", "care"),
        TradeCategory("Dresseur canin", "Éduc. canine", "care"),

        // 10. Commerce, Conseil & Admin (12)
        TradeCategory("Comptable / Fiscaliste", "Comptabilité", "pro"),
        TradeCategory("Juriste / Conseil juridique", "Droit & Conseil", "pro"),
        TradeCategory("Traducteur / Interprète", "Traduction", "pro"),
        TradeCategory("Secrétaire / Rédacteur public", "Rédaction & CV", "pro"),
        TradeCategory("Agent immobilier", "Immobilier", "pro"),
        TradeCategory("Courtier / Commissionnaire", "Courtage", "pro"),
        TradeCategory("Gestionnaire réseaux sociaux", "Community mgmt", "pro"),
        TradeCategory("Assistant administratif", "Assistanat", "pro"),
        TradeCategory("Réparateur vélos", "Vélos & Cycles", "pro"),
        TradeCategory("Réparateur machines à coudre", "Mach. à coudre", "pro"),
        TradeCategory("Horloger / Bijoutier", "Bijoux & Montres", "pro"),
        TradeCategory("Sculpteur / Artisan d’art", "Art & Sculpture", "pro"),
    )

    val FEATURED_TRADES: List<String> = listOf(
        "Plombier",
        "Électricienne",
        "Maçon",
        "Coiffeuse",
        "Mécanicien",
    )

    val FEED_QUICK_TRADES: List<String> = listOf(
        "Plombier",
        "Électricienne",
        "Service traiteur",
        "Mécanicien",
        "Maçon",
        "Coiffeuse",
        "Climaticien",
        "Aide-ménagère",
        "Photographe",
        "Couturier / Tailleur",
    )

    val URGENCY_OPTIONS: List<String> = listOf(
        "Pas urgent",
        "Cette semaine",
        "Urgent",
    )

    val PAYMENT_METHODS: List<String> = listOf(
        "Orange Money",
        "Moov Money",
        "Espèces",
    )

    val FLAG_REASONS: List<String> = listOf(
        "Propos inappropriés",
        "Avis non lié à la mission",
        "Suspicion de faux avis",
        "Information trompeuse",
    )

    val PRICE_FILTERS: List<Int?> = listOf(null, 5000, 10000, 15000)

    val RATING_FILTERS: List<Double> = listOf(0.0, 4.0, 4.5)

    val ID_DOCUMENT_TYPES: List<String> = listOf(
        "CNI",
        "Passeport",
        "Carte électorale",
        "Permis de conduire",
    )

    val WORKING_DAYS: List<String> = listOf(
        "Lun",
        "Mar",
        "Mer",
        "Jeu",
        "Ven",
        "Sam",
        "Dim",
    )

    val SPECIALTIES_BY_TRADE: Map<String, List<String>> = mapOf(
        "Plombier" to listOf("Fuites", "Sanitaires", "Débouchage", "Chauffe-eau", "Canalisation", "Château d’eau"),
        "Électricienne" to listOf("Câblage 220V", "Tableaux", "Solaire", "Onduleurs", "Dépannage", "Groupe électr."),
        "Maçon" to listOf("Murs", "Dalles béton", "Enduits", "Carrelage", "Clôtures", "Fondations"),
        "Coiffeuse" to listOf("Tresses", "Nattes collées", "Tissage", "Soins capillaires", "Domicile", "Mariage"),
        "Mécanicien" to listOf("Vidange", "Freins", "Moteur", "Boîte de vitesse", "Batterie", "Diagnostic"),
        "Mécanicien moto" to listOf("Moteur 2T/4T", "Freins", "Chaîne", "Pneus", "Carburateur", "Vidange"),
        "Service traiteur" to listOf("Mariages", "Baptêmes", "Buffets entreprise", "Plats centrafricains", "Cocktails", "Livraison"),
        "Cuisinier à domicile" to listOf("Repas quotidiens", "Plats locaux", "Cuisine africaine", "Réceptions", "Régimes spéciaux"),
        "Pâtissier / Cake designer" to listOf("Gâteaux mariage", "Anniversaires", "Petits fours", "Viennoiseries", "Cupcakes"),
        "Climaticien" to listOf("Pose split", "Recharge gaz", "Nettoyage", "Dépannage", "Entretien bureaux"),
        "Frigoriste" to listOf("Frigos", "Congélateurs", "Chambres froides", "Compresseur", "Recharge gaz"),
        "Installateur solaire" to listOf("Panneaux", "Batteries lithium", "Onduleur hybride", "Pompage solaire", "Maintenance"),
        "Menuisier bois" to listOf("Portes", "Armoires", "Cuisines", "Charpente", "Meubles sur mesure", "Rénovation"),
        "Soudeur / Ferronnier" to listOf("Portails", "Grilles sécurité", "Portes métal", "Charpente métal", "Réparation"),
        "Peintre en bâtiment" to listOf("Intérieur", "Façades", "Enduit lissage", "Décoration", "Peinture anti-humidité"),
        "Photographe" to listOf("Mariages", "Portraits", "Événements", "Corporate", "Retouche photo", "Shooting extérieur"),
        "Vidéaste / Cadreur" to listOf("Mariages", "Clips", "Événements", "Drone", "Montage vidéo"),
        "DJ / Sonorisation" to listOf("Mariages", "Soirées", "Conférences", "Éclairage scène", "Location sono"),
        "Aide-ménagère" to listOf("Ménage complet", "Lessive", "Repassage", "Vitres", "Après chantier"),
        "Jardinier / Paysagiste" to listOf("Tonte", "Taille haies", "Plantations", "Arrosage", "Création jardin"),
        "Couturier / Tailleur" to listOf("Tenues pagne", "Costumes", "Robes soirée", "Retouches", "Uniformes"),
        "Réparateur téléphones" to listOf("Écran cassé", "Batterie", "Connecteur charge", "Logiciel", "Déblocage"),
        "Technicien informatique" to listOf("Dépannage PC", "Windows / Linux", "Virus", "SSD / RAM", "Imprimantes"),
        "Développeur web & mobile" to listOf("Sites vitrine", "E-commerce", "Apps Android", "Maintenance", "SEO"),
        "Répétiteur / Cours particuliers" to listOf("Mathématiques", "Français", "Physique", "Primaire", "Bac & BEPC"),
        "Nounou / Garde d’enfants" to listOf("Temps plein", "Sortie école", "Soirées", "Nourrissons", "Aide devoirs"),
        "Chauffeur privé" to listOf("Course ville", "Aéroport", "Longue distance", "Événements", "Véhicule dispo"),
        "Déménageur" to listOf("Emballage", "Camionnette", "Montage meubles", "Bureaux", "Bangui & provinces"),
        "Gardien / Agent de sécurité" to listOf("Surveillance nuit", "Événements", "Bureaux", "Résidence", "Contrôle accès"),
    )

    fun specialtiesFor(trade: String): List<String> {
        SPECIALTIES_BY_TRADE[trade]?.let { return it }
        return when (sectorForTrade(trade)?.key) {
            "btp" -> listOf("Installation", "Rénovation", "Dépannage", "Devis sur place", "Matériel fourni")
            "auto" -> listOf("Diagnostic", "Entretien", "Réparation", "Pièces fournies", "Urgence route")
            "tech" -> listOf("Diagnostic", "Installation", "Maintenance", "Dépannage rapide", "Garantie")
            "food" -> listOf("Événements", "Mariages", "Livraison", "Sur mesure", "Cuisine locale")
            "events" -> listOf("Mariages", "Anniversaires", "Entreprises", "Location incluse", "Forfait journée")
            "home" -> listOf("Ponctuel", "Abonnement mensuel", "À domicile", "Bureaux", "Matériel fourni")
            "beauty" -> listOf("À domicile", "En salon", "Mariage", "Sur mesure", "Soins complets")
            "edu" -> listOf("À domicile", "En groupe", "Débutant", "Avancé", "Préparation examens")
            "care" -> listOf("À domicile", "Urgence", "Suivi régulier", "Bienveillance", "Certifié")
            "pro" -> listOf("Consultation", "À distance", "Sur place", "Forfait", "Confidentialité")
            else -> listOf("Dépannage", "Installation", "Entretien", "Réparation")
        }
    }

    val CLIENT_QUICK_REPLIES: List<String> = listOf(
        "Bonjour",
        "Quand pouvez-vous venir ?",
        "Quel est votre prix ?",
        "Merci",
    )

    val ARTISAN_QUICK_REPLIES: List<String> = listOf(
        "Bonjour",
        "J’arrive dans 30 minutes",
        "Pouvez-vous envoyer une photo ?",
        "Travail terminé",
    )

    fun distanceKm(fromQuartier: String, toQuartier: String): Double {
        val from = QUARTIER_MAP[fromQuartier] ?: return 2.0
        val to = QUARTIER_MAP[toQuartier] ?: return 2.0
        if (from.name == to.name) return 0.4
        val raw = hypot((from.mapX - to.mapX).toDouble(), (from.mapY - to.mapY).toDouble())
        return max(0.4, (raw * 1.2).roundToInt() / 10.0)
    }

    fun categoryLabelFor(trade: String): String =
        CATEGORIES.firstOrNull { it.trade == trade }?.categoryLabel ?: trade

    fun sectorForTrade(trade: String): ServiceSector? {
        val key = CATEGORIES.firstOrNull { it.trade == trade }?.sectorKey ?: return null
        return SECTOR_MAP[key]
    }

    fun sectorLabelFor(sectorKey: String): String =
        SECTOR_MAP[sectorKey]?.label ?: sectorKey

    fun tradesInSector(sectorKey: String): List<TradeCategory> =
        CATEGORIES.filter { it.sectorKey == sectorKey }

    fun normalizeForSearch(text: String): String =
        java.text.Normalizer.normalize(text.trim().lowercase(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")

    fun searchTrades(query: String, sectorKey: String? = null): List<TradeCategory> {
        val q = normalizeForSearch(query)
        return CATEGORIES.filter { cat ->
            val matchesSector = sectorKey.isNullOrBlank() || cat.sectorKey == sectorKey
            if (!matchesSector) return@filter false
            if (q.isEmpty()) return@filter true
            val sectorName = SECTOR_MAP[cat.sectorKey]?.label.orEmpty()
            val specs = SPECIALTIES_BY_TRADE[cat.trade].orEmpty()
            normalizeForSearch(cat.trade).contains(q) ||
                normalizeForSearch(cat.categoryLabel).contains(q) ||
                normalizeForSearch(sectorName).contains(q) ||
                specs.any { normalizeForSearch(it).contains(q) }
        }
    }

    /**
     * Ranks artisans by paid visibility tier (Certified > Boost > Free), account validation,
     * proximity to the client quartier, and rating score.
     */
    fun artisanRankingScore(
        artisan: ArtisanEntity,
        userQuartier: String,
        sortMode: SortMode,
    ): Double {
        val tierBoost = when (artisan.effectiveTier) {
            SubscriptionTier.CERTIFIED -> 1000.0
            SubscriptionTier.BOOST -> 500.0
            SubscriptionTier.FREE -> 0.0
        }
        val validationBoost = if (artisan.isValidated) 120.0 else 0.0
        val dist = distanceKm(userQuartier.ifBlank { "Miskine" }, artisan.quartier)
        val proximityScore = max(0.0, 25.0 - dist * 3.0)
        val ratingScore = artisan.ratingAvg * 14.0 + artisan.reviewCount.coerceAtMost(12) * 1.5
        val weighted = when (sortMode) {
            SortMode.DISTANCE -> proximityScore * 2.2 + ratingScore * 0.7
            SortMode.RATING -> ratingScore * 2.2 + proximityScore * 0.6
        }
        return tierBoost + validationBoost + weighted
    }

    /**
     * Ranks open client need posts for a specific artisan based on matching trade,
     * covered quartier, exact distance, urgency, and recency.
     */
    fun needPostMatchScore(
        post: NeedPostEntity,
        artisan: ArtisanEntity,
    ): Double {
        val tradeBonus = if (post.trade == artisan.trade) 120.0 else 0.0
        val coveredBonus = if (post.authorQuartier in artisan.coveredQuartiers) 35.0 else 0.0
        val dist = distanceKm(artisan.quartier, post.authorQuartier)
        val proximityBonus = max(0.0, 30.0 - dist * 4.5)
        val urgencyBonus = when (post.urgency) {
            "Urgent" -> 28.0
            "Cette semaine" -> 12.0
            else -> 0.0
        }
        val ageHours = ((System.currentTimeMillis() - post.createdAt) / 3_600_000L).coerceAtLeast(0L)
        val recencyBonus = max(0.0, 24.0 - ageHours * 0.8)
        return tradeBonus + coveredBonus + proximityBonus + urgencyBonus + recencyBonus
    }
}
