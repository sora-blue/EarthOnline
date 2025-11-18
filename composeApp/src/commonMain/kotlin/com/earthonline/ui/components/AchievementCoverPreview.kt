package com.earthonline.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicTooltipState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.earthonline.data.imageBitmapFromBase64
import com.earthonline.model.AchievementCover
import com.earthonline.model.PresetCover
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@Composable
fun AchievementCoverPreview(
    cover: AchievementCover,
    modifier: Modifier = Modifier
) {
    val brush = remember(cover) { coverBrush(cover) }
    var nextModifier = modifier.clip(RoundedCornerShape(24.dp))
    if (cover is AchievementCover.Custom) {
        val bitmap = imageBitmapFromBase64(cover.base64)
        if (bitmap == null) {
            nextModifier = nextModifier.background(brush)
        } else {
            val backgroundPainter = BitmapPainter(bitmap)
            nextModifier = nextModifier.paint(painter = backgroundPainter, contentScale = ContentScale.Fit)
        }
    } else {
        nextModifier = nextModifier.background(brush)
    }

    Box(
        modifier = nextModifier

    ) {
        if (cover is AchievementCover.Custom) {
            Text(
                text = "已导入图案",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(
                        color = Color.Black.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    )
//                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 12.dp),
                textAlign = TextAlign.Center,
                color = Color.White,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun coverBrush(cover: AchievementCover): Brush = when (cover) {
    is AchievementCover.Preset -> when (cover.preset) {
        PresetCover.SUMMIT -> Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF2563EB)))
        PresetCover.OCEAN -> Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0EA5E9)))
        PresetCover.FOREST -> Brush.linearGradient(listOf(Color(0xFF064E3B), Color(0xFF34D399)))
        PresetCover.SKYLINE -> Brush.linearGradient(listOf(Color(0xFF312E81), Color(0xFFE0AFFF)))
        PresetCover.DESERT -> Brush.linearGradient(listOf(Color(0xFF78350F), Color(0xFFFBBF24)))
        PresetCover.LAB -> Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFFEC4899)))
    }

    is AchievementCover.Custom -> Brush.linearGradient(
        listOf(
            Color(0xFF94A3B8),
            Color(0xFFF1F5F9)
        )
    )
}



