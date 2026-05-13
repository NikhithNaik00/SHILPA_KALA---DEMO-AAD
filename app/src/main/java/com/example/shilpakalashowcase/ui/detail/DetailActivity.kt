package com.example.shilpakalashowcase.ui.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.lifecycle.lifecycleScope
import androidx.palette.graphics.Palette
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.shilpakalashowcase.R
import com.example.shilpakalashowcase.data.HeritageEntry
import com.example.shilpakalashowcase.databinding.ActivityDetailBinding
import com.example.shilpakalashowcase.repository.FavoriteStore
import com.example.shilpakalashowcase.repository.HeritageRepository
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var favoriteStore: FavoriteStore
    private val repository = HeritageRepository.instance
    private var entry: HeritageEntry? = null
    private var imageTarget: CustomTarget<Bitmap>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        favoriteStore = FavoriteStore(this)

        val transitionName = intent.getStringExtra(EXTRA_TRANSITION_NAME).orEmpty()
        ViewCompat.setTransitionName(binding.detailImage, transitionName)

        val entryId = intent.getStringExtra(EXTRA_ENTRY_ID)
        if (entryId == null) {
            finish()
            return
        }

        entry = repository.getEntry(entryId)
        entry?.let(::render)
        lifecycleScope.launch {
            repository.loadHeritage()
            repository.getEntry(entryId)?.let {
                entry = it
                render(it)
            }
        }
    }

    override fun onDestroy() {
        imageTarget?.let { Glide.with(this).clear(it) }
        super.onDestroy()
    }

    private fun render(item: HeritageEntry) = with(binding) {
        detailLocation.text = "${item.state} | ${item.district}"
        detailTitle.text = item.title
        detailSubtitle.text = item.subtitle
        styleValue.text = item.architecturalStyle
        dynastyValue.text = item.dynasty
        storyText.text = item.longDescription
        significanceText.text = item.significance
        coordinatesText.text = "${item.coordinatesLabel} | ${item.locationInfo}"
        updateFavoriteIcon(item)
        loadImageWithPalette(item.imageUrl)

        backButton.setOnClickListener { finishAfterTransition() }
        favoriteButton.setOnClickListener {
            favoriteStore.toggle(item.id)
            updateFavoriteIcon(item)
        }
        whatsappButton.setOnClickListener { openWhatsApp(item) }
        sourceButton.setOnClickListener { openSource(item.sourceUrl) }
    }

    private fun loadImageWithPalette(url: String) {
        imageTarget?.let { Glide.with(this).clear(it) }
        imageTarget = object : CustomTarget<Bitmap>() {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                binding.detailImage.setImageBitmap(resource)
                Palette.from(resource).generate { palette ->
                    val muted = palette?.getDarkMutedColor(ContextCompat.getColor(this@DetailActivity, R.color.charcoal))
                        ?: ContextCompat.getColor(this@DetailActivity, R.color.charcoal)
                    window.statusBarColor = muted
                }
            }

            override fun onLoadCleared(placeholder: android.graphics.drawable.Drawable?) {
                binding.detailImage.setImageDrawable(placeholder)
            }
        }

        Glide.with(this)
            .asBitmap()
            .load(url)
            .placeholder(R.drawable.bg_placeholder)
            .error(R.drawable.ic_error_image)
            .into(imageTarget!!)
    }

    private fun updateFavoriteIcon(item: HeritageEntry) {
        val color = if (favoriteStore.isFavorite(item.id)) R.color.bronze_gold else R.color.ivory
        binding.favoriteButton.setColorFilter(ContextCompat.getColor(this, color))
    }

    private fun openWhatsApp(item: HeritageEntry) {
        val message = "Hello, I would like to enquire about ${item.title} at ${item.locationInfo}."
        val uri = Uri.parse("https://wa.me/?text=${Uri.encode(message)}")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.whatsapp_not_found, Toast.LENGTH_SHORT).show()
        }
    }

    private fun openSource(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    companion object {
        const val EXTRA_ENTRY_ID = "extra_entry_id"
        const val EXTRA_TRANSITION_NAME = "extra_transition_name"
    }
}
