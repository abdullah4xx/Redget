package com.redget.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.GlassDimensions
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioCard
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import io.github.neoruaa.glasmio.ui.GlasmioNavigationBar
import io.github.neoruaa.glasmio.ui.GlasmioTabItem
import io.github.neoruaa.glasmio.ui.GlasmioTextField
import io.github.neoruaa.glasmio.ui.GlasmioTopBar

private data class RecentItem(
    val title: String,
    val meta: String,
    val image: Int,
    val video: Boolean,
)

private val recent = listOf(
    RecentItem("Baita Segantini at sunset", "Photo \u00b7 4.2 MB \u00b7 7929 \u00d7 5286", R.drawable.thumb_photo1, false),
    RecentItem("Pulling a triple shot, naked portafilter", "Video \u00b7 0:42 \u00b7 1080p", R.drawable.thumb_video1, true),
    RecentItem("The record still spinning", "Video \u00b7 1:12 \u00b7 4K", R.drawable.thumb_video2, true),
    RecentItem("Kabukich\u014d after the rain", "Photo \u00b7 6.8 MB \u00b7 4950 \u00d7 4411", R.drawable.thumb_photo2, false),
    RecentItem("Golden Retriever, nine weeks", "Photo \u00b7 3.1 MB \u00b7 4108 \u00d7 4108", R.drawable.thumb_photo3, false),
)

@Composable
fun RedGetHome() {
    val colors = GlasmioTheme.colors
    var link by remember { mutableStateOf("reddit.com/r/oddlysatisfying/comments/1h8k2m") }
    var selectedTab by remember { mutableStateOf(0) }
    val compactProgress = remember { mutableStateOf(0f) }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        GlasmioBackdropHost(
            modifier = Modifier.fillMaxSize(),
            sampledContent = { Box(Modifier.fillMaxSize().background(Color.Black)) },
            overlayContent = {
                Column(Modifier.fillMaxSize()) {
                    GlasmioTopBar(
                        title = "",
                        modifier = Modifier.statusBarsPadding(),
                        actions = {
                            GlasmioIconButton(onClick = {}) {
                                SfIcon(SfSymbol.Search, "Search", size = 21.dp)
                            }
                        },
                    )
                    Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                        Text(
                            "RedGet",
                            style = IosTypography.largeTitle.copy(fontWeight = FontWeight.Bold),
                            color = colors.content,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Download videos, photos, and galleries from a link.",
                            style = IosTypography.subheadline,
                            color = colors.secondaryContent,
                        )
                        Spacer(Modifier.height(20.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(ContinuousRoundedRectangle(12.dp))
                                .background(colors.elevatedBackground),
                        ) {
                            GlasmioTextField(
                                value = link,
                                onValueChange = { link = it },
                                placeholder = "Paste a link",
                                trailing = {
                                    GlasmioButton(onClick = {}, size = GlasmioButtonSize.Small) { Text("Paste") }
                                },
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(ContinuousRoundedRectangle(14.dp))
                                .background(colors.destructive),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Analyze", style = IosTypography.headline, color = Color.White)
                        }
                        Spacer(Modifier.height(28.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Recent", style = IosTypography.title2.copy(fontWeight = FontWeight.Bold), color = colors.content)
                            Text("See All", style = IosTypography.subheadline, color = colors.accent)
                        }
                        Spacer(Modifier.height(10.dp))
                        GlasmioCard {
                            Column {
                                recent.forEachIndexed { index, item ->
                                    GlasmioListRow(
                                        title = item.title,
                                        subtitle = item.meta,
                                        showTopSeparator = index > 0,
                                        leading = {
                                            Box(
                                                Modifier.size(56.dp).clip(ContinuousRoundedRectangle(12.dp)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Image(
                                                    painter = painterResource(item.image),
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                                if (item.video) {
                                                    Box(
                                                        Modifier.size(22.dp)
                                                            .clip(ContinuousRoundedRectangle(11.dp))
                                                            .background(Color.Black.copy(alpha = 0.52f)),
                                                        contentAlignment = Alignment.Center,
                                                    ) { SfIcon(SfSymbol.PlayFilled, null, size = 10.dp, tint = Color.White) }
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                    GlasmioNavigationBar(
                        items = listOf(
                            GlasmioTabItem(0, "Home", SfSymbol.HouseFilled),
                            GlasmioTabItem(1, "Downloads", SfSymbol.Download),
                            GlasmioTabItem(2, "History", SfSymbol.Clock),
                            GlasmioTabItem(3, "Settings", SfSymbol.Gearshape),
                        ),
                        selectedKey = selectedTab,
                        onSelected = { selectedTab = it },
                        onExpand = {},
                        compactProgress = compactProgress,
                        compactSize = 48.dp,
                        modifier = Modifier.navigationBarsPadding(),
                    )
                }
            },
        )
    }
}
