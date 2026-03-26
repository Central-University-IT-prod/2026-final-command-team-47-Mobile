package com.prod.prodfinal.feature.tutorial

/**
 * A single tutorial step with optional visual component.
 */
data class TutorialStep(
    val text: String,
    val visual: TutorialVisual? = null
)

sealed class TutorialVisual {
    data object BoardPreview : TutorialVisual()
    data object CardExample : TutorialVisual()
    data object CaptureExample : TutorialVisual()
    data object GameModes : TutorialVisual()
}
