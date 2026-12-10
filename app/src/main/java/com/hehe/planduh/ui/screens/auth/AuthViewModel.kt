package com.hehe.planduh.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.domain.user.logic.MAX_USERNAME_LENGTH
import com.hehe.planduh.domain.user.logic.cleanUsername
import com.hehe.planduh.domain.user.model.User
import com.hehe.planduh.domain.user.repository.SessionRepository
import com.hehe.planduh.domain.user.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Account selector. Picking an account, or typing a username, only calls [SessionRepository.signIn]:
 * the app root watches the session and switches to the main screens by itself.
 */
class AuthViewModel(
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val username = MutableStateFlow("")
    private val addingAccount = MutableStateFlow(false)
    private var submitting = false

    val uiState: StateFlow<AuthUiState> = combine(
        userRepository.observeAll(),
        username,
        addingAccount,
    ) { users, name, adding -> buildState(users, name, adding) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthUiState())

    fun setUsername(value: String) = username.update { value.take(MAX_USERNAME_LENGTH) }

    /** "+ Tambah akun" */
    fun startAddingAccount() = addingAccount.update { true }

    fun cancelAddingAccount() {
        addingAccount.value = false
        username.value = ""
    }

    fun selectAccount(userId: Int) = sessionRepository.signIn(userId)

    /** Signs in to the account with this username, creating it first when it does not exist yet. */
    fun submit() {
        val name = cleanUsername(username.value)
        if (name.isEmpty() || submitting) return
        submitting = true
        viewModelScope.launch {
            try {
                val id = userRepository.findByName(name)?.id ?: userRepository.create(name)
                sessionRepository.signIn(id)
            } finally {
                submitting = false
            }
        }
    }

    private fun buildState(users: List<User>, name: String, adding: Boolean): AuthUiState {
        val clean = cleanUsername(name)
        return AuthUiState(
            loaded = true,
            accounts = users.map { AccountUi(it.id, it.name) },
            username = name,
            showInput = users.isEmpty() || adding,
            usernameExists = users.any { it.name.equals(clean, ignoreCase = true) },
            canSubmit = clean.isNotEmpty(),
        )
    }
}
