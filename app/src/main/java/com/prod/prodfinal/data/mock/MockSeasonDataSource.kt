package com.prod.prodfinal.data.mock

import com.prod.prodfinal.domain.model.SeasonTask
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockSeasonDataSource @Inject constructor() {

    private val seasonTasks = listOf(
        SeasonTask("task_1", "Победа в матче", "Выиграйте 1 матч", 50, false),
        SeasonTask("task_2", "Сыграйте 5 матчей", "Сыграйте 5 матчей за сезон", 100, false),
        SeasonTask("task_3", "Соберите колоду", "Создайте колоду из 5 карт", 75, true)
    )

    fun getSeasonTasks() = flowOf(seasonTasks)

    fun getTasksSnapshot(): List<SeasonTask> = seasonTasks

    suspend fun completeTask(taskId: String): Result<Int> {
        val task = seasonTasks.find { it.id == taskId } ?: return Result.failure(IllegalArgumentException("Unknown task"))
        return Result.success(task.rewardCoins)
    }
}
