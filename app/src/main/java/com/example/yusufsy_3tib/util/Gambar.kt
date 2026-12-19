package com.example.yusufsy_3tib.util

import android.graphics.drawable.ColorDrawable
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.yusufsy_3tib.R

// Memuat gambar dari link dengan Glide. Selama memuat atau bila gagal, tampil kotak abu.
fun ImageView.muatGambar(url: String?) {
    val abu = ColorDrawable(ContextCompat.getColor(context, R.color.abu_placeholder))
    if (url.isNullOrBlank()) {
        setImageDrawable(abu)
        return
    }
    Glide.with(this)
        .load(url)
        .placeholder(abu)
        .error(abu)
        .centerCrop()
        .transition(DrawableTransitionOptions.withCrossFade(250))
        .into(this)
}
