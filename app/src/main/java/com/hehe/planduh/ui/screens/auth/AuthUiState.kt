package com.hehe.planduh.ui.screens.auth

import androidx.compose.runtime.Immutable

@Immutable
data class AccountUi(val id: Int, val name: String)

/** State of the account selector. */
@Immutable
data class AuthUiState(
    /** False until Room has answered, so the screen does not flash the username input first. */
    val loaded: Boolean = false,
    val accounts: List<AccountUi> = emptyList(),
    val username: String = "",
    /** The username input is shown: always when there are no accounts yet, otherwise after "+ Tambah akun". */
    val showInput: Boolean = false,
    /** True when [username] is the name of an account that exists, so the button says "Masuk" instead of "Buat akun". */
    val usernameExists: Boolean = false,
    val canSubmit: Boolean = false,
)
