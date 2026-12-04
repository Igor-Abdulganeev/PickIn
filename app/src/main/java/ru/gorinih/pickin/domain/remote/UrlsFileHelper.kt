package ru.gorinih.pickin.domain.remote

import ru.gorinih.pickin.data.storage.models.MediaResult

/**
 * Created by Igor Abdulganeev on 01.12.2026
 */

interface UrlsFileHelper {
    suspend fun appendUrls(newUrls: List<String>)
    suspend fun readUrls(): List<String>
    suspend fun removeUrl(url: String)

    suspend fun saveResults(results: List<MediaResult>)
    suspend fun consumeResults(): List<MediaResult>

    fun clear()
}
