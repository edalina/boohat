package com.boohat.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.dp
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.TextHi

/**
 * The "Boo!hat" title. The "!" and the "h" share one stroke: the white bar and dot of the "!" are
 * also the stem of the "h", whose arch and leg are orange. "Boo!" reads in white, "hat" in orange.
 */
@Composable
fun BooHatWordmark(modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.headlineLarge) {
    val title = buildAnnotatedString {
        withStyle(SpanStyle(color = TextHi)) { append("Boo") }
        appendInlineContent(BANG_H, "!h")
        withStyle(SpanStyle(color = Accent)) { append("at") }
    }
    val glyph = InlineTextContent(
        // 22 × 24 design units at 32 units per em, sitting on the baseline like a letter.
        Placeholder(width = (24f / 32f).em, height = (24f / 32f).em, placeholderVerticalAlign = PlaceholderVerticalAlign.AboveBaseline),
    ) {
        val white = TextHi
        val orange = Accent
        val glyphVector = remember(white, orange) { bangH(white, orange) }
        Image(rememberVectorPainter(glyphVector), contentDescription = null, modifier = Modifier.fillMaxSize())
    }
    Text(
        title,
        modifier = modifier,
        style = style,
        fontWeight = FontWeight.Black,
        maxLines = 1,
        inlineContent = mapOf(BANG_H to glyph),
    )
}

private const val BANG_H = "bangH"

/** The joined "!h", in the theme's colours: drawn on a 24 × 24 grid (1 unit of side bearing on each side). */
private fun bangH(bang: Color, arch: Color): ImageVector {
    fun path(d: String) = PathParser().parsePathString(d).toNodes()
    return ImageVector.Builder("BangH", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(path("M3.6,0 h4.8 a0.6,0.6 0 0,1 0.6,0.6 v14.9 h-6 v-14.9 a0.6,0.6 0 0,1 0.6,-0.6 Z"), fill = SolidColor(bang))
        .addPath(path("M4.4,18 h3.2 a1.4,1.4 0 0,1 1.4,1.4 v3.2 a1.4,1.4 0 0,1 -1.4,1.4 h-3.2 a1.4,1.4 0 0,1 -1.4,-1.4 v-3.2 a1.4,1.4 0 0,1 1.4,-1.4 Z"), fill = SolidColor(bang))
        .addPath(
            path("M9,9.6 C10.6,7.3 12.5,6.5 14.6,6.5 C18.8,6.5 21,8.8 21,13 L21,24 L15,24 L15,13.6 C15,12.1 14.3,11.4 13.1,11.4 C11.6,11.4 10.1,12.4 9,14 Z"),
            fill = SolidColor(arch),
        )
        .build()
}
