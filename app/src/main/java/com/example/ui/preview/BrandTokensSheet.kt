package com.example.ui.preview

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.VitaraAppIconTile
import com.example.ui.components.VitaraLogoMark
import com.example.ui.components.VitaraWordmarkLockup
import com.example.ui.theme.ForestPrimaryLight
import com.example.ui.theme.ForestSlateCaptionLight
import com.example.ui.theme.HairlineOutlineLight
import com.example.ui.theme.InkTextLight
import com.example.ui.theme.PureSurfaceLight
import com.example.ui.theme.SecondaryMutedLight
import com.example.ui.theme.WarmBackgroundLight
import com.example.ui.theme.tabular

/**
 * Interactive Brand Identity & Design System Token Specification screen
 * showcasing VITARA's App Icon, Splash Screen rules, Color Palette,
 * Typography scale with tabular numerals, Radii, and Transition Timing.
 */
@Composable
fun BrandTokensScreen(
    onReplaySplash: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("brand_tokens_back"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                )
            }
            Text(
                text = "Brand & Design Tokens",
                style = MaterialTheme.typography.titleLarge,
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. App Icon & Brand Mark Lockup
            item(key = "app_icon") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text("App Icon & Mark", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                VitaraAppIconTile(size = 84.dp)
                                Text(
                                    text = "Inverted Icon",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(19.dp))
                                        .background(WarmBackgroundLight)
                                        .border(1.dp, HairlineOutlineLight, RoundedCornerShape(19.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    VitaraWordmarkLockup(
                                        stacked = true,
                                        markSize = 36.dp,
                                        tint = ForestPrimaryLight,
                                    )
                                }
                                Text(
                                    text = "Primary Lockup",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Scalability (16–40 dp)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                VitaraLogoMark(size = 16.dp, tint = InkTextLight)
                                VitaraLogoMark(size = 24.dp, tint = ForestPrimaryLight)
                                VitaraLogoMark(size = 40.dp, tint = ForestPrimaryLight)
                            }
                        }

                        Text(
                            text = "Three overlapping symmetrical rings represent culture, place, and rhythm—uniform stroke weight with zero gradients or decorative tropes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // 2. Splash Screen Foundations
            item(key = "splash_spec") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Splash Screen Architecture", style = MaterialTheme.typography.titleMedium)
                        SpecRow("Cold-start background", "#F8F7F3 (Warm Cream)")
                        SpecRow("Optical center mark", "84 dp · #1A5C3F")
                        SpecRow("Grounding caption", "\"Health plans built for you.\"")
                        SpecRow("Transition timing", "380 ms ease-out dissolve")
                        SpecRow("Reduce Motion fallback", "Instant crossfade (0 ms)")
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onReplaySplash,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("brand_replay_splash_button"),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Preview Splash Transition")
                        }
                    }
                }
            }

            // 3. Color Palette
            item(key = "colors") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Color Tokens", style = MaterialTheme.typography.titleMedium)
                        ColorTokenRow("Canvas / Warm Cream", "#F8F7F3", WarmBackgroundLight)
                        ColorTokenRow("Elevated Surface / Pure White", "#FFFFFF", PureSurfaceLight)
                        ColorTokenRow("Primary / Deep Forest Green", "#1A5C3F", ForestPrimaryLight)
                        ColorTokenRow("Primary Ink / Deep Charcoal", "#161614", InkTextLight)
                        ColorTokenRow("Secondary / Warm Slate Gray", "#595A55", SecondaryMutedLight)
                        ColorTokenRow("Grounding / Forest-Slate", "#4A6156", ForestSlateCaptionLight)
                        ColorTokenRow("Hairline / Soft Stone", "#DCD9D0", HairlineOutlineLight)
                    }
                }
            }

            // 4. Typography & Radii
            item(key = "typography") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Type Scale & Grid", style = MaterialTheme.typography.titleMedium)
                        Text("Large Title · 34 sp Bold", style = MaterialTheme.typography.displaySmall)
                        Text("Section Heading · 21 sp SemiBold", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Tabular numerals: 9:00 AM · 340 kcal · 64°F · 1.4 / 2.5 L",
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SpecRow("Spacing grid", "Strict 4 dp base unit")
                        SpecRow("Card corner radius", "16 dp – 20 dp inset grouped")
                        SpecRow("Minimum touch target", "48 dp × 48 dp")
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorTokenRow(
    name: String,
    hex: String,
    color: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color)
                .border(1.dp, HairlineOutlineLight, RoundedCornerShape(8.dp)),
        )
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = hex,
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SpecRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
