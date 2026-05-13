package com.example.shilpakalashowcase.network

import com.google.gson.annotations.SerializedName

data class WikiSummaryResponse(
    val title: String?,
    val extract: String?,
    val thumbnail: WikiImage?,
    val originalimage: WikiImage?,
    @SerializedName("content_urls")
    val contentUrls: WikiContentUrls?
)

data class WikiImage(
    val source: String?
)

data class WikiContentUrls(
    val desktop: WikiDesktopUrl?
)

data class WikiDesktopUrl(
    val page: String?
)
