package com.hrrobiul.calcxse.data

enum class VaultCategory(val label: String, val folderName: String) {
    PHOTOS("Photos", "vault_photos"),
    VIDEOS("Videos", "vault_videos"),
    DOCUMENTS("Documents", "vault_documents"),
    NOTES("Notes", "vault_notes"),
    BROWSER("Secret Browser", "vault_downloads"),
    APP_LOCK("App Lock", "vault_applock")
}

data class VaultItem(
    val id: String,
    val name: String,
    val category: VaultCategory,
    val sizeBytes: Long = 0L,
    val createdAtEpochMs: Long,
    val deletedAtEpochMs: Long? = null,
    val isDecoyItem: Boolean = false
) {
    fun isExpiredTrash(nowMs: Long, retentionDays: Int = 90): Boolean {
        val deleted = deletedAtEpochMs ?: return false
        val retentionMs = retentionDays.toLong() * 24L * 60L * 60L * 1000L
        return (nowMs - deleted) >= retentionMs
    }
}

data class PocketPhoneApp(
    val packageName: String,
    val label: String,
    val isLocked: Boolean = true
)

data class CalcHistoryEntry(
    val expression: String,
    val result: String,
    val timestamp: String
)

enum class CalcTheme(val title: String) {
    MINIMAL_LIGHT("Minimal Light"),
    OBSIDIAN_PRO("Obsidian Pro"),
    EMERALD_DARK("Emerald Dark"),
    SOLAR_AMBER("Solar Amber"),
    NORDIC_SLATE("Nordic Slate")
}

data class SecurityConfig(
    val pinLength: Int = 4, // Supports 4, 6, or 8 digits
    val pin: String = "1234",
    val decoyPin: String? = null,
    val recoveryEmail: String = "",
    val recoveryPhone: String = "",
    val birthYear: String = "",
    val theme: CalcTheme = CalcTheme.MINIMAL_LIGHT
)
