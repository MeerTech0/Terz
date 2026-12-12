/**
 * Terz Home Screen — real data integration with HomeViewModel.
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.crossfade
import com.metrolist.music.LocalDatabase
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.db.entities.Song
import com.metrolist.music.extensions.toMediaItem
import com.metrolist.music.models.toMediaMetadata
import com.metrolist.music.playback.queues.ListQueue
import com.metrolist.music.ui.theme.TerzColors
import com.metrolist.music.ui.theme.TerzDim
import com.metrolist.music.ui.theme.TerzFilterChip
import com.metrolist.music.ui.theme.TerzPlayButton
import com.metrolist.music.ui.theme.TerzSectionHeader
import com.metrolist.music.ui.theme.TerzShapes
import com.metrolist.music.viewmodels.HomeViewModel

data class TerzPlaylist(
    val title: String,
    val subtitle: String,
    val gradient: Brush,
)

@Composable
fun TerzHomeScreen(
    onNavigateToPlayer: () -> Unit = {},
    onNavigateToMyMusic: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    var selectedChip by remember { mutableIntStateOf(0) }
    val chipLabels = listOf("All", "New Release", "Trending", "Top")

    val quickPicks by viewModel.quickPicks.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val accountPlaylists by viewModel.accountPlaylists.collectAsStateWithLifecycle()

    val playerConnection = LocalPlayerConnection.current

    val displaySongs = remember(quickPicks, recentlyPlayed) {
        (quickPicks ?: emptyList()) + (recentlyPlayed ?: emptyList())
    }

    Box(modifier = Modifier.fillMaxSize().background(TerzColors.Ink)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = TerzDim.ScreenHPadding, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFD4A8DC), Color(0xFF6A4F9C))))
                            .border(2.dp, Color(0x24FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("S", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TerzPlayButton(R.drawable.search, {}, size = 38.dp, iconSize = 17.dp)
                        TerzPlayButton(R.drawable.favorite_border, {}, size = 38.dp, iconSize = 17.dp)
                    }
                }
            }

            // Greeting
            item {
                Column(modifier = Modifier.padding(horizontal = TerzDim.ScreenHPadding)) {
                    Text("Hi there", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = TerzColors.White, letterSpacing = (-0.025).sp)
                    Text("What would you like to hear today?", fontSize = 12.sp, color = TerzColors.Dim, modifier = Modifier.padding(top = 3.dp))
                }
            }

            // Chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = TerzDim.ScreenHPadding, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(chipLabels.size) { index ->
                        TerzFilterChip(label = chipLabels[index], selected = index == selectedChip, onClick = { selectedChip = index })
                    }
                }
            }

            // Curated & trending
            item { TerzSectionHeader(title = "Curated & trending") }
            item {
                HeroCard(
                    title = "Your daily mix",
                    subtitle = "Fresh picks based on what you love.",
                    onPlayClick = {
                        displaySongs.firstOrNull()?.let { song ->
                            playerConnection?.playQueue(
                                ListQueue(
                                    title = "Quick picks",
                                    items = displaySongs.map { it.toMediaMetadata().toMediaItem() },
                                    startIndex = 0,
                                )
                            )
                            onNavigateToPlayer()
                        }
                    },
                    modifier = Modifier.padding(horizontal = TerzDim.ScreenHPadding),
                )
            }

            // Quick picks
            if (quickPicks != null && quickPicks!!.isNotEmpty()) {
                item { TerzSectionHeader(title = "Quick picks") }
                items(quickPicks!!.take(5)) { song ->
                    TerzSongRow(
                        song = song,
                        onClick = {
                            playerConnection?.playQueue(
                                ListQueue(
                                    title = "Quick picks",
                                    items = quickPicks!!.map { it.toMediaMetadata().toMediaItem() },
                                    startIndex = quickPicks!!.indexOf(song),
                                )
                            )
                            onNavigateToPlayer()
                        },
                    )
                }
            }

            // Recently played
            if (recentlyPlayed != null && recentlyPlayed!!.isNotEmpty()) {
                item {
                    TerzSectionHeader(
                        title = "Recently played",
                        actionLabel = "See all",
                        onAction = onNavigateToMyMusic,
                    )
                }
                items(recentlyPlayed!!.take(5)) { song ->
                    TerzSongRow(
                        song = song,
                        onClick = {
                            playerConnection?.playQueue(
                                ListQueue(
                                    title = "Recently played",
                                    items = recentlyPlayed!!.map { it.toMediaMetadata().toMediaItem() },
                                    startIndex = recentlyPlayed!!.indexOf(song),
                                )
                            )
                            onNavigateToPlayer()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCard(title: String, subtitle: String, onPlayClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(TerzDim.HeroCardHeight).clip(TerzShapes.HeroCard).background(TerzColors.HeroBrush)) {
        Box(modifier = Modifier.align(Alignment.CenterEnd).width(102.dp).fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0x00C7A6E2), Color(0xFFC7A6E2), Color(0xFF6A5AA8)))))
        Box(modifier = Modifier.align(Alignment.CenterEnd).width(9.dp).height(120.dp).clip(RoundedCornerShape(8.dp)).background(TerzColors.Lime))
        Column(modifier = Modifier.align(Alignment.CenterStart).padding(start = 18.dp, top = 18.dp, bottom = 16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = (-0.015).sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(152.dp))
                Text(subtitle, fontSize = 10.5.sp, color = Color(0xDDFFFFFF), lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(152.dp).padding(top = 6.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xFFEFEAFF)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onPlayClick), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.play), null, tint = Color(0xFF2B2144), modifier = Modifier.size(18.dp))
                }
                HeroMiniBtn(R.drawable.favorite_border)
                HeroMiniBtn(R.drawable.add)
                HeroMiniBtn(R.drawable.more_horiz)
            }
        }
    }
}

@Composable
private fun HeroMiniBtn(iconRes: Int) {
    Box(modifier = Modifier.size(31.dp).clip(CircleShape).background(Color(0x38FFFFFF)).border(1.dp, Color(0x57FFFFFF), CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(iconRes), null, tint = Color.White, modifier = Modifier.size(13.dp))
    }
}

@Composable
private fun TerzSongRow(song: Song, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick).padding(horizontal = TerzDim.ScreenHPadding, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AsyncImage(
            model = song.thumbnailUrl,
            contentDescription = null,
            modifier = Modifier.size(TerzDim.PlaylistThumb).clip(TerzShapes.AlbumArtSmall),
            error = painterResource(R.drawable.person),
            placeholder = painterResource(R.drawable.person),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(song.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TerzColors.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song.artists.joinToString(", ") { it.name }, fontSize = 10.5.sp, color = TerzColors.Dim, modifier = Modifier.padding(top = 2.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        TerzPlayButton(R.drawable.play, onClick)
    }
}
