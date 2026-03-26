package com.prod.prodfinal.feature.tutorial

import androidx.lifecycle.ViewModel
import com.prod.prodfinal.domain.usecase.SetTutorialCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class TutorialUiState(
    val currentStep: Int = 0,
    val steps: List<TutorialStep> = TUTORIAL_STEPS
)

private val TUTORIAL_STEPS = listOf(
    TutorialStep(
        "Добро пожаловать в Triple Triad! Это карточная игра на поле 3×3. Цель — контролировать больше клеток, чем противник.",
        TutorialVisual.BoardPreview
    ),
    TutorialStep(
        "Поле состоит из 9 клеток (3 ряда по 3). В начале матча поле пустое. Каждый игрок по очереди размещает карты.",
        TutorialVisual.BoardPreview
    ),
    TutorialStep(
        "У каждой карты четыре числовых значения: верх, низ, лево и право. Эти числа определяют силу карты на каждой стороне.",
        TutorialVisual.CardExample
    ),
    TutorialStep(
        "В начале матча у вас 5 карт в руке. Выберите карту и разместите её на любую свободную клетку поля.",
        TutorialVisual.CardExample
    ),
    TutorialStep(
        "Захват карт: когда вы ставите карту рядом с картой противника, сравниваются значения на соприкасающихся сторонах.",
        TutorialVisual.CaptureExample
    ),
    TutorialStep(
        "Если ваше число на стороне, обращённой к карте противника, больше его числа на противоположной стороне — вы захватываете его карту.",
        TutorialVisual.CaptureExample
    ),
    TutorialStep(
        "Пример: ваша карта справа от противника. Сравниваются ваше левое значение и его правое. Ваше 8 против его 3 — захват!",
        TutorialVisual.CaptureExample
    ),
    TutorialStep(
        "Захваченные карты переходят под ваш контроль и считаются вашими до конца матча.",
        TutorialVisual.BoardPreview
    ),
    TutorialStep(
        "Матч заканчивается, когда все 9 клеток заняты. Побеждает тот, кто контролирует больше клеток (минимум 5 из 9).",
        TutorialVisual.BoardPreview
    ),
    TutorialStep(
        "Колода состоит из 5 карт. Перед матчем выберите колоду в разделе «Матч». В колоде не может быть дубликатов."
    ),
    TutorialStep(
        "Режимы игры различаются правилами захвата:\n\n• Обычный — базовые правила: ваше число > его число → захват.\n• Плюс — при равных суммах двух соприкасающихся сторон обе карты захватываются.\n• Комбо — захваченные карты атакуют соседей рекурсивно.\n• Элементальный — на клетках со стихией значения карты уменьшаются на 1.",
        TutorialVisual.GameModes
    ),
    TutorialStep(
        "Против бота можно играть в любое время — выберите «Играть с ботом» на экране матча. Сложность: лёгкий, средний, сложный."
    ),
    TutorialStep(
        "В PvP вы ищете соперника в режиме реального времени. Рейтинг меняется после каждой партии."
    ),
    TutorialStep(
        "Совет: ставьте карты так, чтобы сильные стороны смотрели на слабые стороны карт противника. Планируйте на несколько ходов вперёд!"
    ),
    TutorialStep(
        "Готовы попробовать? Нажмите «Начать матч» — мы запустим учебный матч против бота."
    )
)

@HiltViewModel
class TutorialViewModel @Inject constructor(
    private val setTutorialCompletedUseCase: SetTutorialCompletedUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TutorialUiState())
    val uiState: StateFlow<TutorialUiState> = _uiState.asStateFlow()

    fun nextStep() {
        val state = _uiState.value
        if (state.currentStep < state.steps.size - 1) {
            _uiState.value = state.copy(currentStep = state.currentStep + 1)
        }
    }

    fun prevStep() {
        val state = _uiState.value
        if (state.currentStep > 0) {
            _uiState.value = state.copy(currentStep = state.currentStep - 1)
        }
    }

    fun completeTutorial() {
        setTutorialCompletedUseCase()
    }
}
