package ru.gorinih.pickin.data.remote

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import ru.gorinih.pickin.data.storage.models.MediaResult
import ru.gorinih.pickin.domain.remote.UrlsFileHelper
import java.io.File
import java.io.RandomAccessFile
import kotlin.io.readLines
import kotlin.io.readText
import kotlin.io.writeText
import kotlin.use

/**
 * Created by Igor Abdulganeev on 01.12.2026
 */

class UrlsFileHelperImpl(
    private val context: Context,
    private val json: Json
) : UrlsFileHelper {

    private val baseDir: File
        get() = context.filesDir
    private val urlsFile = AtomicFileController(
        baseDir = baseDir,
        fileName = DATA_FILE_NAME
    )
    private val resultFile = AtomicFileController(
        baseDir = baseDir,
        fileName = RESULT_FILE_NAME
    )

    override suspend fun appendUrls(newUrls: List<String>) {
        if (newUrls.isNotEmpty()) {
            urlsFile.inLock { targetFile ->
                val currentUrls = if (targetFile.exists()) {
                    targetFile.readLines().filter { it.isNotBlank() }.toSet()
                } else {
                    emptySet()
                }
                val addingUrls = newUrls.filter { it.isNotBlank() && it !in currentUrls }.distinct()
                if (addingUrls.isNotEmpty()) {
                    val allUrls = (currentUrls + addingUrls).toList()
                    urlsFile.writeAtomically(allUrls)
                }
            }
        }
    }

    override suspend fun readUrls(): List<String> = urlsFile.inLock { targetFile ->
        return@inLock if (!targetFile.exists()) emptyList()
        else targetFile.readLines().filter { it.isNotBlank() }
    }

    override suspend fun removeUrl(url: String) {
        urlsFile.inLock { targetFile ->
            if (targetFile.exists()) {
                val currentUrls = targetFile.readLines().filter { it.isNotBlank() }
                val updatedUrls = currentUrls.filterNot { it == url }

                if (updatedUrls.isEmpty()) {
                    targetFile.delete()
                } else {
                    urlsFile.writeAtomically(updatedUrls)
                }
            }
        }
    }

    override suspend fun saveResults(results: List<MediaResult>) {
        resultFile.inLock { _ ->
            val jsonData = json.encodeToString(results)
            resultFile.writeAtomically(listOf(jsonData))
        }
    }

    override suspend fun consumeResults(): List<MediaResult> = resultFile.inLock { targetFile ->
        return@inLock when (targetFile.exists()) {
            true -> {
                val rawJson = targetFile.readText()
                resultFile.clear()
                runCatching {
                    json.decodeFromString<List<MediaResult>>(
                        rawJson
                    )
                }.getOrDefault(emptyList())
            }

            false -> emptyList()
        }
    }

    override fun clear() {
        urlsFile.clear()
        resultFile.clear()
    }

    companion object {
        private const val DATA_FILE_NAME = "pending_urls.txt"
        private const val RESULT_FILE_NAME = "pending_result.txt"
    }
}

private class AtomicFileController(
    baseDir: File,
    fileName: String
) {
    private val mutex = Mutex()
    private var isRecovered = false
    private val targetFile: File = File(baseDir, fileName)

    private val tempFile: File = File(baseDir, "$fileName.tmp")

    private val lockFile: File = File(baseDir, "$fileName.lock")

    suspend fun <T> inLock(action: (targetFile: File) -> T): T = mutex.withLock {
        withContext(Dispatchers.IO) {
            RandomAccessFile(lockFile, "rw").use { raf ->
                raf.channel.lock().use {
                    if (!isRecovered) recoverTempIfNeeded()
                    action(targetFile)
                }
            }
        }
    }

    fun writeAtomically(lines: List<String>) {
        try {
            if (tempFile.exists()) {
                tempFile.delete()
            }
            tempFile.writeText(lines.joinToString(separator = "\n"))
            if (targetFile.exists()) {
                targetFile.delete()
            }
            tempFile.renameTo(targetFile)
        } catch (_: Throwable) {
        }
    }

    fun clear() {
        try {
            if (tempFile.exists()) {
                tempFile.delete()
            }
            if (targetFile.exists()) {
                targetFile.delete()
            }
        } catch (_: Throwable) {
        }
    }

    private fun recoverTempIfNeeded() {
        if (tempFile.exists()) {
            if (!targetFile.exists()) { // Краш случился между delete() и renameTo() — спасаем данные
                tempFile.renameTo(targetFile)
            } else { // Краш случился во время записи tempFile — удаляем недописанный мусор
                tempFile.delete()
            }
        }
        isRecovered = true
    }

}

