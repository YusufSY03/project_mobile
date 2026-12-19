package com.example.yusufsy_3tib.util

import android.content.Context
import android.content.Intent
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.detail.DetailActivity

object Navigasi {
    fun bukaDetail(context: Context, destinasi: Destinasi) {
        val intent = Intent(context, DetailActivity::class.java)
        intent.putExtra(Konstanta.EXTRA_SLUG, destinasi.slug)
        context.startActivity(intent)
    }
}
