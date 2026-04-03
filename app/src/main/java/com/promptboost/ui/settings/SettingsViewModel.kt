package com.promptboost.ui.settings

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.promptboost.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    val userEmail: String? get() = firebaseAuth.currentUser?.email
    val userName: String? get() = firebaseAuth.currentUser?.displayName

    fun signOut() {
        authRepository.signOut()
    }
}
