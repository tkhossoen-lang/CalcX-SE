package com.hrrobiul.calcxse.security

import com.hrrobiul.calcxse.data.PocketPhoneApp
import com.hrrobiul.calcxse.data.SecurityConfig
import com.hrrobiul.calcxse.data.VaultItem

class PocketSpaceController(
    private val items: MutableList<VaultItem> = mutableListOf(),
    private val pocketApps: MutableList<PocketPhoneApp> = mutableListOf()
) {
    fun authenticatePin(pin: String, config: SecurityConfig): AuthResult = when {
        pin == config.pin -> AuthResult.REAL_SPACE
        config.decoyPin != null && pin == config.decoyPin -> AuthResult.DECOY_SPACE
        else -> AuthResult.DENIED
    }

    fun verifyResetChallenge(
        config: SecurityConfig,
        email: String? = null,
        phone: String? = null,
        birthYear: String? = null
    ): Boolean {
        val emailMatch = !email.isNullOrBlank() && config.recoveryEmail.isNotBlank() &&
            email.trim().equals(config.recoveryEmail.trim(), ignoreCase = true)
        val phoneMatch = !phone.isNullOrBlank() && config.recoveryPhone.isNotBlank() &&
            phone.trim() == config.recoveryPhone.trim()
        val yearMatch = !birthYear.isNullOrBlank() && config.birthYear.isNotBlank() &&
            birthYear.trim() == config.birthYear.trim()
        return emailMatch || phoneMatch || yearMatch
    }

    fun softDelete(itemId: String, nowMs: Long) {
        val idx = items.indexOfFirst { it.id == itemId }
        if (idx >= 0) items[idx] = items[idx].copy(deletedAtEpochMs = nowMs)
    }

    fun restoreFromTrash(itemId: String) {
        val idx = items.indexOfFirst { it.id == itemId }
        if (idx >= 0) items[idx] = items[idx].copy(deletedAtEpochMs = null)
    }

    fun purgeExpiredTrash(nowMs: Long, retentionDays: Int = 90): Int {
        val before = items.size
        items.removeAll { it.isExpiredTrash(nowMs, retentionDays) }
        return before - items.size
    }

    fun exportBackup(): List<VaultItem> = items.toList()

    fun importBackup(snapshot: List<VaultItem>, merge: Boolean = true) {
        if (!merge) items.clear()
        val existingIds = items.map { it.id }.toSet()
        snapshot.forEach { if (it.id !in existingIds) items.add(it) }
    }

    fun listPocketApps(): List<PocketPhoneApp> = pocketApps.toList()

    enum class AuthResult {
        REAL_SPACE,
        DECOY_SPACE,
        DENIED
    }
}
