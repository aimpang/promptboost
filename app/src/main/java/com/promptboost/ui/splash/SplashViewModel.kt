package com.promptboost.ui.splash

import androidx.lifecycle.ViewModel
import com.promptboost.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    val isAuthenticated: Boolean get() = authRepository.isAuthenticated
}
