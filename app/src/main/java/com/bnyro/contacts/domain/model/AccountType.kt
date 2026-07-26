package com.bnyro.contacts.domain.model

data class AccountType(
    val name: String,
    val type: String,
) {
    fun toPreferencesString(): String = "${type}|${name}"

    companion object {
        fun fromPreferencesString(identifier: String): AccountType? {
            val sections = identifier.split('|')
            if (sections.size != 2) return null

            val (type, name) = sections
            return AccountType(name, type)
        }
    }
}

// on Stock Android, contacts automatically get assigned to this account
// on others, using that account causes the system to automatically delete the contacts because
// the account doesn't exist on that system...
val LegacyAccountType = AccountType("com.android.contacts", "DEVICE")