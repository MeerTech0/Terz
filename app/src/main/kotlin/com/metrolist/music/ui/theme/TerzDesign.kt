/**
 * Terz Design System
 * Colors, shapes, and visual tokens matching the Terz UI reference.
 */

package com.metrolist.music.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─── Core palette ───────────────────────────────────────────────────────────

object TerzColors {
    val Lime = Color(0xFFC8F26E)
    val LimeDark = Color(0xFFA8D94E)
    val LimeText = Color(0xFF1C2410)

    val Ink = Color(0xFF0B0B0E)
    val Surface = Color(0xFF141417)
    val Surface2 = Color(0xFF1C1C21)
    val Surface3 = Color(0xFF232329)
    val ChipBg = Color(0xFF232329)
    val ChipBorder = Color(0x0DFFFFFF)

    val White = Color(0xFFF7F7F8)
    val Dim = Color(0xFF8B8B95)
    val Dim2 = Color(0xFF5D5D67)

    val Purple1 = Color(0xFF8E7FD6)
    val Purple2 = Color(0xFFC2B3EE)
    val PurpleCardStart = Color(0xFF8F80D8)
    val PurpleCardEnd = Color(0xFFC3B4F0)

    val GlassBg = Color(0x2E1C1C21)
    val GlassBorder = Color(0x14FFFFFF)

    val HeroBrush = Brush.horizontalGradient(
        colors = listOf(PurpleCardStart, Color(0xFFA493E2), PurpleCardEnd)
    )

    val SceneBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF1B1036), Color(0xFF33205A), Color(0xFF5B2C6E), Color(0xFF8E3C7C))
    )
}

// ─── Shapes ─────────────────────────────────────────────────────────────────

object TerzShapes {
    val Chip = RoundedCornerShape(20.dp)
    val Card = RoundedCornerShape(22.dp)
    val HeroCard = RoundedCornerShape(22.dp)
    val AlbumArt = RoundedCornerShape(32.dp)
    val AlbumArtSmall = RoundedCornerShape(13.dp)
    val SongThumb = RoundedCornerShape(12.dp)
    val NavBar = RoundedCornerShape(26.dp)
    val MiniPlayer = RoundedCornerShape(20.dp)
    val Circle = CircleShape
}

// ─── Dimensions ─────────────────────────────────────────────────────────────

object TerzDim {
    val NavHeight = 56.dp
    val MiniPlayerHeight = 58.dp
    val ChipHPadding = 15.dp
    val ChipVPadding = 7.dp
    val ScreenHPadding = 18.dp
    val HeroCardHeight = 158.dp
    val AlbumArtLarge = 236.dp
    val SongThumb = 47.dp
    val PlaylistThumb = 48.dp
    val PlayButton = 34.dp
    val PlayButtonLarge = 66.dp
}

// ─── Reusable components ────────────────────────────────────────────────────

@Composable
fun TerzFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(TerzShapes.Chip)
            .background(if (selected) TerzColors.Lime else TerzColors.ChipBg)
            .then(
                if (!selected) Modifier.border(1.dp, TerzColors.ChipBorder, TerzShapes.Chip)
                else Modifier
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = TerzDim.ChipHPadding, vertical = TerzDim.ChipVPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) TerzColors.LimeText else TerzColors.White,
            maxLines = 1,
        )
    }
}

@Composable
fun TerzCircleAction(
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    iconSize: Dp = 17.dp,
    tint: Color = TerzColors.White,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(TerzColors.Surface2)
            .border(1.dp, Color(0x12FFFFFF), CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun TerzPlayButton(
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = TerzDim.PlayButton,
    iconSize: Dp = 17.dp,
    iconTint: Color = TerzColors.White,
    background: Color = TerzColors.Surface2,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .then(
                if (background == TerzColors.Surface2)
                    Modifier.border(1.dp, Color(0x14FFFFFF), CircleShape)
                else Modifier
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun TerzSectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TerzDim.ScreenHPadding, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = TerzColors.White,
            letterSpacing = (-0.01).sp,
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TerzColors.Lime,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onAction,
                ),
            )
        }
    }
}

data class TerzNavItem(
    val iconRes: Int,
    val label: String,
)
