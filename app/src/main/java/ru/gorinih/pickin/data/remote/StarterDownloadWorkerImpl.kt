package ru.gorinih.pickin.data.remote

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.transformWhile
import ru.gorinih.pickin.ImageCopyViewModel.Companion.RESULT_DOWNLOAD_FILES
import ru.gorinih.pickin.ImageCopyViewModel.Companion.RESULT_KEY_FILE_IS_DONE
import ru.gorinih.pickin.ImageCopyViewModel.Companion.RESULT_KEY_FILE_URL
import ru.gorinih.pickin.data.remote.models.DownloadState
import ru.gorinih.pickin.domain.remote.StarterDownloadWorker
import ru.gorinih.pickin.domain.remote.UrlsFileHelper

/**
 * Created by Igor Abdulganeev on 23.11.2026
 */

class StarterDownloadWorkerImpl(
    context: Context,
    private val urlsFileHelper: UrlsFileHelper
) : StarterDownloadWorker {
    private val workManager = WorkManager.getInstance(context)

    override suspend fun startDownload(
        urls: List<String>,
        authorName: String,
        authorNick: String
    ): Flow<DownloadState> {
        val listUrls = urls.map { "$authorName\u001F$authorNick\u001F$it" }
        urlsFileHelper.appendUrls(listUrls)

        val request = OneTimeWorkRequestBuilder<DownloadWorker>()
            .setConstraints(
                Constraints(
                    requiredNetworkType = NetworkType.CONNECTED
                )
            )
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()
        workManager.enqueueUniqueWork(
            request = request,
            uniqueWorkName = UNIQUE_WORK_NAME,
            existingWorkPolicy = ExistingWorkPolicy.KEEP
        )
        return workManager.getWorkInfosForUniqueWorkFlow(UNIQUE_WORK_NAME)
            .mapNotNull { workInfos ->
                workInfos.firstOrNull { !it.state.isFinished } ?: workInfos.lastOrNull()
            }
            .transformWhile { workInfo ->
                when (workInfo.state) {
                    WorkInfo.State.FAILED -> {
                        val message = workInfo.outputData.getString(RESULT_DOWNLOAD_FILES)
                            ?: "Unknown error download files."
                        emit(DownloadState.Error(message))
                        false
                    }

                    WorkInfo.State.RUNNING, WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> {
                        val fullUrl = workInfo.progress.getString(RESULT_KEY_FILE_URL)
                        val isDone = workInfo.progress.getBoolean(RESULT_KEY_FILE_IS_DONE, false)
                        if (!fullUrl.isNullOrEmpty()) {
                            val url = fullUrl.substringAfterLast("\u001F")
                            if (url.isNotEmpty()) emit(DownloadState.Progress(url, isDone))
                        }
                        true
                    }

                    WorkInfo.State.SUCCEEDED, WorkInfo.State.CANCELLED -> {
                        val listUrls = urlsFileHelper.consumeResults()
                        emit(DownloadState.Success(listUrls))
                        false
                    }
                }
            }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "media_download_queue"
        const val STATUS_NOTIFICATION_ID = 112001
    }
}