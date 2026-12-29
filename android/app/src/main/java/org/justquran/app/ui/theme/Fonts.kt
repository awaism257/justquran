package org.justquran.app.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.em

class AppFonts(
    val arabic: FontFamily,
    val arabicAmiri: FontFamily,
    val urdu: FontFamily,
    val serif: FontFamily,
    val naskh: FontFamily
)

private val HONORIFIC_CHARS = charArrayOf('\uFD40', '\uFD41', '\uFDFA')
private var cached: AppFonts? = null

/** Straight from the app's assets: a copy in the cache folder can be cleared while the app is running. */
private fun assetFont(context: Context, name: String): Font = Font("fonts/$name", context.assets)

fun loadAppFonts(context: Context): AppFonts {
    cached?.let { return it }
    val appContext = context.applicationContext
    val indoPak = assetFont(appContext, "digitalkhatt-indopak-v3.otf")
    val amiri = assetFont(appContext, "amiri-quran.ttf")
    val nastaliq = assetFont(appContext, "nastaliq.ttf")
    val notoNaskh = assetFont(appContext, "noto-naskh.ttf")

    val fonts = AppFonts(
        arabic = FontFamily(indoPak, amiri),
        arabicAmiri = FontFamily(amiri),
        urdu = FontFamily(nastaliq),
        serif = FontFamily.Serif,
        naskh = FontFamily(notoNaskh)
    )
    cached = fonts
    return fonts
}

@Composable
fun rememberAppFonts(): AppFonts {
    val context = LocalContext.current
    return remember(context) {
        loadAppFonts(context)
    }
}

fun withHonorifics(text: String, honorificFont: FontFamily): AnnotatedString {
    var hasHonorific = false
    for (i in 0 until text.length) {
        if (text[i] in HONORIFIC_CHARS) {
            hasHonorific = true
            break
        }
    }
    if (!hasHonorific) {
        return AnnotatedString(text)
    }

    val spanStyle = SpanStyle(
        fontSize = 0.9.em,
        fontFamily = honorificFont
    )
    val builder = AnnotatedString.Builder()
    for (i in 0 until text.length) {
        val c = text[i]
        if (c in HONORIFIC_CHARS) {
            builder.pushStyle(spanStyle)
            builder.append(c)
            builder.pop()
        } else {
            builder.append(c)
        }
    }
    return builder.toAnnotatedString()
}
