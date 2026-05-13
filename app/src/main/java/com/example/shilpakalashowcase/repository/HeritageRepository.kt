package com.example.shilpakalashowcase.repository

import com.example.shilpakalashowcase.data.HeritageEntry
import com.example.shilpakalashowcase.data.HeritageSeedFactory
import com.example.shilpakalashowcase.network.NetworkModule
import com.example.shilpakalashowcase.network.WikipediaApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.URLEncoder

class HeritageRepository private constructor(
    private val api: WikipediaApiService
) {
    private val seeds: List<HeritageEntry> = HeritageSeedFactory.create()
    private var cachedEntries: List<HeritageEntry> = emptyList()

    suspend fun loadHeritage(forceRefresh: Boolean = false): List<HeritageEntry> = withContext(Dispatchers.IO) {
        if (cachedEntries.isNotEmpty() && !forceRefresh) return@withContext cachedEntries

        val semaphore = Semaphore(permits = 12)
        val enriched = withTimeoutOrNull(15000) {
            coroutineScope {
                seeds.map { seed ->
                    async {
                        semaphore.withPermit {
                            enrichFromWikimedia(seed)
                        }
                    }
                }.awaitAll()
            }
        } ?: seeds

        cachedEntries = enriched
        enriched
    }

    fun currentEntries(): List<HeritageEntry> {
        return cachedEntries.ifEmpty { seeds }
    }

    fun getEntry(id: String): HeritageEntry? {
        return currentEntries().firstOrNull { it.id == id }
            ?: seeds.firstOrNull { it.id == id }
    }

    fun search(entries: List<HeritageEntry>, query: String, filter: String): List<HeritageEntry> {
        val normalizedQuery = query.trim().lowercase()
        val normalizedFilter = filter.lowercase()

        return entries.filter { entry ->
            val matchesQuery = normalizedQuery.isBlank() || normalizedQuery in entry.searchableText()
            val matchesFilter = normalizedFilter == "all" || normalizedFilter in entry.searchableText()
            matchesQuery && matchesFilter
        }
    }

    private suspend fun enrichFromWikimedia(seed: HeritageEntry): HeritageEntry {
        return withTimeoutOrNull(6500) {
            runCatching {
                val response = api.getSummary(seed.wikiTitle.toEncodedWikiPath())
                val liveDescription = response.extract
                    ?.trim()
                    ?.takeIf { it.length > 80 }
                val image = response.originalimage?.source
                    ?: response.thumbnail?.source
                    ?: seed.imageUrl
                val source = response.contentUrls?.desktop?.page ?: seed.sourceUrl
                val mergedLong = if (liveDescription == null) {
                    seed.longDescription
                } else {
                    "$liveDescription\n\n${seed.longDescription}"
                }

                seed.copy(
                    shortDescription = liveDescription?.toShortDescription() ?: seed.shortDescription,
                    longDescription = mergedLong,
                    imageUrl = image,
                    sourceUrl = source,
                    isLive = liveDescription != null || image != seed.imageUrl
                )
            }.getOrDefault(seed)
        } ?: seed
    }

    private fun String.toEncodedWikiPath(): String {
        return URLEncoder.encode(replace(" ", "_"), "UTF-8").replace("+", "%20")
    }

    private fun String.toShortDescription(): String {
        return if (length <= 180) this else take(177).trimEnd() + "..."
    }

    companion object {
        val instance: HeritageRepository by lazy {
            HeritageRepository(NetworkModule.wikipediaApi)
        }
    }
}
