package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object ShareUtils {

    /**
     * Shares broadcast news or channel text directly to Facebook if installed,
     * otherwise falls back to the Android system share sheet (and copies text to clipboard
     * for easy pasting into Facebook posts/captions since Facebook blocks pre-filled text).
     */
    fun shareToFacebook(context: Context, text: String, shareUrl: String? = null) {
        copyToClipboard(context, text)

        val fbIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.facebook.katana")
            putExtra(Intent.EXTRA_TEXT, buildString {
                append(text)
                if (!shareUrl.isNullOrBlank()) {
                    append("\n\n")
                    append(shareUrl)
                }
            })
        }

        val launchedFb = runCatching {
            context.startActivity(fbIntent)
        }.isSuccess

        if (!launchedFb) {
            shareGeneral(context, text, shareUrl, chooserTitle = "ফেসবুক বা অন্য অ্যাপে শেয়ার করুন")
        } else {
            Toast.makeText(context, "টেক্সট কপি হয়েছে—ফেসবুকে পেস্ট করে পোস্ট করুন", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareGeneral(
        context: Context,
        text: String,
        shareUrl: String? = null,
        chooserTitle: String = "ঝিনাইগাতী টিভি শেয়ার করুন"
    ) {
        val payload = buildString {
            append(text)
            if (!shareUrl.isNullOrBlank()) {
                append("\n\n")
                append(shareUrl)
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, payload)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, chooserTitle))
        }
    }

    fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("ঝিনাইগাতী টিভি নিউজ", text))
    }

    fun openFacebookPageUrl(context: Context, url: String) {
        openExternalUrl(context, url)
    }

    fun openExternalUrl(context: Context, url: String) {
        val clean = url.trim()
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) return
        val ok = runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(clean)))
        }.isSuccess
        if (!ok) {
            Toast.makeText(context, "লিংকটি খোলার জন্য কোনো ব্রাউজার পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareToYouTubeOrCopy(context: Context, text: String, shareUrl: String? = null) {
        val fullText = buildString {
            append(text)
            if (!shareUrl.isNullOrBlank()) {
                append("\n\n")
                append(shareUrl)
            }
        }
        copyToClipboard(context, fullText)
        val ytIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.google.android.youtube")
            putExtra(Intent.EXTRA_TEXT, fullText)
        }
        val launched = runCatching { context.startActivity(ytIntent) }.isSuccess
        if (!launched) {
            shareGeneral(context, text, shareUrl, chooserTitle = "ইউটিউব বা অন্য অ্যাপে শেয়ার করুন")
        } else {
            Toast.makeText(context, "টেক্সট কপি হয়েছে—ইউটিউবে পোস্ট/লাইভে পেস্ট করুন", Toast.LENGTH_SHORT).show()
        }
    }

    fun openYouTubeGoLive(context: Context) {
        val studioIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://studio.youtube.com/channel/UC/livestreaming"))
        val launched = runCatching { context.startActivity(studioIntent) }.isSuccess
        if (!launched) {
            openExternalUrl(context, "https://www.youtube.com")
        }
    }

    fun openFacebookLive(context: Context) {
        val fbLiveIntent = Intent(Intent.ACTION_VIEW, Uri.parse("fb://composer"))
        val launched = runCatching { context.startActivity(fbLiveIntent) }.isSuccess
        if (!launched) {
            openExternalUrl(context, "https://www.facebook.com/live/producer")
        }
    }

    fun shareReporterDispatch(context: Context, text: String, shareUrl: String? = null) {
        val fullText = buildString {
            append(text)
            if (!shareUrl.isNullOrBlank()) {
                append("\n\n")
                append(shareUrl)
            }
        }
        copyToClipboard(context, fullText)
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.whatsapp")
            putExtra(Intent.EXTRA_TEXT, fullText)
        }
        val launched = runCatching { context.startActivity(waIntent) }.isSuccess
        if (!launched) {
            shareGeneral(context, text, shareUrl, chooserTitle = "নিউজরুমে / সাংবাদিক গ্রুপে পাঠান")
        }
    }

    /**
     * Extracts an 11-character YouTube video ID from common YouTube watch, live,
     * short, shorts, and embed URLs, or returns the raw ID if valid.
     */
    fun extractYouTubeVideoId(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        if (Regex("^[A-Za-z0-9_-]{11}$").matches(trimmed)) return trimmed
        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return null
        val host = uri.host?.lowercase().orEmpty()
        return when {
            host.contains("youtu.be") -> uri.lastPathSegment?.takeIf { Regex("^[A-Za-z0-9_-]{11}$").matches(it) }
            host.contains("youtube.com") || host.contains("youtube-nocookie.com") -> {
                uri.getQueryParameter("v")?.takeIf { Regex("^[A-Za-z0-9_-]{11}$").matches(it) }
                    ?: run {
                        val segments = uri.pathSegments
                        val idx = segments.indexOfFirst { it == "live" || it == "embed" || it == "shorts" }
                        if (idx >= 0 && idx + 1 < segments.size) {
                            segments[idx + 1].takeIf { Regex("^[A-Za-z0-9_-]{11}$").matches(it) }
                        } else null
                    }
            }
            else -> null
        }
    }
}
