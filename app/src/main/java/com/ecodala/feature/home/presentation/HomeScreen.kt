package com.ecodala.feature.home.presentation

import com.ecodala.core.ui.theme.EcoPalette
import com.ecodala.core.ui.theme.EcoTypeScale
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.androidx.compose.koinViewModel
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.ui.adaptive.horizontalScreenPadding
import com.ecodala.core.ui.adaptive.isCompactHeight
import com.ecodala.core.ui.adaptive.isExtraCompactHeight
import com.ecodala.core.ui.theme.EcoDalaTheme
import com.ecodala.core.ui.theme.EcoGreen
import com.ecodala.core.ui.theme.EcoGreenLight

@Composable
fun HomeRoute(
    onMapClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onChallengesClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onTreeClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    androidx.lifecycle.compose.LifecycleResumeEffect(viewModel) {
        viewModel.refreshUser()
        onPauseOrDispose { }
    }

    androidx.compose.foundation.layout.Column(modifier) {
        com.ecodala.core.ui.components.DataStatus(
            uiState.isLoading, uiState.errorMessage, false, viewModel::loadPointsEconomy
        )
        if (!uiState.isLoading && uiState.errorMessage == null) {
            HomeScreen(
                uiState = uiState,
                selectedLanguageTag = uiState.selectedLanguageTag,
                onMapClick = onMapClick,
                onSubmitClick = onSubmitClick,
                onChallengesClick = onChallengesClick,
                onLeaderboardClick = onLeaderboardClick,
                onNotificationsClick = onNotificationsClick,
                onRatingClick = onLeaderboardClick,
                onTreeClick = onTreeClick,
                onAchievementsClick = onAchievementsClick,
                onLanguageSelected = viewModel::setAppLanguage,
                modifier = androidx.compose.ui.Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onMapClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onChallengesClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onRatingClick: () -> Unit,
    onTreeClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedLanguageTag: String = "en",
    onLanguageSelected: (String) -> Unit = {}
) {
    val strings = LocalEcoStrings.current
    val compactHeight = isCompactHeight()
    val extraCompactHeight = isExtraCompactHeight()
    val horizontalPadding = horizontalScreenPadding(regular = 16.dp, compact = 16.dp)
    val pageTopPadding = if (compactHeight) 8.dp else 12.dp
    val smallGap = if (compactHeight) 12.dp else 16.dp
    val sectionGap = if (compactHeight) 16.dp else 24.dp

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding)
                .padding(top = pageTopPadding, bottom = 18.dp)
        ) {
            HomeHeader(
                selectedLanguageTag = selectedLanguageTag,
                onLanguageSelected = onLanguageSelected,
                onNotificationsClick = onNotificationsClick
            )

            Spacer(modifier = Modifier.height(smallGap))

            EcoRatingCard(
                points = uiState.ecoPoints,
                rank = uiState.globalRank,
                level = uiState.level,
                ratingTitle = uiState.ratingTitle,
                pointsToNextLevel = uiState.pointsToNextLevel,
                progressPercent = uiState.treeProgressPercent,
                compactHeight = compactHeight,
                onClick = onRatingClick
            )

            Spacer(modifier = Modifier.height(smallGap))

            androidx.compose.material3.Button(
                onClick = onSubmitClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.AddCircleOutline, null)
                Spacer(Modifier.size(8.dp))
                Text(strings.submitWaste, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(smallGap))

            MonthlyImpactCard(
                points = uiState.thisMonthPoints,
                recycledKg = uiState.thisMonthKg,
                submissions = uiState.thisMonthSubmissions,
                streakDays = uiState.streakDays,
                bestStreakDays = uiState.longestStreakDays
            )

            Spacer(modifier = Modifier.height(smallGap))

            VirtualTreeCard(
                progressPercent = uiState.treeProgressPercent,
                level = uiState.level,
                compactHeight = compactHeight,
                onClick = onTreeClick
            )

            Spacer(modifier = Modifier.height(sectionGap))

            Text(
                text = strings.quickActions,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = EcoTypeScale.Size12,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )

            Spacer(modifier = Modifier.height(if (compactHeight) 10.dp else 14.dp))

            QuickActionsRow(
                compactHeight = extraCompactHeight,
                onMapClick = onMapClick,
                onSubmitClick = onSubmitClick,
                onChallengesClick = onChallengesClick,
                onLeaderboardClick = onLeaderboardClick
            )

            Spacer(modifier = Modifier.height(sectionGap))

            RecentAchievementsCard(
                achievements = uiState.achievements,
                onClick = onAchievementsClick
            )
        }
    }
}

@Composable
private fun MonthlyImpactCard(
    points: Int,
    recycledKg: Double,
    submissions: Int,
    streakDays: Int,
    bestStreakDays: Int
) {
    val strings = LocalEcoStrings.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.thisMonthImpact,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.streakSummary(streakDays, bestStreakDays),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(EcoGreen.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Whatshot,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ImpactMetric(
                    icon = Icons.Filled.Recycling,
                    value = "${recycledKg.toInt()} kg",
                    label = strings.recycled,
                    modifier = Modifier.weight(1f)
                )
                ImpactMetric(
                    icon = Icons.Filled.Spa,
                    value = "+$points",
                    label = strings.pointsLabel,
                    modifier = Modifier.weight(1f)
                )
                ImpactMetric(
                    icon = Icons.Filled.TaskAlt,
                    value = submissions.toString(),
                    label = strings.submits,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ImpactMetric(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = EcoTypeScale.Size11,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun HomeHeader(
    selectedLanguageTag: String,
    onLanguageSelected: (String) -> Unit,
    onNotificationsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "EcoDala",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeLanguageSwitcher(
                selectedLanguageTag = selectedLanguageTag,
                onLanguageSelected = onLanguageSelected
            )

            Box {
                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier
                        .size(42.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = LocalEcoStrings.current.notifications,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

            }
        }
    }
}

@Composable
private fun HomeLanguageSwitcher(
    selectedLanguageTag: String,
    onLanguageSelected: (String) -> Unit
) {
    val options = listOf("en" to "EN", "ru" to "RU", "kk" to "KZ")

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { (tag, label) ->
            Text(
                text = label,
                modifier = Modifier
                    .clip(RoundedCornerShape(15.dp))
                    .background(if (selectedLanguageTag == tag) EcoGreen else Color.Transparent)
                    .clickable { onLanguageSelected(tag) }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                color = if (selectedLanguageTag == tag) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EcoRatingCard(
    points: Int,
    rank: Int,
    level: Int,
    ratingTitle: String,
    pointsToNextLevel: Int,
    progressPercent: Int,
    compactHeight: Boolean,
    onClick: () -> Unit
) {
    val strings = LocalEcoStrings.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compactHeight) 132.dp else 154.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(EcoPalette.Green44, EcoPalette.Green25)
                    )
                )
                .padding(if (compactHeight) 14.dp else 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.currentEcoRating,
                        color = Color.White.copy(alpha = 0.82f),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.points(points),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.ecoRatingTitle(level),
                        color = Color.White.copy(alpha = 0.86f),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }

                EcoLevelRing(
                    level = level,
                    progressPercent = progressPercent
                )
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 10.dp else 14.dp))

            LinearProgressIndicator(
                progress = { progressPercent.coerceIn(0, 100) / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.24f)
            )

            Spacer(modifier = Modifier.height(9.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (rank > 0) strings.globalRank(rank) else "—",
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = if (pointsToNextLevel == 0) strings.level(10) else strings.xpToGo(pointsToNextLevel),
                    color = Color.White.copy(alpha = 0.86f),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun EcoLevelRing(
    level: Int,
    progressPercent: Int
) {
    Box(
        modifier = Modifier.size(62.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = (size.minDimension - stroke) / 2f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
            )
            drawArc(
                color = Color.White,
                startAngle = -90f,
                sweepAngle = progressPercent.coerceIn(0, 100) * 3.6f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                ),
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = level.toString(),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = LocalEcoStrings.current.level(level).filter { it.isLetter() }.uppercase(),
                color = Color.White.copy(alpha = 0.72f),
                fontSize = EcoTypeScale.Size9,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun VirtualTreeCard(
    progressPercent: Int,
    level: Int,
    compactHeight: Boolean,
    onClick: () -> Unit
) {
    val strings = LocalEcoStrings.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compactHeight) 104.dp else 122.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (compactHeight) 12.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TreeThumbnail(level = level)

            Spacer(modifier = Modifier.size(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.virtualTreeTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = if (level >= com.ecodala.core.domain.model.EcoRatingCalculator.MaxLevel) strings.level(level) else strings.progressToLevel(progressPercent, level + 1),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progressPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TreeThumbnail(level: Int) {
    val strings = LocalEcoStrings.current

    Box(
        modifier = Modifier
            .size(width = 92.dp, height = 72.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(EcoGreenLight),
        contentAlignment = Alignment.BottomEnd
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawTreeIllustration()
        }

        Text(
            text = strings.level(level),
            modifier = Modifier
                .padding(5.dp)
                .background(EcoGreen, RoundedCornerShape(8.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
            color = Color.White,
            fontSize = EcoTypeScale.Size9,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun QuickActionsRow(
    compactHeight: Boolean,
    onMapClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onChallengesClick: () -> Unit,
    onLeaderboardClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val strings = LocalEcoStrings.current
        QuickActionItem(strings.map, Icons.Filled.Map, compactHeight, onMapClick)
        QuickActionItem(strings.submit, Icons.Filled.AddCircleOutline, compactHeight, onSubmitClick)
        QuickActionItem(strings.challenges, Icons.Filled.EmojiEvents, compactHeight, onChallengesClick)
        QuickActionItem(strings.leads, Icons.Filled.Leaderboard, compactHeight, onLeaderboardClick)
    }
}

@Composable
private fun QuickActionItem(
    label: String,
    icon: ImageVector,
    compactHeight: Boolean,
    onClick: () -> Unit
) {
    val iconBoxSize = if (compactHeight) 48.dp else 56.dp
    val iconSize = if (compactHeight) 21.dp else 24.dp

    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconBoxSize)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(iconSize)
            )
        }
        Spacer(modifier = Modifier.height(if (compactHeight) 5.dp else 8.dp))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun RecentAchievementsCard(
    achievements: List<HomeAchievementUi>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LocalEcoStrings.current.recentAchievements,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = LocalEcoStrings.current.myAchievements,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            achievements.take(3).forEach { achievement ->
                AchievementRow(achievement = achievement)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AchievementRow(achievement: HomeAchievementUi) {
    val strings = LocalEcoStrings.current

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        val (background, iconTint, icon) = when (achievement.iconName) {
            "star" -> Triple(EcoPalette.Neutral95, EcoPalette.Blue51, Icons.Filled.Spa)
            "group" -> Triple(EcoPalette.Orange93, EcoPalette.Orange40, Icons.Filled.Recycling)
            else -> Triple(EcoPalette.Yellow93, EcoPalette.Orange45Variant2, Icons.Filled.EmojiEvents)
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .background(background, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.size(14.dp))

        Column {
            Text(
                text = strings.localizedAchievementTitle(achievement.title),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = localizeAchievementSubtitle(achievement.subtitle, strings),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun localizeAchievementSubtitle(value: String, strings: com.ecodala.core.localization.EcoStrings): String {
    if (value.isBlank()) return value
    val parts = value.split(" - ", limit = 2)
    return if (parts.size == 2) {
        "${parts[0].replace("pts", strings.pointsLabel.lowercase())} - ${strings.localizedDate(parts[1])}"
    } else {
        strings.localizedDate(value)
    }
}

private fun DrawScope.drawTreeIllustration() {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(EcoPalette.Green78Variant3, EcoPalette.Green90Variant3)
        ),
        size = size
    )
    drawRoundRect(
        color = EcoPalette.Orange28Variant2,
        topLeft = Offset(size.width * 0.48f, size.height * 0.46f),
        size = Size(size.width * 0.08f, size.height * 0.32f),
        cornerRadius = CornerRadius(5.dp.toPx())
    )
    drawCircle(EcoPalette.Green54Variant5, size.width * 0.13f, Offset(size.width * 0.42f, size.height * 0.38f))
    drawCircle(EcoPalette.Green47, size.width * 0.15f, Offset(size.width * 0.55f, size.height * 0.32f))
    drawCircle(EcoPalette.Green59, size.width * 0.11f, Offset(size.width * 0.62f, size.height * 0.47f))
    drawOval(
        color = EcoPalette.Orange30,
        topLeft = Offset(size.width * 0.20f, size.height * 0.78f),
        size = Size(size.width * 0.64f, size.height * 0.10f)
    )
    drawOval(
        color = EcoPalette.Green17Variant4,
        topLeft = Offset(size.width * 0.24f, size.height * 0.80f),
        size = Size(size.width * 0.58f, size.height * 0.05f)
    )
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun HomeScreenPreview() {
    EcoDalaTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        HomeScreen(
            uiState = HomeUiState(),
            onMapClick = {},
            onSubmitClick = {},
            onChallengesClick = {},
            onLeaderboardClick = {},
            onNotificationsClick = {},
            onRatingClick = {},
            onTreeClick = {},
            onAchievementsClick = {}
        )
    }
}
