package com.example.shilpakalashowcase.data

data class HeritageEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val shortDescription: String,
    val longDescription: String,
    val state: String,
    val district: String,
    val architecturalStyle: String,
    val dynasty: String,
    val latitude: Double,
    val longitude: Double,
    val locationInfo: String,
    val category: String,
    val period: String,
    val significance: String,
    val wikiTitle: String,
    val imageUrl: String,
    val sourceUrl: String,
    val isLive: Boolean = false
) {
    val coordinatesLabel: String
        get() = "%.4f, %.4f".format(latitude, longitude)

    fun searchableText(): String = listOf(
        title,
        subtitle,
        shortDescription,
        state,
        district,
        architecturalStyle,
        dynasty,
        category,
        period,
        locationInfo
    ).joinToString(" ").lowercase()
}
