package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.CurrentSeason
import com.prod.prodfinal.domain.model.SeasonTask
import kotlinx.coroutines.flow.Flow

interface SeasonRepository {
    fun getSeasonTasks(): Flow<List<SeasonTask>>
    suspend fun completeTask(taskId: String): Result<Int>
    suspend fun getCurrentSeason(): CurrentSeason?
}
