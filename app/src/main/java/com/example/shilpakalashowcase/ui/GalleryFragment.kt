package com.example.shilpakalashowcase.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.shilpakalashowcase.R
import com.example.shilpakalashowcase.data.HeritageEntry
import com.example.shilpakalashowcase.databinding.FragmentGalleryBinding
import com.example.shilpakalashowcase.repository.FavoriteStore
import com.example.shilpakalashowcase.repository.HeritageRepository
import com.example.shilpakalashowcase.ui.adapter.HeritageAdapter
import com.example.shilpakalashowcase.ui.detail.DetailActivity
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

abstract class GalleryFragment : Fragment(R.layout.fragment_gallery) {
    private var _binding: FragmentGalleryBinding? = null
    protected val binding get() = _binding!!

    private val repository = HeritageRepository.instance
    private lateinit var favoriteStore: FavoriteStore
    private lateinit var adapter: HeritageAdapter
    private var entries: List<HeritageEntry> = emptyList()
    private var selectedFilter = "All"

    abstract val eyebrow: String
    abstract val title: String
    abstract val subtitle: String
    abstract val filters: List<String>

    open fun prepareEntries(entries: List<HeritageEntry>): List<HeritageEntry> = entries

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentGalleryBinding.bind(view)
        favoriteStore = FavoriteStore(requireContext())
        adapter = HeritageAdapter(::openDetail)

        setupHeader()
        setupRecycler()
        setupFilters()
        loadEntries()
    }

    override fun onResume() {
        super.onResume()
        if (this::adapter.isInitialized && entries.isNotEmpty()) {
            applySearchAndFilter()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupHeader() = with(binding) {
        screenEyebrow.text = eyebrow
        screenTitle.text = title
        screenSubtitle.text = subtitle
        searchEditText.doAfterTextChanged { applySearchAndFilter() }
    }

    private fun setupRecycler() = with(binding.heritageRecyclerView) {
        layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        adapter = this@GalleryFragment.adapter
        setHasFixedSize(true)
    }

    @Suppress("DEPRECATION")
    private fun setupFilters() = with(binding.filterChipGroup) {
        removeAllViews()
        filters.forEachIndexed { index, label ->
            val chip = Chip(requireContext()).apply {
                id = View.generateViewId()
                text = label
                isCheckable = true
                isChecked = index == 0
                chipMinHeight = 36f
                chipBackgroundColor = colorStateList(R.color.chip_background_tint)
                setTextColor(colorStateList(R.color.chip_text_tint))
                chipStrokeColor = colorStateList(R.color.card_stroke)
                chipStrokeWidth = 1f
            }
            addView(chip)
        }
        setOnCheckedChangeListener { group, checkedId ->
            val checkedChip = group.findViewById<Chip>(checkedId)
            selectedFilter = checkedChip?.text?.toString() ?: "All"
            applySearchAndFilter()
        }
    }

    private fun loadEntries() {
        viewLifecycleOwner.lifecycleScope.launch {
            showLoading(true)
            entries = runCatching { repository.loadHeritage() }
                .getOrElse { repository.currentEntries() }
            showLoading(false)
            applySearchAndFilter()
        }
    }

    private fun applySearchAndFilter() {
        if (_binding == null) return
        val prepared = prepareEntries(entries)
        val filtered = repository.search(
            entries = prepared,
            query = binding.searchEditText.text?.toString().orEmpty(),
            filter = selectedFilter
        )
        adapter.submitList(filtered)
        binding.emptyTextView.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showLoading(isLoading: Boolean) = with(binding) {
        shimmerLayout.visibility = if (isLoading) View.VISIBLE else View.GONE
        heritageRecyclerView.visibility = if (isLoading) View.INVISIBLE else View.VISIBLE
        if (isLoading) shimmerLayout.startShimmer() else shimmerLayout.stopShimmer()
    }

    private fun openDetail(entry: HeritageEntry, imageView: ImageView) {
        val intent = Intent(requireContext(), DetailActivity::class.java).apply {
            putExtra(DetailActivity.EXTRA_ENTRY_ID, entry.id)
            putExtra(DetailActivity.EXTRA_TRANSITION_NAME, imageView.transitionName)
        }
        val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
            requireActivity(),
            imageView,
            imageView.transitionName
        )
        startActivity(intent, options.toBundle())
    }

    protected fun favoritesOnly(entries: List<HeritageEntry>): List<HeritageEntry> {
        val ids = favoriteStore.allIds()
        return entries.filter { it.id in ids }
    }

    private fun colorStateList(resourceId: Int): ColorStateList? {
        return ContextCompat.getColorStateList(requireContext(), resourceId)
    }
}
