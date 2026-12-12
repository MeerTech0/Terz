/**
 * Terz Now Playing Screen — real playback data from PlayerConnection.
 */

package com.metrolist.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.crossfade
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.ui.theme.TerzColors
import com.metrolist.music.ui.theme.TerzDim
import com.metrolist.music.ui.theme.TerzShapes
import kotlinx.coroutines.delay

@Composable
fun TerzNowPlayingScreen(onBack: () -> Unit = {}) {
    val playerConnection = LocalPlayerConnection.current

    // Playback state
    val isPlaying by playerConnection?.isPlaying?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }
    val currentSong by playerConnection?.currentSong?.collectAsStateWithLifecycle(initialValue = null) ?: remember { mutableStateOf(null) }
    val mediaMetadata by playerConnection?.mediaMetadata?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }

    // Position tracking
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            playerConnection?.let { conn ->
                position = conn.player.currentPosition
                conn.player.duration.takeIf { it > 0 }?.let { duration = it }
            }
            delay(500)
        }
    }

    // Fallback data for preview
    val songTitle = currentSong?.title ?: mediaMetadata?.title ?: "Unknown"
    val songArtist = currentSong?.artists?.joinToString(", ") { it.name }
        ?: mediaMetadata?.artists?.joinToString(", ") { it.name }
        ?: "Unknown Artist"
    val albumArt = currentSong?.thumbnailUrl ?: mediaMetadata?.thumbnailUrl

    val progress = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f

    fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%d:%02d".format(minutes, seconds)
    }

    Column(modifier = Modifier.fillMaxSize().background(TerzColors.Ink).padding(horizontal = TerzDim.ScreenHPadding)) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            NpBtn(R.drawable.arrow_back, onBack)
            Text("Now Playing", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TerzColors.White)
            NpBtn(R.drawable.favorite_border) {}
        }

        Spacer(Modifier.height(18.dp))

        // Album Art
        Box(modifier = Modifier.align(Alignment.CenterHorizontally).size(TerzDim.AlbumArtLarge).shadow(26.dp, TerzShapes.AlbumArt).clip(TerzShapes.AlbumArt).background(TerzColors.Surface2), contentAlignment = Alignment.Center) {
            if (albumArt != null) {
                AsyncImage(
                    model = albumArt,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = painterResource(R.drawable.person),
                )
            } else {
                Icon(painterResource(R.drawable.person), null, tint = TerzColors.Dim, modifier = Modifier.size(80.dp))
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(songTitle, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = TerzColors.White, letterSpacing = (-0.02).sp, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
        Text(songArtist, fontSize = 12.sp, color = TerzColors.Dim, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 18.dp))

        // Lyrics placeholder
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("Lyrics loading...", fontSize = 11.5.sp, color = TerzColors.Dim2)
        }

        Spacer(Modifier.height(18.dp))

        // Progress bar
        Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)).background(Color(0x1FFFFFFF))) {
            Box(modifier = Modifier.fillMaxWidth(progress).height(4.dp).clip(RoundedCornerShape(4.dp)).background(TerzColors.Lime))
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(position), fontSize = 10.sp, color = TerzColors.Dim)
            Text("-" + formatTime(duration - position), fontSize = 10.sp, color = TerzColors.Dim)
        }

        Spacer(Modifier.height(16.dp))

        // Controls
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.shuffle), null, tint = TerzColors.Dim, modifier = Modifier.size(21.dp))
            Icon(
                painterResource(R.drawable.skip_previous), null, tint = TerzColors.White, modifier = Modifier.size(27.dp).clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                    onClick = { playerConnection?.player?.seekToPreviousMediaItem() }
                )
            )
            Box(modifier = Modifier.size(TerzDim.PlayButtonLarge).shadow(12.dp, CircleShape).clip(CircleShape).background(TerzColors.Lime).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = { playerConnection?.togglePlayPause() }), contentAlignment = Alignment.Center) {
                Icon(painterResource(if (isPlaying) R.drawable.pause else R.drawable.play), null, tint = TerzColors.LimeText, modifier = Modifier.size(24.dp))
            }
            Icon(
                painterResource(R.drawable.skip_next), null, tint = TerzColors.White, modifier = Modifier.size(27.dp).clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                    onClick = { playerConnection?.player?.seekToNext() }
                )
            )
            Icon(painterResource(R.drawable.repeat), null, tint = TerzColors.Dim, modifier = Modifier.size(21.dp))
        }

        Spacer(Modifier.weight(1f))

        Box(modifier = Modifier.align(Alignment.CenterHorizontally).width(118.dp).height(4.dp).clip(RoundedCornerShape(4.dp)).background(Color(0x52FFFFFF)).padding(bottom = 8.dp))
    }
}

@Composable
private fun NpBtn(iconRes: Int, onClick: () -> Unit) {
    Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(TerzColors.Surface2).border(1.dp, Color(0x12FFFFFF), CircleShape).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(painterResource(iconRes), null, tint = TerzColors.White, modifier = Modifier.size(16.dp))
    }
}
