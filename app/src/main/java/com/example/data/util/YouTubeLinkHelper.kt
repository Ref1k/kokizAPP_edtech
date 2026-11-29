package com.example.data.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log

private const val YT_TAG = "YouTubeLinkHelper"

/**
 * Generates safe, crash-proof YouTube links sorted by popularity (view count)
 * for misconception topics in Eksiklerim without requiring an external API key.
 */
object YouTubeLinkHelper {

    fun buildQueryLabel(subject: String, topic: String, misconceptionName: String? = null): String {
        val base = buildString {
            if (subject.isNotBlank() && !topic.contains(subject, ignoreCase = true)) {
                append(subject.trim())
                append(" ")
            }
            append(topic.trim().ifBlank { "Konu Anlatımı" })
            if (!misconceptionName.isNullOrBlank()) {
                val shortConcept = misconceptionName.trim().take(48)
                append(" ")
                append(shortConcept)
            }
        }.trim()
        return "$base konu anlatımı soru çözümü"
    }

    /**
     * YouTube search URL with `sp=CAMSAhAB` (Video type, sorted by view count / popularity).
     */
    fun buildPopularSearchUrl(subject: String, topic: String, misconceptionName: String? = null): String {
        val query = buildQueryLabel(subject, topic, misconceptionName)
        return Uri.Builder()
            .scheme("https")
            .authority("www.youtube.com")
            .appendPath("results")
            .appendQueryParameter("search_query", query)
            .appendQueryParameter("sp", "CAMSAhAB")
            .build()
            .toString()
    }

    /**
     * Safely opens YouTube app or browser to the popular video results for the given topic.
     * Returns true if an activity handled the intent, false if no handler was found.
     */
    fun openPopularVideoForTopic(
        context: Context,
        subject: String,
        topic: String,
        misconceptionName: String? = null
    ): Boolean {
        val url = buildPopularSearchUrl(subject, topic, misconceptionName)
        val uri = Uri.parse(url)
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            Log.w(YT_TAG, "No activity available to open YouTube URL: $url", e)
            false
        } catch (e: Exception) {
            Log.w(YT_TAG, "Failed to open YouTube link safely", e)
            false
        }
    }
}
