package com.example.shilpakalashowcase.ui.heritage

import com.example.shilpakalashowcase.data.HeritageEntry
import com.example.shilpakalashowcase.ui.GalleryFragment

class HeritageFragment : GalleryFragment() {
    override val eyebrow: String = "REGIONAL COLLECTIONS"
    override val title: String = "Heritage by State"
    override val subtitle: String =
        "Browse temple architecture, palace craft, cave sculpture and living heritage across six cultural regions."
    override val filters: List<String> = listOf(
        "All",
        "Karnataka",
        "Tamil Nadu",
        "Kerala",
        "Andhra Pradesh",
        "Telangana",
        "Maharashtra"
    )

    override fun prepareEntries(entries: List<HeritageEntry>): List<HeritageEntry> {
        return entries.sortedWith(compareBy<HeritageEntry> { it.state }.thenBy { it.title })
    }
}
