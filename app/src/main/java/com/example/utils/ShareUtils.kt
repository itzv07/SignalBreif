package com.example.utils

import android.content.Context
import android.content.Intent
import com.example.domain.model.Article

fun shareArticle(context: Context, article: Article) {
    val shareText = """
        SignalBrief
        
        ${article.title}
        
        Why it matters:
        ${article.whyRead}
        
        Source: ${article.source}
        Read more at: ${article.url}
    """.trimIndent()

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share intelligence briefing")
    context.startActivity(shareIntent)
}
