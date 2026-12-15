package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.core.model.GameProgressState
import com.example.core.model.LocationDefinition
import com.example.ui.assets.SceneAssetRegistry
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.CrimsonClue
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.FogSilver
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirCharcoal
import com.example.ui.theme.NoirElevated
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirOutline
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.WalnutDark

@Composable
fun LocationSheet(
    locations: List<LocationDefinition>,
    progress: GameProgressState,
    onSelectLocation: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = true) { onDismiss() }

    Surface(
        color = NoirObsidian.copy(alpha = 0.97f),
        modifier = Modifier
            .fillMaxSize()
            .testTag("locations_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("locations_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Return to scene",
                            tint = ParchmentIvory
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Floor Plan & Locations",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ParchmentIvory
                        )
                        Text(
                            text = "${progress.unlockedLocationIds.size} of ${locations.size} Areas Accessible",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrassAmber
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close Floor Plan", tint = FogSilver)
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                val isLandscapeSplit = maxWidth >= 600.dp

                if (isLandscapeSplit) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Left Pane: Full Architectural Blueprint Map
                        BlueprintMapCard(
                            progress = progress,
                            modifier = Modifier
                                .weight(0.46f)
                                .fillMaxHeight()
                        )

                        // Right Pane: Room Cards
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight()
                        ) {
                            items(locations, key = { it.id }) { loc ->
                                LocationItemCard(
                                    loc = loc,
                                    progress = progress,
                                    onSelectLocation = onSelectLocation
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            BlueprintMapCard(
                                progress = progress,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            )
                        }
                        items(locations, key = { it.id }) { loc ->
                            LocationItemCard(
                                loc = loc,
                                progress = progress,
                                onSelectLocation = onSelectLocation
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlueprintMapCard(
    progress: GameProgressState,
    modifier: Modifier = Modifier
) {
    Surface(
        color = WalnutDark,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val gridStep = 24.dp.toPx()
                var gx = gridStep
                while (gx < w) {
                    drawLine(MoonlightBlue.copy(alpha = 0.08f), Offset(gx, 0f), Offset(gx, h), 1f)
                    gx += gridStep
                }
                var gy = gridStep
                while (gy < h) {
                    drawLine(MoonlightBlue.copy(alpha = 0.08f), Offset(0f, gy), Offset(w, gy), 1f)
                    gy += gridStep
                }

                val livingSelected = progress.currentLocationId == "loc_living_room"
                drawRoundRect(
                    color = if (livingSelected) BrassAmber.copy(alpha = 0.16f) else MoonlightBlue.copy(alpha = 0.08f),
                    topLeft = Offset(w * 0.08f, h * 0.22f),
                    size = Size(w * 0.42f, h * 0.58f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = if (livingSelected) BrassAmber else MoonlightBlue.copy(alpha = 0.6f),
                    topLeft = Offset(w * 0.08f, h * 0.22f),
                    size = Size(w * 0.42f, h * 0.58f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = if (livingSelected) 4f else 2f)
                )

                val studyUnlocked = "loc_study_balcony" in progress.unlockedLocationIds
                drawLine(
                    color = if (studyUnlocked) EmeraldVerified else CrimsonClue,
                    start = Offset(w * 0.50f, h * 0.48f),
                    end = Offset(w * 0.56f, h * 0.48f),
                    strokeWidth = 5f,
                    pathEffect = if (studyUnlocked) null else PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                )

                val studySelected = progress.currentLocationId == "loc_study_balcony"
                drawRoundRect(
                    color = when {
                        studySelected -> BrassAmber.copy(alpha = 0.16f)
                        studyUnlocked -> MoonlightBlue.copy(alpha = 0.08f)
                        else -> NoirObsidian.copy(alpha = 0.5f)
                    },
                    topLeft = Offset(w * 0.56f, h * 0.22f),
                    size = Size(w * 0.36f, h * 0.58f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = when {
                        studySelected -> BrassAmber
                        studyUnlocked -> MoonlightBlue.copy(alpha = 0.6f)
                        else -> CrimsonClue.copy(alpha = 0.5f)
                    },
                    topLeft = Offset(w * 0.56f, h * 0.22f),
                    size = Size(w * 0.36f, h * 0.58f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(
                        width = if (studySelected) 4f else 2f,
                        pathEffect = if (studyUnlocked) null else PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                )
            }

            Text(
                text = "APARTMENT 4B · ARCHITECTURAL FLOOR PLAN",
                style = MaterialTheme.typography.labelSmall,
                color = MoonlightBlue,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("WEST · LIVING SALON", style = MaterialTheme.typography.labelSmall, color = FogSilver)
                Text("EAST · PRIVATE STUDY", style = MaterialTheme.typography.labelSmall, color = FogSilver)
            }
        }
    }
}

@Composable
private fun LocationItemCard(
    loc: LocationDefinition,
    progress: GameProgressState,
    onSelectLocation: (String) -> Unit
) {
    val unlocked = loc.id in progress.unlockedLocationIds
    val isCurrent = loc.id == progress.currentLocationId
    val inspectedCount = loc.hotspots.count { it.id in progress.inspectedHotspotIds }

    Surface(
        color = if (isCurrent) WalnutDark else NoirSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isCurrent) 1.5.dp else 1.dp,
            color = when {
                isCurrent -> BrassAmber
                !unlocked -> CrimsonClue.copy(alpha = 0.45f)
                else -> NoirOutline
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = unlocked) { onSelectLocation(loc.id) }
            .testTag("location_card_${loc.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 110.dp, height = 74.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NoirObsidian),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(
                        id = SceneAssetRegistry.resolveSceneDrawable(loc.sceneAssetId)
                    ),
                    contentDescription = loc.name,
                    contentScale = ContentScale.Crop,
                    alpha = if (unlocked) 0.9f else 0.25f,
                    modifier = Modifier.fillMaxSize()
                )
                if (!unlocked) {
                    Icon(Icons.Default.Lock, null, tint = CrimsonClue, modifier = Modifier.size(28.dp))
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = loc.zoneLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unlocked) BrassAmber else CrimsonClue
                    )
                    if (isCurrent) {
                        Icon(Icons.Default.MyLocation, null, tint = BrassAmber, modifier = Modifier.size(14.dp))
                        Text("CURRENT", style = MaterialTheme.typography.labelSmall, color = BrassAmber)
                    }
                }
                Text(
                    text = loc.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) ParchmentIvory else FogSilver
                )
                Text(
                    text = if (unlocked) {
                        "$inspectedCount / ${loc.hotspots.size} hotspots examined"
                    } else {
                        loc.unlockRequirement?.hintText ?: "Locked"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (unlocked) FogSilver else CrimsonClue.copy(alpha = 0.9f)
                )
            }

            if (unlocked && inspectedCount == loc.hotspots.size) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "All searched",
                    tint = EmeraldVerified,
                    modifier = Modifier.size(22.dp)
                )
            } else if (unlocked && !isCurrent) {
                Text(
                    text = "Enter",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassAmber
                )
            }
        }
    }
}
