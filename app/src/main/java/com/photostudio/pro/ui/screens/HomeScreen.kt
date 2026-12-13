package com.photostudio.pro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.photostudio.pro.model.StudioTemplate
import com.photostudio.pro.ui.theme.StudioColors

@Composable
fun HomeScreen(
    templates: List<StudioTemplate>,
    onPickPhoto: () -> Unit,
    onCreateBlankCanvas: (Int, Int) -> Unit,
    onSelectTemplate: (StudioTemplate) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.CanvasBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "PhotoStudio Pro",
                    color = StudioColors.TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "AI Photo Editor & Design Studio",
                    color = StudioColors.TextSecondary,
                    fontSize = 13.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(StudioColors.Primary, StudioColors.AccentCyan)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Studio",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF4F37B2), Color(0xFF212B4A), Color(0xFF0E3E4B))
                    )
                )
                .border(1.dp, StudioColors.Primary.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                .clickable { onPickPhoto() }
                .padding(22.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = StudioColors.AccentCyan.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "PRO WORKSPACE",
                            color = StudioColors.AccentCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Open Photo in Studio",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Layers, AI Cutout, LUT Filters, Retouch & Vector Text",
                        color = StudioColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(StudioColors.Primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = "Open Photo",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Quick Start Tools",
            color = StudioColors.TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickToolCard(
                title = "AI Cutout",
                subtitle = "Remove BG",
                icon = Icons.Rounded.AutoFixHigh,
                accent = StudioColors.AccentCyan,
                modifier = Modifier.weight(1f),
                onClick = onPickPhoto
            )
            QuickToolCard(
                title = "Retouch",
                subtitle = "AI Face & Glow",
                icon = Icons.Rounded.Face,
                accent = StudioColors.AccentPink,
                modifier = Modifier.weight(1f),
                onClick = onPickPhoto
            )
            QuickToolCard(
                title = "Blank Art",
                subtitle = "1080×1080",
                icon = Icons.Rounded.Brush,
                accent = StudioColors.AccentGold,
                modifier = Modifier.weight(1f),
                onClick = { onCreateBlankCanvas(1080, 1080) }
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Canvas Formats",
            color = StudioColors.TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        val formats = listOf(
            Triple("Instagram Post", "1080 × 1080", Pair(1080, 1080)),
            Triple("Reels / TikTok", "1080 × 1920", Pair(1080, 1920)),
            Triple("YouTube Thumb", "1280 × 720", Pair(1280, 720)),
            Triple("Portrait Poster", "1080 × 1350", Pair(1080, 1350))
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(formats) { (title, dims, size) ->
                Surface(
                    color = StudioColors.SurfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .width(142.dp)
                        .border(1.dp, StudioColors.CardBorder, RoundedCornerShape(16.dp))
                        .clickable { onCreateBlankCanvas(size.first, size.second) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.AspectRatio,
                            contentDescription = null,
                            tint = StudioColors.PrimaryGlow
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = title,
                            color = StudioColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = dims,
                            color = StudioColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Canva-Style Templates",
            color = StudioColors.TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        templates.forEach { tpl ->
            Surface(
                color = StudioColors.SurfaceDark,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, StudioColors.CardBorder, RoundedCornerShape(18.dp))
                    .clickable { onSelectTemplate(tpl) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(tpl.backgroundColorArgb))
                            .border(2.dp, Color(tpl.accentColorArgb), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tpl.category.take(2).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tpl.title,
                            color = StudioColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${tpl.category} • ${tpl.width}×${tpl.height}",
                            color = StudioColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = StudioColors.TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = StudioColors.SurfaceElevated,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .border(1.dp, StudioColors.CardBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, color = StudioColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = StudioColors.TextMuted, fontSize = 11.sp)
        }
    }
}
