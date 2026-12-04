package ru.gorinih.pickin.data.remote

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import ru.gorinih.pickin.ImageCopyViewModel.Companion.RESULT_DOWNLOAD_FILES
import ru.gorinih.pickin.ImageCopyViewModel.Companion.RESULT_KEY_FILE_IS_DONE
import ru.gorinih.pickin.ImageCopyViewModel.Companion.RESULT_KEY_FILE_URL
import ru.gorinih.pickin.data.storage.InstagramStorage
import ru.gorinih.pickin.data.storage.models.DownloadResult
import ru.gorinih.pickin.data.storage.models.MediaResult
import ru.gorinih.pickin.domain.remote.UrlsFileHelper

/**
 * Created by Igor Abdulganeev on 23.11.2026
 */

class DownloadWorker(
    context: Context,
    params: WorkerParameters,
    private val storage: InstagramStorage,
    private val urlsFileHelper: UrlsFileHelper,
) : CoroutineWorker(appContext = context, params = params) {
    override suspend fun doWork(): Result {
        val downloads = mutableListOf<MediaResult>()
        while (true) {
            val urls = urlsFileHelper.readUrls()
            if (urls.isEmpty()) break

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
                            )

                            is DownloadResult.DownloadError -> MediaResult(
                                file = url,
                                uri = null,
                                errorMessage = result.errorMessage ?: "",
                                type = null
                            )

                            is DownloadResult.DownloadSuccess -> MediaResult(
                                file = url,
                                uri = result.fileUri,
                                type = result.fileType
                            )
                        }
                    urlsFileHelper.removeUrl(fullUrl)
                    downloads.add(file)
                    setProgress(
                        workDataOf(
                            RESULT_KEY_FILE_URL to fullUrl,
                            RESULT_KEY_FILE_IS_DONE to isDone
                        )
                    )
                }
            } catch (ex: Throwable) {
                return Result.failure(
                    workDataOf(
                        RESULT_DOWNLOAD_FILES to ex.localizedMessage
                    )
                )
            }
        }
        urlsFileHelper.saveResults(downloads)
        return Result.success()
    }
}