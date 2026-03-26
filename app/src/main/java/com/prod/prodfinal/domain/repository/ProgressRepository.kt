package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.Progress
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    fun getProgress(): Flow<Progress>
}
