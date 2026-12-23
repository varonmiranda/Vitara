package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ForestPrimaryLight
import com.example.ui.theme.ForestSlateCaptionLight
import com.example.ui.theme.VitaraWordmarkStyle
import com.example.ui.theme.WarmBackgroundLight

/**
 * Refined geometric brand mark for VITARA.
 * Three balanced overlapping rings represent culture, place, and rhythm,
 * grounded by a quiet central keystone dot. Uniform stroke weight reads cleanly
 * from 16.dp inline badges up to 1024px app icons.
 */
@Composable
fun VitaraLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color = MaterialTheme.colorScheme.primary,
    contentDescription: String? = stringResource(R.string.cd_vitara_logo),
) {
    val semanticsMod = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else {
        modifier
    }

    Canvas(modifier = semanticsMod.size(size)) {
        val side = this.size.minDimension
        val unit = side / 108f
        val strokeWidth = (3.8f * unit).coerceAtLeast(1.4f)
        val radius = 18.4f * unit
        val center = Offset(side / 2f, side / 2f)

        // Exact 120° triad around center
        val triadOffset = 12.0f * unit
        val ringCenters = listOf(
            Offset(center.x, center.y - triadOffset),                         // Top: Rhythm
            Offset(center.x - triadOffset * 0.866f, center.y + triadOffset * 0.5f), // Left: Culture
            Offset(center.x + triadOffset * 0.866f, center.y + triadOffset * 0.5f), // Right: Place
        )

        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        ringCenters.forEach { ringCenter ->
            drawCircle(
                color = tint,
                radius = radius,
                center = ringCenter,
                style = stroke,
            )
        }

        // Quiet center keystone dot grounding the three overlapping dimensions
        drawCircle(
            color = tint,
            radius = 2.8f * unit,
            center = Offset(center.x, center.y + 0.5f * unit),
        )
    }
}

/**
 * Horizontal or stacked VITARA emblem + tracked uppercase wordmark lockup.
 */
@Composable
fun VitaraWordmarkLockup(
    modifier: Modifier = Modifier,
    stacked: Boolean = false,
    markSize: Dp = 28.dp,
    tint: Color = MaterialTheme.colorScheme.primary,
) {
    if (stacked) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            VitaraLogoMark(size = markSize, tint = tint)
            Text(
                text = "VITARA",
                style = VitaraWordmarkStyle.copy(
                    fontSize = 22.sp,
                    letterSpacing = 6.2.sp,
                ),
                color = tint,
            )
        }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            VitaraLogoMark(size = markSize, tint = tint)
            Text(
                text = "VITARA",
                style = VitaraWordmarkStyle.copy(
                    fontSize = 15.sp,
                    letterSpacing = 3.6.sp,
                ),
                color = tint,
            )
        }
    }
}

/**
 * App Icon tile preview matching the inverted adaptive launcher icon colorway
 * (Warm Cream emblem on Deep Forest Green squircle).
 */
@Composable
fun VitaraAppIconTile(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
) {
    val cornerRadius = size * 0.225f // Apple continuous squircle proportion
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(ForestPrimaryLight),
        contentAlignment = Alignment.Center,
    ) {
        VitaraLogoMark(
            size = size * 0.72f,
            tint = WarmBackgroundLight,
            contentDescription = "VITARA app icon",
        )
    }
}

/**
 * Full-bleed native launch/splash screen foundation.
 * Matches the Warm Cream cold-start window background so there is zero flash.
 * Zero loading spinners, progress bars, or marketing clutter.
 */
@Composable
fun VitaraSplashScreen(
    modifier: Modifier = Modifier,
    backgroundColor: Color = WarmBackgroundLight,
    emblemColor: Color = ForestPrimaryLight,
    captionColor: Color = ForestSlateCaptionLight,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Optical center (slightly above geometric midpoint per Apple HIG)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            VitaraWordmarkLockup(
                stacked = true,
                markSize = 84.dp,
                tint = emblemColor,
            )
        }

        // Quiet grounding anchor above the home indicator / nav bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = captionColor,
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
