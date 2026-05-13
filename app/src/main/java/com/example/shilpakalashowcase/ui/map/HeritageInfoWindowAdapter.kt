package com.example.shilpakalashowcase.ui.map

import android.content.Context
import android.view.LayoutInflater
import com.example.shilpakalashowcase.data.HeritageEntry
import com.example.shilpakalashowcase.databinding.MapInfoWindowBinding
import com.example.shilpakalashowcase.util.loadHeritageImage
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.Marker

class HeritageInfoWindowAdapter(context: Context) : GoogleMap.InfoWindowAdapter {
    private val binding = MapInfoWindowBinding.inflate(LayoutInflater.from(context))

    override fun getInfoWindow(marker: Marker): android.view.View? = null

    override fun getInfoContents(marker: Marker): android.view.View {
        val entry = marker.tag as? HeritageEntry
        if (entry != null) {
            binding.infoTitle.text = entry.title
            binding.infoLocation.text = "${entry.state} | ${entry.district}"
            binding.infoDescription.text = entry.shortDescription
            binding.infoImage.loadHeritageImage(entry.imageUrl)
        }
        return binding.root
    }
}
