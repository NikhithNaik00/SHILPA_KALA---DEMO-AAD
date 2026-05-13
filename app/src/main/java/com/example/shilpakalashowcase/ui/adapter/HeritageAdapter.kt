package com.example.shilpakalashowcase.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.shilpakalashowcase.data.HeritageEntry
import com.example.shilpakalashowcase.databinding.ItemHeritageCardBinding
import com.example.shilpakalashowcase.util.loadHeritageImage

class HeritageAdapter(
    private val onEntryClick: (HeritageEntry, ImageView) -> Unit
) : ListAdapter<HeritageEntry, HeritageAdapter.HeritageViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeritageViewHolder {
        val binding = ItemHeritageCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HeritageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HeritageViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class HeritageViewHolder(
        private val binding: ItemHeritageCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: HeritageEntry, position: Int) = with(binding) {
            val imageHeights = intArrayOf(178, 218, 196, 238, 188)
            heritageImage.layoutParams = heritageImage.layoutParams.apply {
                height = imageHeights[position % imageHeights.size].dp()
            }
            ViewCompat.setTransitionName(heritageImage, "heritage_image_${entry.id}")
            heritageImage.loadHeritageImage(entry.imageUrl)
            stateText.text = "${entry.state} | ${entry.district}"
            titleText.text = entry.title
            descriptionText.text = entry.shortDescription
            styleText.text = entry.architecturalStyle

            root.setOnClickListener { onEntryClick(entry, heritageImage) }
            exploreButton.setOnClickListener { onEntryClick(entry, heritageImage) }
        }

        private fun Int.dp(): Int {
            return (this * binding.root.resources.displayMetrics.density).toInt()
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<HeritageEntry>() {
        override fun areItemsTheSame(oldItem: HeritageEntry, newItem: HeritageEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: HeritageEntry, newItem: HeritageEntry): Boolean {
            return oldItem == newItem
        }
    }
}
