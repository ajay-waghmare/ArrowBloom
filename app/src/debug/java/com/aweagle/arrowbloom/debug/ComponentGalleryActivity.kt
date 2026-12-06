package com.aweagle.arrowbloom.debug

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.ui.LocalReduceMotion
import com.aweagle.arrowbloom.ui.Screen
import com.aweagle.arrowbloom.ui.design.ArrowGlyph
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.BloomChip
import com.aweagle.arrowbloom.ui.design.BloomNavBar
import com.aweagle.arrowbloom.ui.design.BloomProgressBar
import com.aweagle.arrowbloom.ui.design.BloomToggle
import com.aweagle.arrowbloom.ui.design.CapsulePill
import com.aweagle.arrowbloom.ui.design.CelebrationBackground
import com.aweagle.arrowbloom.ui.design.ChestIcon
import com.aweagle.arrowbloom.ui.design.ChipStyle
import com.aweagle.arrowbloom.ui.design.Comfort
import com.aweagle.arrowbloom.ui.design.GhostButton
import com.aweagle.arrowbloom.ui.design.GoldProgressBar
import com.aweagle.arrowbloom.ui.design.HeartsRow
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.MiniFlower
import com.aweagle.arrowbloom.ui.design.NavItem
import com.aweagle.arrowbloom.ui.design.OutlineOnColour
import com.aweagle.arrowbloom.ui.design.OutlinePill
import com.aweagle.arrowbloom.ui.design.PetalSprinkle
import com.aweagle.arrowbloom.ui.design.PrimaryPill
import com.aweagle.arrowbloom.ui.design.ProgressRing
import com.aweagle.arrowbloom.ui.design.RoundAction
import com.aweagle.arrowbloom.ui.design.SegmentedTabs
import com.aweagle.arrowbloom.ui.design.SettingsRow
import com.aweagle.arrowbloom.ui.design.SoftPill
import com.aweagle.arrowbloom.ui.design.StarArc
import com.aweagle.arrowbloom.ui.design.TextAction
import com.aweagle.arrowbloom.ui.design.WordArt
import com.aweagle.arrowbloom.ui.design.gardenScreenGround
import com.aweagle.arrowbloom.ui.design.theme
import com.aweagle.arrowbloom.ui.theme.ArrowBloomTheme
import com.aweagle.arrowbloom.ui.theme.DotColor
import com.aweagle.arrowbloom.ui.theme.HeartEmpty
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.PetalGold
import com.aweagle.arrowbloom.ui.theme.StarGold

/** Debug-only gallery screen displaying every S1 component for visual & 60 fps checks. */
class ComponentGalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
        val paletteArg = intent?.getStringExtra("palette")?.uppercase() ?: "MEADOW"
        val palette = if (paletteArg == "LAGOON") Palettes.LAGOON else Palettes.MEADOW
        val reduceMotion = intent?.getBooleanExtra("reduce_motion", false) == true

        setContent {
            ArrowBloomTheme {
                CompositionLocalProvider(
                    LocalGardenTheme provides palette.theme(),
                    LocalComfort provides Comfort(largerText = false, reduceMotion = reduceMotion),
                    LocalReduceMotion provides reduceMotion,
                ) {
                    GalleryRoot(paletteArg)
                }
            }
        }
    }
}

@Composable
private fun GalleryRoot(gardenName: String) {
    val theme = LocalGardenTheme.current
    var segIdx by remember { mutableIntStateOf(0) }
    var toggled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .gardenScreenGround(theme),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 380.dp),
            ) {
                CelebrationBackground(
                    modifier = Modifier.matchParentSize(),
                    center = DpOffset(180.dp, 180.dp),
                    theme = theme,
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PetalSprinkle(trigger = 0L, staticPreview = true)
                        WordArt("Unstoppable!", animateOnEnter = false)
                    }
                    StarArc(filled = 4, landed = 5, scale = 0.84f)
                    GoldProgressBar(0.75f)
                    com.aweagle.arrowbloom.ui.design.WhitePill("Next Level", onClick = {})
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlineOnColour("2x Coins", onClick = {})
                        TextAction("Share", leading = Icons.Filled.Share, onClick = {})
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("$gardenName · COMPONENTS", color = theme.accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)

                BloomCard {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HeartsRow(full = 2, of = 3, breakingIndex = 2, breakPreviewFraction = 0.5f)
                        CapsulePill(
                            icon = { androidx.compose.material3.Icon(Icons.Filled.Star, null, tint = StarGold, modifier = Modifier.size(18.dp)) },
                            text = "240",
                            onClick = {},
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BloomChip(ChipStyle.Hot, leading = { MiniFlower(16.dp, Color.White, PetalGold) }, text = "Chain ×4")
                        BloomChip(ChipStyle.Muted, leading = { MiniFlower(16.dp, DotColor, HeartEmpty) }, text = "Chain ×0")
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BloomChip(ChipStyle.Normal, leading = { ArrowGlyph(16.dp, theme.accent) }, text = "5 left")
                    }
                }

                BloomCard {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RoundAction(Icons.Filled.Lightbulb, "Hint, 3 left", onClick = {}, badge = 3, glowing = true)
                        RoundAction(Icons.Filled.GridOn, "Grid", onClick = {})
                        RoundAction(Icons.Filled.Replay, "Restart", onClick = {})
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ChestIcon(40.dp, open = false)
                        ChestIcon(40.dp, open = true)
                        ProgressRing(0.75f, size = 60.dp, label = "15/20")
                        MiniFlower(28.dp)
                        ArrowGlyph(28.dp, Ink)
                    }
                }

                BloomCard {
                    PrimaryPill("Play Level 47", leading = Icons.Filled.PlayArrow, onClick = {})
                    Spacer(Modifier.height(8.dp))
                    SoftPill("Daily Archive · 50 Coins", onClick = {})
                    Spacer(Modifier.height(8.dp))
                    OutlinePill("View Gardens", onClick = {})
                    GhostButton("Maybe later", onClick = {}, modifier = Modifier.align(Alignment.CenterHorizontally))
                    Spacer(Modifier.height(8.dp))
                    BloomProgressBar(0.65f)
                    Spacer(Modifier.height(12.dp))
                    SegmentedTabs(listOf("Daily", "Archive", "Stats"), selected = segIdx, onSelect = { segIdx = it })
                }

                SettingsRow(
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    label = "Voice praise",
                    isNew = true,
                    trailing = { BloomToggle(checked = toggled, onCheckedChange = null) },
                    onClick = { toggled = !toggled },
                    toggleChecked = toggled,
                )

                Spacer(Modifier.height(8.dp))
            }
        }

        BloomNavBar(
            items = listOf(
                NavItem(Screen.HOME, Icons.Filled.Home, "Home"),
                NavItem(Screen.GARDENS, Icons.Filled.Explore, "Gardens"),
                NavItem(Screen.CALENDAR, Icons.Filled.CalendarMonth, "Calendar"),
                NavItem(Screen.QUESTS, Icons.Filled.EmojiEvents, "Quests", badgeCount = 2),
                NavItem(Screen.SHOP, Icons.Filled.Store, "Shop"),
            ),
            selected = Screen.HOME,
            onSelect = {},
        )
    }
}
