package com.example.shilpakalashowcase.ui.map

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.view.View
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.shilpakalashowcase.R
import com.example.shilpakalashowcase.data.HeritageEntry
import com.example.shilpakalashowcase.databinding.FragmentMapBinding
import com.example.shilpakalashowcase.repository.HeritageRepository
import com.example.shilpakalashowcase.ui.detail.DetailActivity
import com.example.shilpakalashowcase.util.loadHeritageImage
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.launch

class HeritageMapFragment : Fragment(R.layout.fragment_map), OnMapReadyCallback {
    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private val repository = HeritageRepository.instance
    private var googleMap: GoogleMap? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMapBinding.bind(view)
        val mapFragment = childFragmentManager.findFragmentById(R.id.googleMapContainer) as? SupportMapFragment
            ?: SupportMapFragment.newInstance().also {
                childFragmentManager
                    .beginTransaction()
                    .replace(R.id.googleMapContainer, it)
                    .commitNow()
            }
        mapFragment.getMapAsync(this)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isCompassEnabled = true
        map.uiSettings.isMapToolbarEnabled = true
        map.setMinZoomPreference(4f)
        map.setInfoWindowAdapter(HeritageInfoWindowAdapter(requireContext()))
        map.setOnMarkerClickListener { marker ->
            val entry = marker.tag as? HeritageEntry ?: return@setOnMarkerClickListener false
            showPreview(entry)
            marker.showInfoWindow()
            map.animateCamera(CameraUpdateFactory.newLatLng(marker.position))
            true
        }
        map.setOnInfoWindowClickListener { marker ->
            val entry = marker.tag as? HeritageEntry ?: return@setOnInfoWindowClickListener
            openDetail(entry)
        }
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(15.4, 77.6), 5.0f))
        loadMarkers()
    }

    private fun loadMarkers() {
        viewLifecycleOwner.lifecycleScope.launch {
            val entries = runCatching { repository.loadHeritage() }
                .getOrElse { repository.currentEntries() }
            addMarkers(entries)
        }
    }

    private fun addMarkers(entries: List<HeritageEntry>) {
        val map = googleMap ?: return
        val icon = bitmapDescriptorFromVector(R.drawable.ic_map_marker)
        map.clear()
        entries.forEachIndexed { index, entry ->
            val offset = ((index % 7) - 3) * 0.0025
            val marker = map.addMarker(
                MarkerOptions()
                    .position(LatLng(entry.latitude + offset, entry.longitude - offset))
                    .title(entry.title)
                    .snippet("${entry.state} | ${entry.architecturalStyle}")
                    .icon(icon)
                    .anchor(0.5f, 1f)
            )
            marker?.tag = entry
        }
        binding.mapCountText.text = "${entries.size} live heritage markers across India"
    }

    private fun showPreview(entry: HeritageEntry) = with(binding) {
        mapPreviewPanel.visibility = View.VISIBLE
        mapPreviewImage.loadHeritageImage(entry.imageUrl)
        mapPreviewTitle.text = entry.title
        mapPreviewLocation.text = "${entry.state} | ${entry.district} | ${entry.coordinatesLabel}"
        mapPreviewDescription.text = entry.shortDescription
        mapPreviewPanel.setOnClickListener { openDetail(entry) }
    }

    private fun openDetail(entry: HeritageEntry) {
        startActivity(Intent(requireContext(), DetailActivity::class.java).apply {
            putExtra(DetailActivity.EXTRA_ENTRY_ID, entry.id)
        })
    }

    private fun bitmapDescriptorFromVector(@DrawableRes vectorResId: Int): BitmapDescriptor {
        val drawable = ContextCompat.getDrawable(requireContext(), vectorResId)
            ?: return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_YELLOW)
        val width = 72
        val height = 72
        drawable.setBounds(0, 0, width, height)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.draw(canvas)
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }
}
