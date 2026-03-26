package com.prod.prodfinal.feature.auth.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.domain.usecase.GetCardsUseCase
import com.prod.prodfinal.domain.usecase.GetDecksUseCase
import com.prod.prodfinal.domain.usecase.GetLastMatchIdUseCase
import com.prod.prodfinal.domain.usecase.IsFirstLaunchUseCase
import com.prod.prodfinal.domain.usecase.auth.IsLoggedInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val isLoggedInUseCase: IsLoggedInUseCase,
    private val getLastMatchIdUseCase: GetLastMatchIdUseCase,
    private val isFirstLaunchUseCase: IsFirstLaunchUseCase,
    private val getCardsUseCase: GetCardsUseCase,
    private val getDecksUseCase: GetDecksUseCase
) : ViewModel() {

    sealed class SplashState {
        data object Loading : SplashState()
        data object Authenticated : SplashState()
        data object NotAuthenticated : SplashState()
        /** User has an active match to resume (app was closed during match). */
        data object HasActiveMatch : SplashState()
        /** User is logged in but needs first-launch tutorial. */
        data object NeedsTutorial : SplashState()
    }

    private val _state = MutableStateFlow<SplashState>(SplashState.Loading)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            isLoggedInUseCase().take(1).collect { isLoggedIn ->
                if (isLoggedIn) {
                    launch {
                        try {
                            getCardsUseCase().first()
                            getDecksUseCase().first()
                        } catch (_: Exception) { }
                    }
                }
                delay(800)
                _state.value = when {
                    !isLoggedIn -> SplashState.NotAuthenticated
                    getLastMatchIdUseCase() != null -> SplashState.HasActiveMatch
                    isFirstLaunchUseCase() -> SplashState.NeedsTutorial
                    else -> SplashState.Authenticated
                }
            }
        }
    }
}
