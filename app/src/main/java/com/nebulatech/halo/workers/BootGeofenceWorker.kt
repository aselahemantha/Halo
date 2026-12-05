package com.nebulatech.halo.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nebulatech.halo.data.repository.UserPreferencesRepository
import com.nebulatech.halo.domain.GeofenceManager
import com.nebulatech.halo.domain.repository.AlarmRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

@HiltWorker
class BootGeofenceWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: AlarmRepository,
    private val geofenceManager: GeofenceManager,
    private val userPreferencesRepository: UserPreferencesRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            if (userPreferencesRepository.isAllPaused.first()) {
                return Result.success()
            }
            val alarms = repository.getActiveAlarms().firstOrNull() ?: emptyList()
            for (alarm in alarms) {
                geofenceManager.addGeofenceSafely(alarm)
            }
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
