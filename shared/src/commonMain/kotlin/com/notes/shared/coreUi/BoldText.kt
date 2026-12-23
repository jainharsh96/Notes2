package com.notes.shared.coreUi

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Bold is stored in the plain string as a zero-width character (U+2063) that switches bold on/off.
 * Text is bold when an odd number of markers precede it.
 */
internal object BoldText {
    const val MARKER = '\u2063'

    fun isBoldAtCursor(value: TextFieldValue): Boolean =
        value.text.take(value.selection.min).count { it == MARKER } % 2 == 1

    fun hasVisibleText(text: String): Boolean = text.any { it != MARKER }

    /** Flips bold for the selected text, or for whatever is typed next when nothing is selected. */
    fun toggle(value: TextFieldValue): TextFieldValue {
        val text = value.text
        var start = value.selection.min
        var end = value.selection.max
        while (start < end && text[start] == MARKER) start++
        while (end > start && text[end - 1] == MARKER) end--

        val markerBefore = text.getOrNull(start - 1) == MARKER
        val markerAfter = text.getOrNull(end) == MARKER
        return when {
            markerBefore && markerAfter -> TextFieldValue(
                text = text.removeRange(end, end + 1).removeRange(start - 1, start),
                selection = TextRange(start - 1, end - 1)
            )
            // Stepping over an adjacent marker is enough to leave or re-enter bold.
            start == end && markerAfter -> TextFieldValue(text, TextRange(start + 1))
            start == end && markerBefore -> TextFieldValue(text, TextRange(start - 1))
            // Always inserted as a pair so text after the cursor keeps its style.
            else -> TextFieldValue(
                text = text.substring(0, start) + MARKER + text.substring(start, end) + MARKER + text.substring(end),
                selection = TextRange(start + 1, end + 1)
            )
        }
    }

    /** Replaces the selection, keeping a marker if removing it would flip the style of the text that follows. */
    fun replaceSelection(value: TextFieldValue, replacement: String): TextFieldValue {
        val start = value.selection.min
        val end = value.selection.max
        val removedMarkers = value.text.substring(start, end).count { it == MARKER }
        val keptMarker = if (removedMarkers % 2 == 1) MARKER.toString() else ""
        return TextFieldValue(
            text = value.text.replaceRange(start, end, replacement + keptMarker),
            selection = TextRange(start + replacement.length)
        )
    }

    /** Deletes the visible character before the cursor, skipping over markers. */
    fun backspace(value: TextFieldValue): TextFieldValue {
        if (!value.selection.collapsed) return replaceSelection(value, "")

        var end = value.selection.min
        while (end > 0 && value.text[end - 1] == MARKER) end--
        if (end == 0) return value

        val text = value.text.removeRange(end - 1, end)
        val cursor = value.selection.min - 1
        val isEmptyPair = end < value.selection.min &&
            text.getOrNull(cursor - 1) == MARKER && text.getOrNull(cursor - 2) == MARKER
        return if (isEmptyPair) {
            TextFieldValue(text.removeRange(cursor - 2, cursor), TextRange(cursor - 2))
        } else {
            TextFieldValue(text, TextRange(cursor))
        }
    }

    /** True when a system keyboard backspace removed only an invisible marker. */
    fun isMarkerBackspace(old: TextFieldValue, new: TextFieldValue): Boolean {
        val cursor = old.selection.min
        return old.selection.collapsed &&
            old.text.getOrNull(cursor - 1) == MARKER &&
            new.selection == TextRange(cursor - 1) &&
            new.text == old.text.removeRange(cursor - 1, cursor)
    }
}

/** Renders [BoldText] markers as bold on top of [base]. Markers are zero-width, so offsets are unchanged. */
internal class BoldVisualTransformation(private val base: VisualTransformation) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val transformed = base.filter(text)
        val styled = buildAnnotatedString {
            append(transformed.text)
            var index = 0
            transformed.text.text.split(BoldText.MARKER).forEachIndexed { i, segment ->
                if (i % 2 == 1 && segment.isNotEmpty()) {
                    addStyle(SpanStyle(fontWeight = FontWeight.Bold), index, index + segment.length)
                }
                index += segment.length + 1
            }
        }
        return TransformedText(styled, transformed.offsetMapping)
    }
}
