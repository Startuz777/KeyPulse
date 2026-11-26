package com.ridmark.keypulse.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import com.ridmark.keypulse.data.repository.KeyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuotaCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): ListenableWorker.Result = withContext(Dispatchers.IO) {
        val db = KeyPulseDatabase.getInstance(applicationContext)
        val repo = KeyRepository(db.apiKeyDao(), OpenRouterApiClient())
        repo.refreshAll()
        ListenableWorker.Result.success()
    }
}