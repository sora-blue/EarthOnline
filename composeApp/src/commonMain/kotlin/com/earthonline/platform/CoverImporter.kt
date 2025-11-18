package com.earthonline.platform

import androidx.compose.runtime.staticCompositionLocalOf

interface CoverImporter {
    suspend fun pickImageBase64(): String?
}

object EmptyCoverImporter : CoverImporter {
    override suspend fun pickImageBase64(): String? = null
}

val LocalCoverImporter = staticCompositionLocalOf<CoverImporter> { EmptyCoverImporter }

