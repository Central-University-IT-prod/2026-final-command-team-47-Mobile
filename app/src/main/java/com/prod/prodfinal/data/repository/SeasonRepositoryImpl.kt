package com.prod.prodfinal.data.repository

import com.prod.prodfinal.data.mock.MockSeasonDataSource
import com.prod.prodfinal.domain.model.CurrentSeason
import com.prod.prodfinal.domain.model.SeasonTask
import com.prod.prodfinal.domain.repository.SeasonRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SeasonRepositoryImpl @Inject constructor(
    private val mockDataSource: MockSeasonDataSource
) : SeasonRepository {

    override fun getSeasonTasks(): Flow<List<SeasonTask>> = mockDataSource.getSeasonTasks()

    override suspend fun completeTask(taskId: String): Result<Int> =
        mockDataSource.completeTask(taskId)

    override suspend fun getCurrentSeason(): CurrentSeason? = null
}
