package com.fernandez.shopapp.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Base = TextStyle(fontFamily = FontFamily.SansSerif)

val Typography = Typography(
    displayMedium  = Base.copy(fontSize = 40.sp, fontWeight = FontWeight.Bold, lineHeight = 46.sp),
    headlineMedium = Base.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp),
    headlineSmall  = Base.copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold, lineHeight = 30.sp),
    titleLarge     = Base.copy(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp),
    titleMedium    = Base.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
    bodyLarge      = Base.copy(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium     = Base.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall      = Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge     = Base.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    labelSmall     = Base.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
)
