package com.explorer.fileexplorer.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.explorer.fileexplorer.core.designsystem.R as DesignSystemR
import kotlin.math.max
import kotlin.math.min

/**
 * Frozen Stage 10 Persistent Zero-Sum 3-Capsule Morphing Bottom Bar (`324.dp` rail).
 * Mount once at the root `Box` above the `NavHost` so capsules morph continuously across routes
 * and track Android 14+ `PredictiveBackHandler` 1:1.
 */
/** Tracks whether a modal foreground overlay (such as ModalNavigationDrawer) is open so the dock yields cleanly. */
val LocalModalOverlayOpen = compositionLocalOf<MutableState<Boolean>> { mutableStateOf(false) }

@Immutable
data class DockSpec(
    val leftW: Float,
    val leftGap: Float,
    val centerW: Float,
    val rightGap: Float,
    val rightW: Float,
    val leftIconMorph: Float = 0f, // 0f = Back arrow, 1f = Close X
    val isRootTabs: Boolean = false,
    val centerTitle: String = "",
    val isSearchMode: Boolean = false,
) {
    companion object {
        val RootFiles = DockSpec(0f, 0f, 263f, 9f, 52f, isRootTabs = true, centerTitle = "Files")
        val RootTools = DockSpec(0f, 0f, 263f, 9f, 52f, isRootTabs = true, centerTitle = "Tools")
        val Search = DockSpec(52f, 8f, 204f, 8f, 52f, leftIconMorph = 1f, isSearchMode = true)
        fun Detail(title: String) = DockSpec(52f, 8f, 164f, 8f, 92f, centerTitle = title)
        fun SubPageWithMenu(title: String) = DockSpec(52f, 8f, 204f, 8f, 52f, centerTitle = title)
        fun SettingsHeading(title: String) = DockSpec(52f, 8f, 264f, 0f, 0f, centerTitle = title)
    }
}

fun lerpDockSpec(from: DockSpec, to: DockSpec, fraction: Float): DockSpec {
    val t = fraction.coerceIn(0f, 1f)
    return DockSpec(
        leftW = lerp(from.leftW, to.leftW, t),
        leftGap = lerp(from.leftGap, to.leftGap, t),
        centerW = lerp(from.centerW, to.centerW, t),
        rightGap = lerp(from.rightGap, to.rightGap, t),
        rightW = lerp(from.rightW, to.rightW, t),
        leftIconMorph = lerp(from.leftIconMorph, to.leftIconMorph, t),
        isRootTabs = if (t < 0.5f) from.isRootTabs else to.isRootTabs,
        centerTitle = if (t < 0.5f) from.centerTitle else to.centerTitle,
        isSearchMode = if (t < 0.5f) from.isSearchMode else to.isSearchMode,
    )
}

/** Off-the-shelf Material 3 Expressive connected list container shape (`24.dp` outer, `4.dp` inner). */
fun connectedListItemShape(index: Int, count: Int): Shape = when {
    count <= 1 -> RoundedCornerShape(24.dp)
    index == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    index == count - 1 -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    else -> RoundedCornerShape(4.dp)
}

private val LockedDockSpring = spring<Float>(dampingRatio = 0.95f, stiffness = 920f)

@Composable
fun MorphingBottomBar(
    spec: DockSpec,
    previousSpec: DockSpec? = null,
    predictiveBackProgress: Float = 0f,
    activeRootTab: Int = 0,
    isCompactScrolled: Boolean = false,
    onSelectRootTab: (Int) -> Unit = {},
    onLeftClick: () -> Unit = {},
    onRightClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val effectiveSpec = if (previousSpec != null && predictiveBackProgress > 0.001f) {
        lerpDockSpec(spec, previousSpec, predictiveBackProgress)
    } else {
        spec
    }

    val leftW by animateFloatAsState(effectiveSpec.leftW, LockedDockSpring, label = "dock_lw")
    val leftGap by animateFloatAsState(effectiveSpec.leftGap, LockedDockSpring, label = "dock_lg")
    val centerW by animateFloatAsState(effectiveSpec.centerW, LockedDockSpring, label = "dock_cw")
    val rightGap by animateFloatAsState(effectiveSpec.rightGap, LockedDockSpring, label = "dock_rg")
    val rightW by animateFloatAsState(effectiveSpec.rightW, LockedDockSpring, label = "dock_rw")
    val iconMorph by animateFloatAsState(effectiveSpec.leftIconMorph, LockedDockSpring, label = "dock_morph")

    val dockScale by animateFloatAsState(
        targetValue = if (effectiveSpec.isRootTabs && isCompactScrolled) 0.84f else 1f,
        animationSpec = LockedDockSpring,
        label = "dock_scroll_scale",
    )

    val surfaceColor = MaterialTheme.colorScheme.surface
    val capsuleBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val onCapsule = MaterialTheme.colorScheme.onSurface

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.Transparent, surfaceColor.copy(alpha = 0.92f)),
                ),
            )
            .navigationBarsPadding()
            .padding(bottom = 10.dp, top = 16.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val fitScale = min(1f, ((maxWidth.value - 22f) / 324f).coerceAtLeast(0.5f))
        val finalScale = fitScale * dockScale

        Row(
            modifier = Modifier
                .width(324.dp)
                .height(52.dp)
                .graphicsLayer {
                    scaleX = finalScale
                    scaleY = finalScale
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // capLeft (Back / Close morph)
            if (leftW > 0.5f) {
                val leftAlpha = min(1f, leftW / 22f)
                Surface(
                    shape = CircleShape,
                    color = capsuleBg,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .width(leftW.dp)
                        .height(52.dp)
                        .graphicsLayer { alpha = leftAlpha }
                        .clip(CircleShape)
                        .clickable(enabled = leftW > 20f, role = Role.Button, onClick = onLeftClick),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        MorphingBackCloseIcon(
                            morph = iconMorph,
                            color = onCapsule,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            if (leftGap > 0.5f) Spacer(Modifier.width(leftGap.dp))

            // capCenter (Root Tabs OR Sub-Page/Settings Heading)
            Surface(
                shape = CircleShape,
                color = capsuleBg,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .width(centerW.dp)
                    .height(52.dp),
            ) {
                if (effectiveSpec.isRootTabs) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RootDockTabPill(
                            label = stringResource(DesignSystemR.string.files),
                            isSelected = activeRootTab == 0,
                            onClick = { onSelectRootTab(0) },
                            modifier = Modifier.weight(1f),
                        )
                        RootDockTabPill(
                            label = stringResource(DesignSystemR.string.tools),
                            isSelected = activeRootTab == 1,
                            onClick = { onSelectRootTab(1) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = if (effectiveSpec.isSearchMode) stringResource(DesignSystemR.string.search) else effectiveSpec.centerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = onCapsule,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (rightGap > 0.5f) Spacer(Modifier.width(rightGap.dp))

            // capRight (Search / Overflow / Detail Actions)
            if (rightW > 0.5f) {
                val rightAlpha = min(1f, rightW / 22f)
                val rightBg = if (effectiveSpec.isRootTabs) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    capsuleBg
                }
                val rightFg = if (effectiveSpec.isRootTabs) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    onCapsule
                }
                Surface(
                    shape = CircleShape,
                    color = rightBg,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .width(rightW.dp)
                        .height(52.dp)
                        .graphicsLayer { alpha = rightAlpha }
                        .clip(CircleShape)
                        .clickable(enabled = rightW > 20f, role = Role.Button, onClick = onRightClick),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (effectiveSpec.isRootTabs) Icons.Filled.Search else Icons.Filled.MoreVert,
                            contentDescription = stringResource(if (effectiveSpec.isRootTabs) DesignSystemR.string.search else DesignSystemR.string.more),
                            tint = rightFg,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RootDockTabPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
    val fg = if (isSelected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(CircleShape)
            .background(bg)
            .semantics { selected = isSelected }
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
private fun MorphingBackCloseIcon(
    morph: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = 2.2.dp.toPx()
        val m = morph.coerceIn(0f, 1f)

        drawLine(
            color = color,
            start = Offset(lerp(19f, 18f, m) * sx, lerp(12f, 6f, m) * sy),
            end = Offset(lerp(5f, 6f, m) * sx, lerp(12f, 18f, m) * sy),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(lerp(12f, 6f, m) * sx, lerp(5f, 6f, m) * sy),
            end = Offset(lerp(5f, 18f, m) * sx, lerp(12f, 18f, m) * sy),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        val tailAlpha = max(0f, 1f - m * 2.4f)
        if (tailAlpha > 0.01f) {
            drawLine(
                color = color.copy(alpha = tailAlpha),
                start = Offset(12f * sx, 19f * sy),
                end = Offset(5f * sx, 12f * sy),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}
