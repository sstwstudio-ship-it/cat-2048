package com.sstwstudio.cat2048.ui

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.sstwstudio.cat2048.R

data class CatTier(
    val value: Int,
    val name: String,
    @DrawableRes val drawableRes: Int,
    val frameStart: Color,
    val frameEnd: Color,
    val edge: Color,
    val badgeStart: Color,
    val badgeEnd: Color,
    val badgeText: Color,
)

object CatTiers {
    val all: List<CatTier> = listOf(
        tier(
            value = 2,
            name = "奶貓",
            drawableRes = R.drawable.cat_2,
            frameStart = 0xFFD5E6EE,
            frameEnd = 0xFF9EC2D2,
            edge = 0xFF7EB0C6,
            badgeStart = 0xFFF4FBFD,
            badgeEnd = 0xFFD7EEF6,
            badgeText = 0xFF1C3C4A,
        ),
        tier(
            value = 4,
            name = "橘貓",
            drawableRes = R.drawable.cat_4,
            frameStart = 0xFFFFE0CC,
            frameEnd = 0xFFF3B48A,
            edge = 0xFFE99A6A,
            badgeStart = 0xFFFFF4EC,
            badgeEnd = 0xFFFFD2B4,
            badgeText = 0xFF7A3416,
        ),
        tier(
            value = 8,
            name = "三花貓",
            drawableRes = R.drawable.cat_8,
            frameStart = 0xFFFFCDB0,
            frameEnd = 0xFFFF9A62,
            edge = 0xFFF08448,
            badgeStart = 0xFFFFE6D4,
            badgeEnd = 0xFFFFBE96,
            badgeText = 0xFF7A2C10,
        ),
        tier(
            value = 16,
            name = "虎斑貓",
            drawableRes = R.drawable.cat_16,
            frameStart = 0xFFFFC48C,
            frameEnd = 0xFFF08A32,
            edge = 0xFFE07018,
            badgeStart = 0xFFFFE0BC,
            badgeEnd = 0xFFFFB15A,
            badgeText = 0xFF6A2C06,
        ),
        tier(
            value = 32,
            name = "白貓",
            drawableRes = R.drawable.cat_32,
            frameStart = 0xFFF6C56A,
            frameEnd = 0xFFE0922A,
            edge = 0xFFD07814,
            badgeStart = 0xFFFFE3A6,
            badgeEnd = 0xFFF0B04A,
            badgeText = 0xFF5C2C04,
        ),
        tier(
            value = 64,
            name = "黑貓",
            drawableRes = R.drawable.cat_64,
            frameStart = 0xFFFFB0A4,
            frameEnd = 0xFFE45A58,
            edge = 0xFFD13C44,
            badgeStart = 0xFFFFD0C8,
            badgeEnd = 0xFFFF8E86,
            badgeText = 0xFF5A1414,
        ),
        tier(
            value = 128,
            name = "暹羅貓",
            drawableRes = R.drawable.cat_128,
            frameStart = 0xFFFF8A3C,
            frameEnd = 0xFFD24512,
            edge = 0xFFC2340C,
            badgeStart = 0xFFF06A28,
            badgeEnd = 0xFFC24112,
            badgeText = 0xFFFFF8F4,
        ),
        tier(
            value = 256,
            name = "折耳貓",
            drawableRes = R.drawable.cat_256,
            frameStart = 0xFFE86A90,
            frameEnd = 0xFFB03068,
            edge = 0xFF9A2458,
            badgeStart = 0xFFD45278,
            badgeEnd = 0xFF9A2858,
            badgeText = 0xFFFFF7FA,
        ),
        tier(
            value = 512,
            name = "布偶貓",
            drawableRes = R.drawable.cat_512,
            frameStart = 0xFFC46AAA,
            frameEnd = 0xFF7A3278,
            edge = 0xFF642868,
            badgeStart = 0xFFA44E90,
            badgeEnd = 0xFF642868,
            badgeText = 0xFFFFF6FC,
        ),
        tier(
            value = 1024,
            name = "緬因貓",
            drawableRes = R.drawable.cat_1024,
            frameStart = 0xFFE06A40,
            frameEnd = 0xFF9A281C,
            edge = 0xFF7A160E,
            badgeStart = 0xFFC84830,
            badgeEnd = 0xFF7E1C14,
            badgeText = 0xFFFFF4EC,
        ),
        tier(
            value = 2048,
            name = "招財貓王",
            drawableRes = R.drawable.cat_2048,
            frameStart = 0xFFFFF0B8,
            frameEnd = 0xFFF0B020,
            edge = 0xFFE39A08,
            badgeStart = 0xFFFFF6D0,
            badgeEnd = 0xFFFFC83A,
            badgeText = 0xFF4A2A00,
        ),
    )

    private val byValue = all.associateBy { it.value }

    val values: Set<Int> = byValue.keys

    fun styleFor(value: Int): CatTier {
        byValue[value]?.let { return it }
        val top = byValue.getValue(2048)
        return top.copy(value = value, name = value.toString())
    }

    private fun tier(
        value: Int,
        name: String,
        drawableRes: Int,
        frameStart: Long,
        frameEnd: Long,
        edge: Long,
        badgeStart: Long,
        badgeEnd: Long,
        badgeText: Long,
    ) = CatTier(
        value = value,
        name = name,
        drawableRes = drawableRes,
        frameStart = Color(frameStart),
        frameEnd = Color(frameEnd),
        edge = Color(edge),
        badgeStart = Color(badgeStart),
        badgeEnd = Color(badgeEnd),
        badgeText = Color(badgeText),
    )
}
