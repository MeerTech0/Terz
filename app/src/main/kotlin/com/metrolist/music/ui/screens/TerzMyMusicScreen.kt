/**
 * Terz My Music Screen — real database songs with glass mini-player.
 */

package com.metrolist.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.crossfade
import com.metrolist.music.LocalDatabase
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.SongSortType
import com.metrolist.music.db.entities.Song
import com.metrolist.music.extensions.toMediaItem
import com.metrolist.music.models.toMediaMetadata
import com.metrolist.music.playback.queues.ListQueue
import com.metrolist.music.ui.theme.TerzColors
import com.metrolist.music.ui.theme.TerzDim
import com.metrolist.music.ui.theme.TerzFilterChip
import com.metrolist.music.ui.theme.TerzPlayButton
import com.metrolist.music.ui.theme.TerzShapes

@Composable
fun TerzMyMusicScreen(onBack: () -> Unit = {}) {
    var selectedChip by remember { mutableIntStateOf(0) }
    var isMiniPlaying by remember { mutableStateOf(true) }
    val chipLabels = listOf("All", "Playlists", "Liked Songs", "Downloaded")

    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current

    // Real songs from database
    val songs by database.songs(SongSortType.CREATE_DATE, false).collectAsStateWithLifecycle(initialValue = emptyList())
    val likedSongs by database.likedSongs(SongSortType.CREATE_DATE, false).collectAsStateWithLifecycle(initialValue = emptyList())

    val displaySongs = when (selectedChip) {
        2 -> likedSongs
        else -> songs
    }

    // Current playing song for mini player
    val currentSong by playerConnection?.currentSong?.collectAsStateWithLifecycle(initialValue = null) ?: remember { mutableStateOf(null) }
    val isPlaying by playerConnection?.isPlaying?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(TerzColors.Ink)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = TerzDim.ScreenHPadding, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                MmBtn(R.drawable.arrow_back, onBack)
                Text("My Music", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TerzColors.White, letterSpacing = (-0.015).sp)
                MmBtn(R.drawable.more_vert) {}
            }

            LazyRow(contentPadding = PaddingValues(horizontal = TerzDim.ScreenHPadding, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(chipLabels.size) { index ->
                    TerzFilterChip(label = chipLabels[index], selected = index == selectedChip, onClick = { selectedChip = index })
                }
            }

            LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 90.dp)) {
                items(displaySongs) { song ->
                    SongRow(
                        song = song,
                        onClick = {
                            playerConnection?.playQueue(
                                ListQueue(
                                    title = "My Music",
                                    items = displaySongs.map { it.toMediaMetadata().toMediaItem() },
                                    startIndex = displaySongs.indexOf(song),
                                )
                            )
                        },
                    )
                }
            }
        }

        // Mini Player (glass) — show current song if playing
        if (currentSong != null) {
            MiniPlayerBar(
                title = currentSong!!.title,
                subtitle = currentSong!!.artists.joinToString(", ") { it.name },
                thumbnailUrl = currentSong!!.thumbnailUrl,
                isPlaying = isPlaying,
                onPlayPause = { playerConnection?.togglePlayPause() },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun MmBtn(iconRes: Int, onClick: () -> Unit) {
    Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(TerzColors.Surface2).border(1.dp, Color(0x12FFFFFF), CircleShape).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(painterResource(iconRes), null, tint = TerzColors.White, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SongRow(song: Song, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick).padding(horizontal = TerzDim.ScreenHPadding, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
        AsyncImage(
            model = song.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(TerzDim.SongThumb).clip(TerzShapes.SongThumb),
            error = painterResource(R.drawable.person),
            placeholder = painterResource(R.drawable.person),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(song.title, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TerzColors.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song.artists.joinToString(", ") { it.name }, fontSize = 10.sp, color = TerzColors.Dim, modifier = Modifier.padding(top = 2.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        TerzPlayButton(R.drawable.play, onClick)
    }
}

@Composable
private fun MiniPlayerBar(title: String, subtitle: String, thumbnailUrl: String?, isPlaying: Boolean, onPlayPause: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp).height(TerzDim.MiniPlayerHeight).clip(TerzShapes.MiniPlayer).background(TerzColors.GlassBg).border(1.dp, TerzColors.GlassBorder, TerzShapes.MiniPlayer).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AsyncImage(
            model = thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)),
            error = painterResource(R.drawable.person),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TerzColors.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 9.sp, color = TerzColors.Dim, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(TerzColors.Lime).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onPlayPause), contentAlignment = Alignment.Center) {
            Icon(painterResource(if (isPlaying) R.drawable.pause else R.drawable.play), null, tint = TerzColors.LimeText, modifier = Modifier.size(14.dp))
        }
        Icon(painterResource(R.drawable.skip_next), null, tint = TerzColors.White, modifier = Modifier.size(16.dp))
        Icon(painterResource(R.drawable.shuffle), null, tint = TerzColors.White, modifier = Modifier.size(15.dp))
    }
}
