package com.mainpintar.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mainpintar.core.data.dao.AppRuleDao
import com.mainpintar.core.data.dao.ChildModeSessionDao
import com.mainpintar.core.data.dao.HealthSnapshotDao
import com.mainpintar.core.data.dao.KeywordBlockDao
import com.mainpintar.core.data.dao.PairingCodeDao
import com.mainpintar.core.data.dao.UsageSessionDao
import com.mainpintar.core.data.dao.WalletDao
import com.mainpintar.core.domain.model.*

class Converters {
    @TypeConverter
    fun fromAppCategory(value: AppCategory): String = value.name

    @TypeConverter
    fun toAppCategory(value: String): AppCategory =
        runCatching { AppCategory.valueOf(value) }.getOrDefault(AppCategory.OTHER)

    @TypeConverter
    fun fromRuleType(value: RuleType): String = value.name

    @TypeConverter
    fun toRuleType(value: String): RuleType =
        runCatching { RuleType.valueOf(value) }.getOrDefault(RuleType.BLOCKED)

    @TypeConverter
    fun fromSessionEndReason(value: SessionEndReason): String = value.name

    @TypeConverter
    fun toSessionEndReason(value: String): SessionEndReason =
        runCatching { SessionEndReason.valueOf(value) }.getOrDefault(SessionEndReason.APP_SWITCH)

    @TypeConverter
    fun fromWalletState(value: WalletState): String = value.name

    @TypeConverter
    fun toWalletState(value: String): WalletState =
        runCatching { WalletState.valueOf(value) }.getOrDefault(WalletState.ACTIVE)

    @TypeConverter
    fun fromLedgerEntryType(value: LedgerEntryType): String = value.name

    @TypeConverter
    fun toLedgerEntryType(value: String): LedgerEntryType =
        runCatching { LedgerEntryType.valueOf(value) }.getOrDefault(LedgerEntryType.ADJUSTMENT)

    @TypeConverter
    fun fromEntrySource(value: EntrySource): String = value.name

    @TypeConverter
    fun toEntrySource(value: String): EntrySource =
        runCatching { EntrySource.valueOf(value) }.getOrDefault(EntrySource.MANUAL)

    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole =
        runCatching { UserRole.valueOf(value) }.getOrDefault(UserRole.CHILD)

    @TypeConverter
    fun fromSubscriptionTier(value: SubscriptionTier): String = value.name

    @TypeConverter
    fun toSubscriptionTier(value: String): SubscriptionTier =
        runCatching { SubscriptionTier.valueOf(value) }.getOrDefault(SubscriptionTier.FREE)

    @TypeConverter
    fun fromSubscriptionStatus(value: SubscriptionStatus): String = value.name

    @TypeConverter
    fun toSubscriptionStatus(value: String): SubscriptionStatus =
        runCatching { SubscriptionStatus.valueOf(value) }.getOrDefault(SubscriptionStatus.ACTIVE)

    @TypeConverter
    fun fromRewardType(value: RewardType): String = value.name

    @TypeConverter
    fun toRewardType(value: String): RewardType =
        runCatching { RewardType.valueOf(value) }.getOrDefault(RewardType.VOUCHER)

    @TypeConverter
    fun fromGiftCardMode(value: GiftCardMode?): String? = value?.name

    @TypeConverter
    fun toGiftCardMode(value: String?): GiftCardMode? =
        value?.let { runCatching { GiftCardMode.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun fromGoalStatus(value: GoalStatus): String = value.name

    @TypeConverter
    fun toGoalStatus(value: String): GoalStatus =
        runCatching { GoalStatus.valueOf(value) }.getOrDefault(GoalStatus.ACTIVE)

    @TypeConverter
    fun fromGiftCardPurchaseStatus(value: GiftCardPurchaseStatus): String = value.name

    @TypeConverter
    fun toGiftCardPurchaseStatus(value: String): GiftCardPurchaseStatus =
        runCatching { GiftCardPurchaseStatus.valueOf(value) }.getOrDefault(GiftCardPurchaseStatus.REQUESTED)

    @TypeConverter
    fun fromMilestoneType(value: MilestoneType): String = value.name

    @TypeConverter
    fun toMilestoneType(value: String): MilestoneType =
        runCatching { MilestoneType.valueOf(value) }.getOrDefault(MilestoneType.APP_TIME)

    @TypeConverter
    fun fromMilestoneUnit(value: MilestoneUnit): String = value.name

    @TypeConverter
    fun toMilestoneUnit(value: String): MilestoneUnit =
        runCatching { MilestoneUnit.valueOf(value) }.getOrDefault(MilestoneUnit.MINUTES)

    @TypeConverter
    fun fromMilestoneStatus(value: MilestoneStatus): String = value.name

    @TypeConverter
    fun toMilestoneStatus(value: String): MilestoneStatus =
        runCatching { MilestoneStatus.valueOf(value) }.getOrDefault(MilestoneStatus.ACTIVE)
}

@Database(
    entities = [
        AppRuleEntity::class,
        UsageSessionEntity::class,
        HealthSnapshotEntity::class,
        WalletEntity::class,
        LedgerEntryEntity::class,
        UserEntity::class,
        ChildEntity::class,
        FamilyEntity::class,
        GoalEntity::class,
        GiftCardPurchaseEntity::class,
        MilestoneEntity::class,
        MilestoneProgressEntity::class,
        SharedTabletInfoEntity::class,
        KeywordBlockEntity::class,
        ChildModeSessionEntity::class,
        PairingCodeEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class MainPintarDatabase : RoomDatabase() {
    abstract fun appRuleDao(): AppRuleDao
    abstract fun usageSessionDao(): UsageSessionDao
    abstract fun healthSnapshotDao(): HealthSnapshotDao
    abstract fun walletDao(): WalletDao
    abstract fun keywordBlockDao(): KeywordBlockDao
    abstract fun childModeSessionDao(): ChildModeSessionDao
    abstract fun pairingCodeDao(): PairingCodeDao

    companion object {
        const val DATABASE_NAME = "earned_clone.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE usage_sessions ADD COLUMN tokens_earned INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_rules ADD COLUMN daily_cap_tokens INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_rules ADD COLUMN diminishing_returns_minutes INTEGER NOT NULL DEFAULT 30")
                db.execSQL("ALTER TABLE app_rules ADD COLUMN reduced_rate_multiplier REAL NOT NULL DEFAULT 0.5")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE health_snapshots ADD COLUMN tokens_earned INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS keyword_blocks (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        family_id TEXT NOT NULL,
                        keyword TEXT NOT NULL,
                        action TEXT NOT NULL DEFAULT 'LOCK_SCREEN',
                        lock_duration_minutes INTEGER NOT NULL DEFAULT 1,
                        is_case_sensitive INTEGER NOT NULL DEFAULT 0,
                        is_regex INTEGER NOT NULL DEFAULT 0,
                        created_by TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        is_active INTEGER NOT NULL DEFAULT 1
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_keyword_blocks_family_id ON keyword_blocks(family_id)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_keyword_blocks_family_keyword ON keyword_blocks(family_id, keyword)")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS child_mode_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        parent_user_id TEXT NOT NULL,
                        child_id TEXT NOT NULL,
                        started_at INTEGER NOT NULL,
                        duration_minutes INTEGER NOT NULL,
                        ends_at INTEGER NOT NULL,
                        is_active INTEGER NOT NULL DEFAULT 1,
                        allowed_apps_json TEXT NOT NULL DEFAULT '[]',
                        blocked_apps_json TEXT NOT NULL DEFAULT '[]',
                        token_budget INTEGER NOT NULL DEFAULT 0,
                        tokens_used INTEGER NOT NULL DEFAULT 0,
                        ended_at INTEGER,
                        ended_by TEXT,
                        created_at INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_child_mode_parent ON child_mode_sessions(parent_user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_child_mode_child ON child_mode_sessions(child_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_child_mode_active ON child_mode_sessions(is_active)")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS pairing_codes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        pairing_code TEXT NOT NULL,
                        family_id TEXT NOT NULL,
                        child_id TEXT,
                        parent_user_id TEXT NOT NULL,
                        device_name TEXT NOT NULL,
                        device_model TEXT,
                        status TEXT NOT NULL DEFAULT 'PENDING',
                        created_at INTEGER NOT NULL,
                        expires_at INTEGER NOT NULL,
                        scanned_at INTEGER,
                        scanned_by TEXT,
                        qr_data_json TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_pairing_code_unique ON pairing_codes(pairing_code)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_pairing_family ON pairing_codes(family_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_pairing_child ON pairing_codes(child_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_pairing_status ON pairing_codes(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_pairing_expires ON pairing_codes(expires_at)")
            }
        }

        val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
    }
}

