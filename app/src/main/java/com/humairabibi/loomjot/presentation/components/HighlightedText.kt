package com.humairabibi.loomjot.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.humairabibi.loomjot.presentation.theme.TextPrimary

@Composable
fun HighlightedText(
    text: String,
    query: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle.Default,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textDecoration: TextDecoration? = null
) {
    if (query.isBlank() || !text.contains(query, ignoreCase = true)) {
        Text(
            text = text,
            modifier = modifier,
            style = style.copy(textDecoration = textDecoration),
            maxLines = maxLines,
            overflow = overflow
        )
        return
    }

    val annotated = buildAnnotatedString {
        val queryLower = query.lowercase()
        val textLower = text.lowercase()
        var startIndex = 0

        while (startIndex < text.length) {
            val index = textLower.indexOf(queryLower, startIndex)
            if (index == -1) {
                append(text.substring(startIndex))
                break
            }

            if (index > startIndex) {
                append(text.substring(startIndex, index))
            }

            val endIndex = index + query.length
            val highlightStyle = SpanStyle(
                background = Color(0xFFFFEB3B).copy(alpha = 0.65f),
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            val spanStart = length
            append(text.substring(index, endIndex))
            addStyle(highlightStyle, spanStart, length)

            startIndex = endIndex
        }
    }

    Text(
        text = annotated,
        modifier = modifier,
        style = style.copy(textDecoration = textDecoration),
        maxLines = maxLines,
        overflow = overflow
    )
}
