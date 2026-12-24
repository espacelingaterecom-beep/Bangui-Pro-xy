package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SessionEntity::class,
        ArtisanEntity::class,
        MissionEntity::class,
        ChatMessageEntity::class,
        ReviewEntity::class,
        FavoriteEntity::class,
        NotificationEntity::class,
        PendingActionEntity::class,
        NeedPostEntity::class,
        NeedApplicationEntity::class,
    ],
    version = 6,
    exportSchema = false,
)
abstract class BanguiDatabase : RoomDatabase() {
    abstract fun dao(): BanguiDao

    companion object {
        @Volatile
        private var INSTANCE: BanguiDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE session ADD COLUMN languageCode TEXT NOT NULL DEFAULT 'fr'")
                db.execSQL("ALTER TABLE providers ADD COLUMN validationStatus TEXT NOT NULL DEFAULT 'approved'")
                db.execSQL(
                    "ALTER TABLE missions ADD COLUMN expiresAt INTEGER NOT NULL DEFAULT " +
                        "${System.currentTimeMillis() + BanguiReference.MISSION_EXPIRATION_MS}"
                )
                db.execSQL("ALTER TABLE reviews ADD COLUMN isFlagged INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE reviews ADD COLUMN flagReason TEXT")
                db.execSQL("ALTER TABLE reviews ADD COLUMN isHidden INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS favorites (" +
                        "artisanId TEXT NOT NULL PRIMARY KEY, " +
                        "addedAt INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS notifications (" +
                        "id TEXT NOT NULL PRIMARY KEY, " +
                        "targetRole TEXT NOT NULL, " +
                        "typeKey TEXT NOT NULL, " +
                        "title TEXT NOT NULL, " +
                        "body TEXT NOT NULL, " +
                        "relatedMissionId TEXT, " +
                        "relatedArtisanId TEXT, " +
                        "isRead INTEGER NOT NULL, " +
                        "createdAt INTEGER NOT NULL)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE session ADD COLUMN themeMode TEXT NOT NULL DEFAULT 'system'")
                db.execSQL("ALTER TABLE providers ADD COLUMN phone TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE missions ADD COLUMN afterPhotoPathsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE providers SET phone = '+236 75 10 24 81' WHERE id = 'art-jp' AND phone = ''")
                db.execSQL("UPDATE providers SET phone = '+236 72 44 18 09' WHERE id = 'art-alice' AND phone = ''")
                db.execSQL("UPDATE providers SET phone = '+236 75 88 31 54' WHERE id = 'art-moise' AND phone = ''")
                db.execSQL("UPDATE providers SET phone = '+236 72 63 05 72' WHERE id = 'art-felicite' AND phone = ''")
                db.execSQL("UPDATE providers SET phone = '+236 75 29 46 11' WHERE id = 'art-patrick' AND phone = ''")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS pending_actions (" +
                        "id TEXT NOT NULL PRIMARY KEY, " +
                        "actionType TEXT NOT NULL, " +
                        "summary TEXT NOT NULL, " +
                        "relatedMissionId TEXT, " +
                        "status TEXT NOT NULL, " +
                        "createdAt INTEGER NOT NULL, " +
                        "syncedAt INTEGER)"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE providers ADD COLUMN birthYear INTEGER")
                db.execSQL("ALTER TABLE providers ADD COLUMN workshopAddress TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE providers ADD COLUMN idDocumentType TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE providers ADD COLUMN idDocumentNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE providers ADD COLUMN idDocumentPhotoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE providers ADD COLUMN yearsExperience INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE providers ADD COLUMN specialtiesCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE providers ADD COLUMN coveredQuartiersCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE providers ADD COLUMN workingDaysCsv TEXT NOT NULL DEFAULT 'Lun|Mar|Mer|Jeu|Ven|Sam'")
                db.execSQL("ALTER TABLE providers ADD COLUMN workingHoursStart TEXT NOT NULL DEFAULT '07:30'")
                db.execSQL("ALTER TABLE providers ADD COLUMN workingHoursEnd TEXT NOT NULL DEFAULT '18:00'")
                db.execSQL("ALTER TABLE providers ADD COLUMN acceptsUrgent INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE providers ADD COLUMN diagnosticFeeFcfa INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE providers ADD COLUMN urgentSurchargeFcfa INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE providers ADD COLUMN acceptedPaymentMethodsCsv TEXT NOT NULL DEFAULT 'Orange Money|Moov Money|Espèces'")
                db.execSQL("ALTER TABLE providers ADD COLUMN orangeMoneyNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE providers ADD COLUMN moovMoneyNumber TEXT NOT NULL DEFAULT ''")

                db.execSQL(
                    "UPDATE providers SET yearsExperience = 9, specialtiesCsv = 'Fuites|Sanitaires|Débouchage', " +
                        "coveredQuartiersCsv = 'Gobongo|Miskine|Centre-ville', workshopAddress = 'Près du marché Gobongo', " +
                        "idDocumentType = 'CNI', idDocumentNumber = 'CF-2019-44821', acceptsUrgent = 1, " +
                        "diagnosticFeeFcfa = 2500, urgentSurchargeFcfa = 3000, " +
                        "orangeMoneyNumber = '+236 75 10 24 81', moovMoneyNumber = '+236 72 10 24 81' WHERE id = 'art-jp'"
                )
                db.execSQL(
                    "UPDATE providers SET yearsExperience = 7, specialtiesCsv = 'Câblage 220V|Solaire|Tableaux', " +
                        "coveredQuartiersCsv = 'Bimbo|PK5|Centre-ville', workshopAddress = 'Avenue de France, Bimbo', " +
                        "idDocumentType = 'CNI', idDocumentNumber = 'CF-2020-31904', acceptsUrgent = 1, " +
                        "diagnosticFeeFcfa = 3000, urgentSurchargeFcfa = 3500, " +
                        "orangeMoneyNumber = '+236 75 44 18 09', moovMoneyNumber = '+236 72 44 18 09' WHERE id = 'art-alice'"
                )
                db.execSQL(
                    "UPDATE providers SET yearsExperience = 12, specialtiesCsv = 'Murs|Dalles béton|Clôtures', " +
                        "coveredQuartiersCsv = 'Bégoua|Gobongo|Combattant', workshopAddress = 'PK9, route de Boali', " +
                        "idDocumentType = 'Carte électorale', idDocumentNumber = 'EL-2021-88012', acceptsUrgent = 0, " +
                        "diagnosticFeeFcfa = 3000, urgentSurchargeFcfa = 0, " +
                        "orangeMoneyNumber = '+236 75 88 31 54' WHERE id = 'art-moise'"
                )
                db.execSQL(
                    "UPDATE providers SET yearsExperience = 6, specialtiesCsv = 'Tresses|Nattes collées|Domicile', " +
                        "coveredQuartiersCsv = 'Miskine|PK5|Gobongo|Centre-ville', workshopAddress = 'Rue de Miskine, face pharmacie', " +
                        "idDocumentType = 'CNI', idDocumentNumber = 'CF-2022-17450', acceptsUrgent = 0, " +
                        "diagnosticFeeFcfa = 0, urgentSurchargeFcfa = 1500, " +
                        "moovMoneyNumber = '+236 72 63 05 72' WHERE id = 'art-felicite'"
                )
                db.execSQL(
                    "UPDATE providers SET yearsExperience = 10, specialtiesCsv = 'Vidange|Freins|Auto & Moto', " +
                        "coveredQuartiersCsv = 'Gobongo|Combattant|Bégoua|Miskine', workshopAddress = 'Garage Ouanga, rond-point Gobongo', " +
                        "idDocumentType = 'Permis de conduire', idDocumentNumber = 'PC-2018-55210', acceptsUrgent = 1, " +
                        "diagnosticFeeFcfa = 2500, urgentSurchargeFcfa = 4000, " +
                        "orangeMoneyNumber = '+236 75 29 46 11', moovMoneyNumber = '+236 72 29 46 11' WHERE id = 'art-patrick'"
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS need_posts (" +
                        "id TEXT NOT NULL PRIMARY KEY, " +
                        "authorName TEXT NOT NULL, " +
                        "authorQuartier TEXT NOT NULL, " +
                        "authorRepere TEXT NOT NULL, " +
                        "trade TEXT NOT NULL, " +
                        "title TEXT NOT NULL, " +
                        "description TEXT NOT NULL, " +
                        "budgetFcfa INTEGER, " +
                        "urgency TEXT NOT NULL, " +
                        "photoPathsCsv TEXT NOT NULL, " +
                        "isMine INTEGER NOT NULL, " +
                        "likesCount INTEGER NOT NULL, " +
                        "isLikedByMe INTEGER NOT NULL, " +
                        "status TEXT NOT NULL, " +
                        "assignedMissionId TEXT, " +
                        "createdAt INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS need_applications (" +
                        "id TEXT NOT NULL PRIMARY KEY, " +
                        "postId TEXT NOT NULL, " +
                        "artisanId TEXT NOT NULL, " +
                        "artisanName TEXT NOT NULL, " +
                        "artisanTrade TEXT NOT NULL, " +
                        "artisanQuartier TEXT NOT NULL, " +
                        "artisanRating REAL NOT NULL, " +
                        "proposedPriceFcfa INTEGER NOT NULL, " +
                        "message TEXT NOT NULL, " +
                        "status TEXT NOT NULL, " +
                        "createdAt INTEGER NOT NULL)"
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE providers ADD COLUMN subscriptionTier TEXT NOT NULL DEFAULT 'free'")
                db.execSQL("ALTER TABLE providers ADD COLUMN subscriptionExpiresAt INTEGER")
                db.execSQL("ALTER TABLE providers ADD COLUMN isCertified INTEGER NOT NULL DEFAULT 0")
                val now = System.currentTimeMillis()
                val dayMs = 24L * 60L * 60L * 1000L
                db.execSQL(
                    "UPDATE providers SET subscriptionTier = 'certified', isCertified = 1, " +
                        "subscriptionExpiresAt = ${now + 25L * dayMs} WHERE id = 'art-alice'"
                )
                db.execSQL(
                    "UPDATE providers SET subscriptionTier = 'certified', isCertified = 1, " +
                        "subscriptionExpiresAt = ${now + 21L * dayMs} WHERE id = 'art-felicite'"
                )
                db.execSQL(
                    "UPDATE providers SET subscriptionTier = 'boost', isCertified = 0, " +
                        "subscriptionExpiresAt = ${now + 18L * dayMs} WHERE id = 'art-jp'"
                )
            }
        }

        fun getInstance(context: Context): BanguiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BanguiDatabase::class.java,
                    "bangui_proxy.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
