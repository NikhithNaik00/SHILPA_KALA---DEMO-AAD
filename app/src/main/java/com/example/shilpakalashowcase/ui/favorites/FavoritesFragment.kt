package com.example.shilpakalashowcase.ui.favorites

import com.example.shilpakalashowcase.data.HeritageEntry
import com.example.shilpakalashowcase.ui.GalleryFragment

class FavoritesFragment : GalleryFragment() {
    override val eyebrow: String = "PERSONAL GALLERY"
    override val title: String = "Favorites"
    override val subtitle: String =
        "Your saved temples, sculptures, monuments and craft studies appear here."
    override val filters: List<String> = listOf(
        "All",
        "Hoysala",
        "Chola",
        "Vijayanagara",
        "Kakatiya",
        "Cave temples",
        "Kerala"
    )

    override fun prepareEntries(entries: List<HeritageEntry>): List<HeritageEntry> {
        return favoritesOnly(entries)
    }
}
