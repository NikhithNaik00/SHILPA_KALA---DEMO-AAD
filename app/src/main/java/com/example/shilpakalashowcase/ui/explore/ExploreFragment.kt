package com.example.shilpakalashowcase.ui.explore

import com.example.shilpakalashowcase.data.HeritageEntry
import com.example.shilpakalashowcase.ui.GalleryFragment

class ExploreFragment : GalleryFragment() {
    override val eyebrow: String = "SEARCH AND FILTER"
    override val title: String = "Explore Craft Lineages"
    override val subtitle: String =
        "Search by temple, sculpture, architecture style, dynasty, district, state or historical place."
    override val filters: List<String> = listOf(
        "All",
        "Halebeedu",
        "Belur",
        "Hampi",
        "Mahabalipuram",
        "Brihadeeswara",
        "Elephanta",
        "Badami",
        "Pattadakal",
        "Woodwork",
        "Bronze",
        "Fort"
    )

    override fun prepareEntries(entries: List<HeritageEntry>): List<HeritageEntry> {
        return entries.sortedByDescending { it.isLive }
    }
}
