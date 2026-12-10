package com.hehe.planduh.ui.screens.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hehe.planduh.domain.user.logic.MAX_USERNAME_LENGTH
import com.hehe.planduh.domain.user.logic.cleanUsername
import com.hehe.planduh.domain.user.repository.UserRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccountViewModel(
    private val userRepository: UserRepository,
    private val userId: Int,
) : ViewModel() {

    val uiState: StateFlow<AccountUiState> = combine(
        userRepository.observeName(userId),
        userRepository.observeAll(),
    ) { name, users ->
        AccountUiState(
            username = name.orEmpty(),
            otherUsernames = users.filter { it.id != userId }.map { it.name.lowercase() }.toSet(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountUiState())

    /** One-shot texts for a toast ("Username diganti"). */
    private val messageChannel = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = messageChannel.receiveAsFlow()

    /**
     * Renames the signed-in account. The account keeps its id, so its data and the session stay as they are;
     * screens that show the name follow the change by themselves.
     */
    fun renameUsername(raw: String) {
        viewModelScope.launch {
            val name = cleanUsername(raw)
            val text = when {
                name.isEmpty() -> "Username tidak boleh kosong"
                name.length > MAX_USERNAME_LENGTH -> "Username maksimal $MAX_USERNAME_LENGTH karakter"
                userRepository.findByName(name)?.let { it.id != userId } == true -> "Username sudah dipakai"
                else -> {
                    userRepository.saveName(userId, name)
                    "Username diganti"
                }
            }
            messageChannel.send(text)
        }
    }
}
