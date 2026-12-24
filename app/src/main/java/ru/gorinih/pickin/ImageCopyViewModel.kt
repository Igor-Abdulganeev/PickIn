package ru.gorinih.pickin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.gorinih.pickin.data.parsers.InstagramHtmlParser
import ru.gorinih.pickin.data.parsers.models.CarouselSearchResult
import ru.gorinih.pickin.data.remote.WebLoader
import ru.gorinih.pickin.data.remote.models.DownloadState
import ru.gorinih.pickin.data.remote.models.NetworkResult
import ru.gorinih.pickin.data.storage.InstagramSessionManager
import ru.gorinih.pickin.data.storage.InstagramStorage
import ru.gorinih.pickin.data.storage.ShareManager
import ru.gorinih.pickin.data.storage.models.SavedFile
import ru.gorinih.pickin.domain.remote.StarterDownloadWorker
import ru.gorinih.pickin.domain.remote.UrlsFileHelper
import ru.gorinih.pickin.domain.storage.DataStoreRepository
import ru.gorinih.pickin.ui.models.EventImageCopy
import ru.gorinih.pickin.ui.models.MediaDownload
import ru.gorinih.pickin.ui.models.MediaItem
import ru.gorinih.pickin.ui.models.ResultMessage
import ru.gorinih.pickin.ui.models.ScreenBlocks
import ru.gorinih.pickin.ui.models.StatusJob
import ru.gorinih.pickin.ui.models.TypeDownload
import ru.gorinih.pickin.ui.models.TypeResult
import ru.gorinih.pickin.ui.models.UiState
import ru.gorinih.pickin.ui.models.toMediaItem
import kotlin.time.Duration.Companion.milliseconds

/**
 * Created by Igor Abdulganeev on 20.10.2026
 */

class ImageCopyViewModel(
    private val webLoader: WebLoader,
    private val parser: InstagramHtmlParser,
    private val storage: InstagramStorage,
    private val dataStore: DataStoreRepository,
    private val session: InstagramSessionManager,
    private val shareManager: ShareManager,
    private val downloader: StarterDownloadWorker,
    private val urlsFileHelper: UrlsFileHelper,
) : ViewModel() {

    var imageCopyState by mutableStateOf(
        UiState(
            result = ResultMessage(R.string.result_message_start, TypeResult.DONE),
            selectedList = emptyList<String>().toImmutableList(),
            downloadedList = emptyList<String>().toImmutableList(),
            isShare = shareManager.accessAllowed
        )
    )
        private set

    val coroutineExceptionHandler: CoroutineExceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            when (throwable) {
                is CancellationException -> throw throwable
                else -> {
                    println("Error coroutine $throwable")
                    imageCopyState = imageCopyState.copy(
                        result = ResultMessage(
                            R.string.result_message_error,
                            TypeResult.ERROR,
                            arrayOf(throwable.localizedMessage ?: "Unknown error")
                        ),
                        job = StatusJob.WAITING_JOB
                    )
                }
            }
        }
    private val mediaData: MutableList<MediaItem> = mutableListOf()
    private val selectedData: MutableList<String> = mutableListOf()
    private val sharedData: MutableMap<String, SavedFile> = mutableMapOf()
    private val downloadedData: MutableSet<String> = mutableSetOf()
    private var downloadingCount: Int = 0

    init {
        viewModelScope.launch(Dispatchers.Main + coroutineExceptionHandler) {
            session.restoreSession()
            dataStore.loadTypeDownload()
                .catch { }
                .onEach { value ->
                    imageCopyState = imageCopyState.copy(
                        selectedTypeDownload = TypeDownload.entries.firstOrNull { it.index == value }
                            ?: TypeDownload.MANUAL
                    )
                }.stateIn(viewModelScope)
            dataStore.loadMediaDownload()
                .catch { }
                .onEach { value ->
                    imageCopyState = imageCopyState.copy(
                        selectedMediaDownload = MediaDownload.entries.firstOrNull { it.index == value }
                            ?: MediaDownload.ALL
                    )
                }.stateIn(viewModelScope)
            dataStore.loadKeyAutoComplete()
                .catch { }
                .onEach { value ->
                    imageCopyState = imageCopyState.copy(
                        selectedAutoComplete = value
                    )
                }.stateIn(viewModelScope)
        }
    }

    fun onEvent(event: EventImageCopy) {
        when (event) {
            is EventImageCopy.OnChangeUrl -> onChangeUrl(event.newUrl, event.startIfPossibly)
            is EventImageCopy.OnChangeTypeDownload -> onChangeTypeDownload(event.index)
            is EventImageCopy.OnChangeMediaDownload -> onChangeMediaDownload(event.index)
            is EventImageCopy.OnChangeAutoComplete -> onChangeAutoComplete(event.value)
            is EventImageCopy.SelectData -> selectData(event.previewUrl)
            is EventImageCopy.ClearData -> clear(event.url)
            is EventImageCopy.GetPostData -> getPostData()
            is EventImageCopy.GetSelectedData -> getSelectedData()
            is EventImageCopy.RotateVisibilitySettings -> rotateVisibilitySettings()
            is EventImageCopy.RotateVisibilityHelp -> rotateVisibilityHelp()
            is EventImageCopy.RotateVisibilityPreview -> rotateVisibilityPreview()
            is EventImageCopy.RotateVisibilityInput -> rotateVisibilityInput()
            is EventImageCopy.ShareMedia -> shareData(event.url)
            is EventImageCopy.ClearCache -> clearCache()
        }
    }

    private fun clearCache() {
        storage.clearShare()
        urlsFileHelper.clear()
    }

    private fun shareData(url: String) {
        viewModelScope.launch(Dispatchers.Main.immediate + coroutineExceptionHandler) {
            val savedUri = sharedData[url]
            if (savedUri != null) {
                shareManager.shareMedia(
                    url = url,
                    contentUri = savedUri.uri,
                    typeMime = savedUri.type
                )
            } else {
                imageCopyState =
                    imageCopyState.copy(
                        job = StatusJob.SHARE_MEDIA,
                    )
                val downloaded = shareManager.getAndShareMedia(url = url)
                if (downloaded != null) sharedData[url] = downloaded
            }
            imageCopyState =
                imageCopyState.copy(
                    job = StatusJob.WAITING_JOB,
                )
        }
    }

    private fun onChangeUrl(newUrl: String, startIfPossibly: Boolean) {

        if (startIfPossibly) {
            if (imageCopyState.blocks[ScreenBlocks.INPUT] == true) rotateVisibilityInput()
            if (imageCopyState.blocks[ScreenBlocks.SETTINGS] == true) rotateVisibilitySettings()
            if (imageCopyState.blocks[ScreenBlocks.HELP] == true) rotateVisibilityHelp()
            clear(newUrl)
        } else {
            imageCopyState = imageCopyState.copy(url = newUrl)
        }
        viewModelScope.launch {
            /**
             * задержка нужно прочитать текущие настройки
             */
            delay(300.milliseconds)
            when {
                startIfPossibly && imageCopyState.selectedTypeDownload == TypeDownload.AUTO -> getPostData()
                startIfPossibly && imageCopyState.selectedTypeDownload == TypeDownload.MANUAL && imageCopyState.selectedAutoComplete -> getPostData()
            }
        }
    }

    private fun onChangeTypeDownload(index: Int) {
        viewModelScope.launch(Dispatchers.Main) {
            try {
                TypeDownload.entries.firstOrNull { it.index == index }?.let { type ->
                    dataStore.saveTypeDownload(type)
                }
            } catch (ex: CancellationException) {
                throw ex
            } catch (_: Throwable) {
            }
        }
    }

    private fun onChangeMediaDownload(index: Int) {
        viewModelScope.launch(Dispatchers.Main) {
            try {
                MediaDownload.entries.firstOrNull { it.index == index }?.let { media ->
                    dataStore.saveMediaDownload(media)
                }
            } catch (ex: CancellationException) {
                throw ex
            } catch (_: Throwable) {
            }
        }
    }

    private fun onChangeAutoComplete(value: Boolean) {
        viewModelScope.launch(Dispatchers.Main) {
            try {
                dataStore.saveKeyAutoComplete(value)
            } catch (ex: CancellationException) {
                throw ex
            } catch (_: Throwable) {
            }
        }
    }

    private fun rotateVisibilitySettings() {
        rotateVisibilityScreen(ScreenBlocks.SETTINGS)
    }

    private fun rotateVisibilityPreview() {
        rotateVisibilityScreen(ScreenBlocks.PREVIEW)
    }

    private fun rotateVisibilityHelp() {
        rotateVisibilityScreen(ScreenBlocks.HELP)
    }

    private fun rotateVisibilityInput() {
        rotateVisibilityScreen(ScreenBlocks.INPUT)
    }

    private fun selectData(previewUrl: String) {
        when (selectedData.contains(previewUrl)) {
            true -> selectedData.remove(previewUrl)
            false -> selectedData.add(previewUrl)
        }
        imageCopyState = imageCopyState.copy(
            selectedList = selectedData.toImmutableList()
        )
    }

    private fun clear(url: String) {
        mediaData.clear()
        selectedData.clear()
        sharedData.clear()
        downloadedData.clear()
        imageCopyState = imageCopyState.copy(
            url = url,
            job = StatusJob.WAITING_JOB,
            result = ResultMessage(R.string.result_message_start, TypeResult.DONE),
            listMedia = emptyList(),
            selectedList = emptyList<String>().toImmutableList()
        )
    }

    private fun getSelectedData() {
        viewModelScope.launch(Dispatchers.IO + coroutineExceptionHandler) {
            val listOfMedia: List<String> =
                mediaData.filter { media -> media.previewUrl in selectedData && downloadedData.firstOrNull { media.previewUrl == it } == null }
                    .map { it.mediaUrl }
            if (listOfMedia.isNotEmpty())
                getMediaData(listOfMedia)
        }
    }

    private fun getPostData() {
        if (imageCopyState.url.isNotBlank()) {
            mediaData.clear()
            selectedData.clear()
            sharedData.clear()
            storage.clearShare()
            downloadedData.clear()
            imageCopyState =
                imageCopyState.copy(
                    job = StatusJob.DOWNLOAD_POST,
                    result = ResultMessage(
                        R.string.result_message_download_post,
                        TypeResult.DONE
                    ),
                    listMedia = emptyList(),
                    selectedList = emptyList<String>().toImmutableList()
                )
            viewModelScope.launch(Dispatchers.IO + coroutineExceptionHandler) {
                try {
                    when (val result = webLoader.loadPage(url = imageCopyState.url)) {
                        is NetworkResult.Timeout -> {
                            imageCopyState =
                                imageCopyState.copy(
                                    result = ResultMessage(
                                        R.string.result_message_error_time,
                                        TypeResult.ERROR
                                    )
                                )
                        }

                        is NetworkResult.Error -> {
                            val errorId: Int = when {
                                result.errorMessage?.contains("CLEARTEXT") == true -> R.string.result_message_error_url
                                else -> R.string.result_message_error
                            }
                            imageCopyState =
                                imageCopyState.copy(
                                    result = ResultMessage(
                                        errorId,
                                        TypeResult.ERROR,
                                        arrayOf(result.errorMessage ?: "")
                                    )
                                )
                        }

                        is NetworkResult.Success -> {
                            imageCopyState = imageCopyState.copy(
                                job = StatusJob.RESEARCH,
                                result = ResultMessage(
                                    R.string.result_message_looking_for_media,
                                    TypeResult.WORK
                                )
                            )
                            val page = result.data
                            // Передаём HTML в парсер.
                            // storage.saveHtmlToFile(page.html) // TODO сохранить страничку если надо

                            val postJson =
                                parser.parsePost(url = imageCopyState.url, html = page.html)

                            when (postJson) {
                                CarouselSearchResult.NotFound -> {
                                    imageCopyState =
                                        imageCopyState.copy(
                                            result = ResultMessage(
                                                R.string.result_message_not_founded_media,
                                                TypeResult.ERROR
                                            )
                                        )
                                }

                                CarouselSearchResult.AgeRestricted -> {
                                    imageCopyState =
                                        imageCopyState.copy(
                                            result = ResultMessage(
                                                R.string.result_message_adult,
                                                TypeResult.ERROR
                                            )
                                        )
                                }

                                is CarouselSearchResult.Found -> {
                                    mediaData.clear()
                                    mediaData.addAll(
                                        parser.parseCarousel(postJson.media)
                                            .map { it.toMediaItem() })
                                    imageCopyState =
                                        imageCopyState.copy(
                                            result = ResultMessage(
                                                R.string.result_message_founded_media,
                                                TypeResult.DONE,
                                                arrayOf(
                                                    "${mediaData.count()}",
                                                    "${mediaData.count { !it.isVideo }}",
                                                    "${mediaData.count { it.isVideo }}"
                                                )
                                            )
                                        )
                                    when (imageCopyState.selectedTypeDownload) {
                                        TypeDownload.AUTO -> getMediaData()
                                        TypeDownload.MANUAL -> {
                                            imageCopyState = imageCopyState.copy(
                                                listMedia = mediaData,
                                                blocks = imageCopyState.blocks.putting(
                                                    ScreenBlocks.PREVIEW, true
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        is NetworkResult.HttpError -> {
                            imageCopyState =
                                imageCopyState.copy(
                                    result = ResultMessage(
                                        R.string.result_message_error,
                                        TypeResult.ERROR,
                                        arrayOf(" ${result.errorCode} / ${result.errorMessage}"),
                                    )
                                )
                        }
                    }
                } finally {
                    imageCopyState =
                        imageCopyState.copy(job = StatusJob.WAITING_JOB)
                }
            }
        } else {
            imageCopyState =
                imageCopyState.copy(
                    result = ResultMessage(
                        R.string.result_message_error_url,
                        TypeResult.ERROR
                    )
                )
        }
    }

    private fun rotateVisibilityScreen(screen: ScreenBlocks) {
        val visibility = imageCopyState.blocks[screen] ?: false
        imageCopyState = imageCopyState.copy(
            blocks = imageCopyState.blocks.putting(screen, !visibility)
        )
    }

    private suspend fun getMediaData() {
        val listOfMedia: List<String> = when (imageCopyState.selectedMediaDownload) {
            MediaDownload.ALL -> mediaData.map { it.mediaUrl }
            MediaDownload.IMAGE -> mediaData.filter { !it.isVideo }.map { it.mediaUrl }
            MediaDownload.VIDEO -> mediaData.filter { it.isVideo }.map { it.mediaUrl }
        }
        if (listOfMedia.isNotEmpty())
            getMediaData(listOfMedia)
    }

    private suspend fun getMediaData(listUrl: List<String>) {
        if (downloadingCount == 0) imageCopyState =
            imageCopyState.copy(
                job = StatusJob.DOWNLOAD_MEDIA,
                result = ResultMessage(
                    R.string.result_message_downloaded_started,
                    TypeResult.WORK,
                )
            )

        downloader.startDownload(
            listUrl,
            mediaData.first().author,
            mediaData.first().nickName,
        ).collect { result ->
            when (result) {
                is DownloadState.Error -> {
                    downloadingCount = 0
                    imageCopyState = imageCopyState.copy(
                        result = ResultMessage(
                            R.string.result_message_error,
                            TypeResult.ERROR,
                            arrayOf(result.errorMessage ?: "Unknown error")
                        ),
                        job = StatusJob.WAITING_JOB
                    )
                }

                is DownloadState.Progress -> {
                    if (result.isDone) {
                        val previewDownloaded =
                            mediaData.firstOrNull { it.mediaUrl == result.url }?.previewUrl
                        if (previewDownloaded != null) downloadedData.add(previewDownloaded)
                        val all = urlsFileHelper.readUrls().count()
                        if (downloadingCount == 0 || downloadingCount < all) downloadingCount =
                            all + 1
                        val done = downloadingCount - all
                        imageCopyState =
                            imageCopyState.copy(
                                job = StatusJob.DOWNLOAD_MEDIA,
                                result = ResultMessage(
                                    R.string.result_message_founded,
                                    TypeResult.WORK,
                                    arrayOf("$downloadingCount", "$done")
                                ),
                                downloadedList = downloadedData.toImmutableList()
                            )
                    }
                }

                is DownloadState.Success -> {
                    val downloaded = result.files
                    val downloadedUrls = downloaded.filter { it.uri != null }.map { it.file }
                    val previewUrls =
                        mediaData.filter { it.mediaUrl in downloadedUrls }.map { it.previewUrl }
                    downloadedData.addAll(previewUrls)
                    downloaded.forEach {
                        if (it.uri != null) {
                            sharedData[it.file] = SavedFile(
                                uri = it.uri,
                                type = it.type
                            )
                        }
                    }
                    imageCopyState = imageCopyState.copy(
                        result = ResultMessage(
                            R.string.result_message_downloaded_background,
                            TypeResult.DONE
                        ),
                        job = StatusJob.WAITING_JOB,
                        downloadedList = downloadedData.toImmutableList()
                    )
                    downloadingCount = 0
                }
            }
        }
    }

    companion object {
        const val RESULT_KEY_FILE_URL = "inst.result.key.file.url"
        const val RESULT_KEY_FILE_IS_DONE = "inst.result.key.file.is.done"
        const val RESULT_DOWNLOAD_FILES = "inst.result.download.files"
    }
}