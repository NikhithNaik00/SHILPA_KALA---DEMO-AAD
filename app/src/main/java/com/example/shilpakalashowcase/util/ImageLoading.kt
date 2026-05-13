package com.example.shilpakalashowcase.util

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.shilpakalashowcase.R

fun ImageView.loadHeritageImage(url: String) {
    Glide.with(this)
        .load(url)
        .placeholder(R.drawable.bg_placeholder)
        .error(R.drawable.ic_error_image)
        .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
        .centerCrop()
        .transition(DrawableTransitionOptions.withCrossFade())
        .into(this)
}
