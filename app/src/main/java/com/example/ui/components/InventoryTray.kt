package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.EvidenceDefinition
import com.example.ui.canvas.ArtifactThumbnailCanvas
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassMuted
import com.example.ui.theme.FogSilver
import com.example.ui.theme.LeatherCover
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirOutline
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.UltravioletCyan
import com.example.ui.theme.WalnutDark

@Composable
fun IllustratedInventoryTray(
    collectedEvidence: List<EvidenceDefinition>,
    uvInspectedIds: Set<String>,
    selectedEvidenceId: String?,
    onInspectItem: (String) -> Unit,
    onOpenLocker: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(true) }
    val usableItems = remember(collectedEvidence) { collectedEvidence.filter { it.isUsableItem } }
    val evidenceRecords = remember(collectedEvidence) { collectedEvidence.filterNot { it.isUsableItem } }

    BoxWithConstraints(modifier = modifier) {
        val trayMaxListWidth = (maxWidth - 170.dp).coerceIn(160.dp, 480.dp)

        Surface(
            color = WalnutDark.copy(alpha = 0.84f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.38f)),
            shadowElevation = 6.dp,
            modifier = Modifier.testTag("illustrated_inventory_tray")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenLocker)
                        .testTag("dock_evidence"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = LeatherCover.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.55f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = "Open Evidence",
                                tint = BrassBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Evidence",
                                style = MaterialTheme.typography.labelMedium,
                                color = ParchmentIvory
                            )
                        }
                    }
                }

                if (collectedEvidence.isNotEmpty()) {
                    AnimatedVisibility(
                        visible = expanded,
                        enter = fadeIn() + expandHorizontally(),
                        exit = fadeOut() + shrinkHorizontally()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.width(5.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(24.dp)
                                    .background(BrassMuted.copy(alpha = 0.35f))
                            )
                            Spacer(Modifier.width(6.dp))

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.widthIn(max = trayMaxListWidth)
                            ) {
                                items(usableItems, key = { it.id }) { item ->
                                    TrayItemCard(
                                        ev = item,
                                        isSelected = item.id == selectedEvidenceId,
                                        uvVerified = item.id in uvInspectedIds,
                                        onClick = { onInspectItem(item.id) }
                                    )
                                }

                                if (usableItems.isNotEmpty() && evidenceRecords.isNotEmpty()) {
                                    item(key = "tray_divider_items_evidence") {
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 2.dp)
                                                .width(1.dp)
                                                .height(22.dp)
                                                .background(BrassAmber.copy(alpha = 0.4f))
                                        )
                                    }
                                }

                                items(evidenceRecords, key = { it.id }) { ev ->
                                    TrayItemCard(
                                        ev = ev,
                                        isSelected = ev.id == selectedEvidenceId,
                                        uvVerified = ev.id in uvInspectedIds,
                                        onClick = { onInspectItem(ev.id) }
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { expanded = !expanded }
                            .testTag("tray_collapse_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ChevronLeft else Icons.Default.ChevronRight,
                            contentDescription = if (expanded) "Hide items" else "Show items",
                            tint = FogSilver,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrayItemCard(
    ev: EvidenceDefinition,
    isSelected: Boolean,
    uvVerified: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> BrassBright
            ev.isUsableItem -> BrassAmber.copy(alpha = 0.72f)
            uvVerified -> UltravioletCyan.copy(alpha = 0.65f)
            else -> NoirOutline.copy(alpha = 0.75f)
        },
        animationSpec = tween(220),
        label = "tray_border_${ev.id}"
    )
    val itemScale by animateFloatAsState(
        targetValue = if (isSelected) 1.03f else 1f,
        animationSpec = tween(200),
        label = "tray_scale_${ev.id}"
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer(scaleX = itemScale, scaleY = itemScale)
            .clickable(onClick = onClick)
            .testTag("tray_item_${ev.id}"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = when {
                isSelected -> LeatherCover
                ev.isUsableItem -> LeatherCover.copy(alpha = 0.62f)
                else -> NoirObsidian.copy(alpha = 0.72f)
            },
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(
                width = if (isSelected) 1.4.dp else 1.dp,
                color = borderColor
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                ) {
                    ArtifactThumbnailCanvas(
                        visualType = ev.visualType,
                        uvVerified = uvVerified,
                        modifier = Modifier.matchParentSize()
                    )
                    if (ev.isUsableItem) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(NoirObsidian.copy(alpha = 0.85f))
                                .padding(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VpnKey,
                                contentDescription = "Usable item",
                                tint = BrassBright,
                                modifier = Modifier.size(9.dp)
                            )
                        }
                    } else if (uvVerified && ev.uvSecretText != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(UltravioletCyan)
                        )
                    }
                }
                Text(
                    text = ev.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected || ev.isUsableItem) BrassBright else ParchmentIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 84.dp)
                )
            }
        }
    }
}
