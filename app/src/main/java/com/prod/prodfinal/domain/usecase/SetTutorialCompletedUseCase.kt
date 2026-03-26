package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.core.preferences.PlayerPreferences
import javax.inject.Inject

class SetTutorialCompletedUseCase @Inject constructor(
    private val playerPreferences: PlayerPreferences
) {
    operator fun invoke() = playerPreferences.setTutorialCompleted()
}
