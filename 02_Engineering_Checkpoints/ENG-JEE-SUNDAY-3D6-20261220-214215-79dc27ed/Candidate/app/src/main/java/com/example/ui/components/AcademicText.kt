package com.example.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em

private val scriptAtom = Regex("[+−-]?(?:[0-9]+|[\\p{L}])")
private val superscript = SpanStyle(fontSize = 0.72.em, baselineShift = BaselineShift.Superscript)
private val subscript = SpanStyle(fontSize = 0.72.em, baselineShift = BaselineShift.Subscript)

internal fun academicNotation(source: String): AnnotatedString = buildAnnotatedString {
    val text = source.replace("<=>", "⇌")
    fun appendNotation(start: Int, end: Int, depth: Int) {
        var i = start
        while (i < end) {
            val marker = text[i]
            val base = text.getOrNull(i - 1)
            if (depth < 8 && (marker == '^' || marker == '_') &&
                base != null && (base.isLetterOrDigit() || base in ")]}|′")) {
                val next = i + 1
                val open = text.getOrNull(next)
                val close = when (open) { '(' -> ')'; '{' -> '}'; else -> null }
                var bodyStart = next
                var bodyEnd = next
                var after = next
                if (close != null && next < end) {
                    var nesting = 1
                    var j = next + 1
                    while (j < end && text[j] != '\n') {
                        if (text[j] == open) nesting++
                        if (text[j] == close) nesting--
                        if (nesting == 0) {
                            bodyStart = next + 1
                            bodyEnd = j
                            after = j + 1
                            break
                        }
                        j++
                    }
                } else if (next < end) {
                    val atom = scriptAtom.matchAt(text, next)
                    if (atom != null && atom.range.last < end) {
                        bodyEnd = atom.range.last + 1
                        after = bodyEnd
                        // Allow multi-letter subscripts used by thermodynamic and equilibrium constants.
                        if (marker == '_' && text[next].isLetter()) {
                            while (bodyEnd < end && text[bodyEnd].isLetterOrDigit()) bodyEnd++
                            after = bodyEnd
                        }
                    }
                }
                if (bodyEnd > bodyStart) {
                    withStyle(if (marker == '^') superscript else subscript) {
                        appendNotation(bodyStart, bodyEnd, depth + 1)
                    }
                    i = after
                    continue
                }
            }
            append(marker)
            i++
        }
    }
    appendNotation(0, text.length, 0)
}

@Composable
internal fun AcademicText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
    style: TextStyle = LocalTextStyle.current
) {
    val annotated = remember(text) { academicNotation(text) }
    Text(annotated, modifier = modifier, color = color, fontSize = fontSize, fontWeight = fontWeight,
        lineHeight = lineHeight, overflow = overflow, maxLines = maxLines, style = style)
}
