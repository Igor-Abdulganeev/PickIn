package ru.gorinih.pickin.data.remote

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import ru.gorinih.pickin.ImageCopyViewModel.Companion.RESULT_DOWNLOAD_FILES
import ru.gorinih.pickin.ImageCopyViewModel.Companion.RESULT_KEY_FILE_IS_DONE
import ru.gorinih.pickin.ImageCopyViewModel.Companion.RESULT_KEY_FILE_URL
import ru.gorinih.pickin.R
import ru.gorinih.pickin.data.remote.StarterDownloadWorkerImpl.Companion.STATUS_NOTIFICATION_ID
import ru.gorinih.pickin.data.storage.InstagramStorage
import ru.gorinih.pickin.data.storage.models.DownloadResult
import ru.gorinih.pickin.data.storage.models.MediaResult
import ru.gorinih.pickin.domain.remote.UrlsFileHelper

/**
 * Created by Igor Abdulganeev on 23.11.2026
 */

class DownloadWorker(
    private val context: Context,
    params: WorkerParameters,
    private val storage: InstagramStorage,
    private val urlsFileHelper: UrlsFileHelper,
) : CoroutineWorker(appContext = context, params = params) {
    override suspend fun doWork(): Result {
        val downloads = mutableListOf<MediaResult>()
        var countFiles = 0
        var countDownloaded = 0
        var countError = 0
        NotificationManagerCompat.from(context).cancel(STATUS_NOTIFICATION_ID)
        while (true) {
            val urls = urlsFileHelper.readUrls()
            countFiles += urls.count()
            var notifyMessage = context.getString(
                R.string.result_notification_files, countDownloaded.toString(),
                countFiles.toString(), countError.toString()
            )
            setForeground(
                showForegroundNotification(
                    context = context,
                    statusMessage = notifyMessage,
                    workId = id
                )
            )
            if (urls.isEmpty()) {
                val notifyMessage = context.getString(
                    R.string.result_notification_files, countDownloaded.toString(),
                    countFiles.toString(), countError.toString()
                )
                showStatusNotification(context = context, statusMessage = notifyMessage)
                break
            }

            try {
                for (fullUrl in urls) {
                    val names = fullUrl.substringBeforeLast("\u001F")
                    val author = names.substringBefore("\u001F")
                    val nick = names.substringAfter("\u001F")
                    val url = fullUrl.substringAfterLast("\u001F")

                    val result = storage.downloadFile(
                        url,
                        author,
                        nick
                    )
                    val isDone = result is DownloadResult.DownloadSuccess
                    val file: MediaResult =
                        when (result) {
                            is DownloadResult.DownloadCancel -> MediaResult(
                                file = url,
                                uri = null,
                                type = null
                            ).also {
                                countError += 1
                            }
                            is DownloadResult.DownloadError -> MediaResult(
                                file = url,
                                uri = null,
                                errorMessage = result.errorMessage ?: "",
                                type = null
                            ).also {
                                countError += 1
                            }

                            is DownloadResult.DownloadSuccess -> MediaResult(
                                file = url,
                                uri = result.fileUri,
                                type = result.fileType
                            ).also {
                                countDownloaded += 1
                            }
                        }
                    urlsFileHelper.removeUrl(fullUrl)
                    downloads.add(file)
                    notifyMessage = context.getString(
                        R.string.result_notification_files, countDownloaded.toString(),
                        countFiles.toString(), countError.toString()
                    )
                    setForeground(
                        showForegroundNotification(
                            context = context,
                            statusMessage = notifyMessage,
                            workId = id
                        )
                    )
                    setProgress(
                        workDataOf(
                            RESULT_KEY_FILE_URL to fullUrl,
                            RESULT_KEY_FILE_IS_DONE to isDone
                        )
                    )
                }
            } catch (ex: Throwable) {
                showStatusNotification(
                    context = context,
                    statusMessage = context.getString(
                        R.string.result_notification_error,
                        ex.localizedMessage
                    )
                )
                return Result.failure(
                    workDataOf(
                        RESULT_DOWNLOAD_FILES to ex.localizedMessage
                    )
                )
            }
        }
        urlsFileHelper.saveResults(downloads)
        val notifyMessage = context.getString(
            R.string.result_notification_files, countDownloaded.toString(),
            countFiles.toString(), countError.toString()
        )
        showStatusNotification(context = context, statusMessage = notifyMessage)
        return Result.success()
    }

    override suspend fun getForegroundInfo(): ForegroundInfo {
        val countFiles = 0 + urlsFileHelper.readUrls().count()
        val notifyMessage = context.getString(
            R.string.result_notification_files, "0",
            countFiles.toString(), "0"
        )
        return showForegroundNotification(
            context = context,
            statusMessage = notifyMessage,
            workId = id
        )
    }
}