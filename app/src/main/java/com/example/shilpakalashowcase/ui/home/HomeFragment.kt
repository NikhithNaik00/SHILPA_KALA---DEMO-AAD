package com.example.shilpakalashowcase.ui.home

import com.example.shilpakalashowcase.ui.GalleryFragment

class HomeFragment : GalleryFragment() {
    override val eyebrow: String = "LIVE HERITAGE MUSEUM"
    override val title: String = "South Indian Temple Art"
    override val subtitle: String =
        "Hoysala, Chola, Vijayanagara, Kakatiya and cave sculpture collections refreshed from online cultural sources."
    override val filters: List<String> = listOf(
        "All",
        "Hoysala",
        "Vijayanagara",
        "Chola",
        "Kakatiya",
        "Dravidian",
        "Cave temples",
        "Stone carvings",
        "Bronze",
        "Kerala",
        "Maharashtra"
    )
}
