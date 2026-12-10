package com.hehe.planduh.ui.screens.account

import androidx.compose.runtime.Immutable

/** State of the Pengaturan Akun screen. */
@Immutable
data class AccountUiState(
    /** Username of the signed-in account. Empty only for the first frame, before Room answers. */
    val username: String = "",
    /** Lower-cased usernames of the other accounts on this device; a rename may not take one of them. */
    val otherUsernames: Set<String> = emptySet(),
)
