package com.sonora.appsonora

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

enum class AccountRole(val label: String) { LISTENER("Listener"), ARTIST("Artist") }

data class AuthState(
    val email: String = "",
    val password: String = "",
    val role: AccountRole = AccountRole.LISTENER,
    val user: FirebaseUser? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val _state = MutableStateFlow(AuthState(user = auth.currentUser))
    val state: StateFlow<AuthState> = _state

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _state.update { it.copy(user = firebaseAuth.currentUser, isLoading = false, error = null) }
    }

    init { auth.addAuthStateListener(authListener) }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        super.onCleared()
    }

    fun updateEmail(value: String) = _state.update { it.copy(email = value, error = null) }
    fun updatePassword(value: String) = _state.update { it.copy(password = value, error = null) }
    fun setRole(role: AccountRole) = _state.update { it.copy(role = role) }

    fun createAccount() {
        val current = _state.value
        if (current.email.isBlank() || current.password.length < 6) {
            _state.update { it.copy(error = "Enter a valid email and a password of at least 6 characters.") }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        auth.createUserWithEmailAndPassword(current.email.trim(), current.password)
            .addOnFailureListener { _state.update { it.copy(isLoading = false, error = it.error ?: friendlyError(it.toString())) } }
            .addOnFailureListener { error -> _state.update { it.copy(isLoading = false, error = friendlyError(error.message)) } }
    }

    fun signIn() {
        val current = _state.value
        if (current.email.isBlank() || current.password.isBlank()) {
            _state.update { it.copy(error = "Enter email and password.") }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        auth.signInWithEmailAndPassword(current.email.trim(), current.password)
            .addOnFailureListener { error -> _state.update { it.copy(isLoading = false, error = friendlyError(error.message)) } }
    }

    fun signOut() = auth.signOut()

    private fun friendlyError(message: String?): String = message?.substringAfter(": ")?.take(180)
        ?: "Authentication failed. Check your connection and Firebase configuration."
}
