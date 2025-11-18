package com.earthonline.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RichTextBlock(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val paragraphs = markdown.split("\n\n")
    Column(modifier = modifier.fillMaxWidth()) {
        paragraphs.forEach { raw ->
            val block = raw.trim()
            when {
                block.startsWith("###") -> SubHeading(block.removePrefix("###").trim())
                block.startsWith("##") -> Heading(block.removePrefix("##").trim())
                block.trimStart().startsWith("-") -> BulletList(block)
                block.trimStart().startsWith(">") -> Quote(block.removePrefix(">"))
                else -> Paragraph(block)
            }
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun SubHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(vertical = 6.dp)
    )
}

@Composable
private fun Paragraph(text: String) {
    Text(
        text = text.trim(),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun BulletList(raw: String) {
    val items = raw.lines().map { it.removePrefix("-").trim() }
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        items.forEach {
            Text("• $it", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun Quote(text: String) {
    Surface(
        tonalElevation = 4.dp,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = text.trim(),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

