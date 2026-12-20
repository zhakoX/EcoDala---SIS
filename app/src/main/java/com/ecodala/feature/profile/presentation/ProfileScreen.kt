package com.ecodala.feature.profile.presentation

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.Yard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import com.ecodala.core.data.dummy.DummyEcoData
import com.ecodala.core.domain.model.EcoUser
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.ui.components.EcoErrorState
import com.ecodala.core.ui.components.EcoInlineLoading
import com.ecodala.core.ui.theme.EcoDalaTheme
import com.ecodala.core.ui.theme.EcoGreen

@Composable
fun ProfileRoute(
    onBackClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onRecyclingHistoryClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSupportClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dirty = uiState.isEditingProfile &&
        (uiState.editFullName != uiState.user.fullName || uiState.editEmail != uiState.user.email)
    val guard = com.ecodala.core.navigation.LocalDraftGuard.current
    val guardedBack = com.ecodala.core.navigation.draftBack(
        dirty, uiState.saving, onBackClick, viewModel::cancelProfileEdit
    )
    val confirmLogout = com.ecodala.core.navigation.confirmation(com.ecodala.R.string.confirm_logout) {
        viewModel.logout(onLogoutClick)
    }

    ProfileScreen(
        user = uiState.user,
        uiState = uiState,
        onBackClick = guardedBack,
        onAchievementsClick = { guard.navigate(onAchievementsClick) },
        onRecyclingHistoryClick = { guard.navigate(onRecyclingHistoryClick) },
        onNotificationsClick = { guard.navigate(onNotificationsClick) },
        onSettingsClick = { guard.navigate(onSettingsClick) },
        onSupportClick = { guard.navigate(onSupportClick) },
        onLogoutClick = { guard.navigate(confirmLogout) },
        onEditProfileClick = viewModel::startProfileEdit,
        onCancelProfileEdit = { guard.navigate(viewModel::cancelProfileEdit) },
        onSaveProfileClick = viewModel::saveProfile,
        onFullNameChange = viewModel::onEditFullNameChange,
        onEmailChange = viewModel::onEditEmailChange,
        onRetryClick = viewModel::retry,
        modifier = modifier
    )
}

@Composable
fun ProfileScreen(
    user: EcoUser,
    onBackClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onRecyclingHistoryClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSupportClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    uiState: ProfileUiState = ProfileUiState(),
    onEditProfileClick: () -> Unit = {},
    onCancelProfileEdit: () -> Unit = {},
    onSaveProfileClick: () -> Unit = {},
    onFullNameChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            ProfileTopBar(
                onBackClick = onBackClick,
                onSettingsClick = onSettingsClick
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileHeader(user = user)
                if (uiState.globalRank > 0) {
                    Text(
                        LocalEcoStrings.current.globalRank(uiState.globalRank),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (uiState.profileSaved) {
                    Text(
                        text = if (uiState.emailPending) androidx.compose.ui.res.stringResource(com.ecodala.R.string.email_pending)
                            else LocalEcoStrings.current.profileUpdated,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (!uiState.isLoading && uiState.errorMessage == null && uiState.totalPoints == 0) {
                    Text(androidx.compose.ui.res.stringResource(com.ecodala.R.string.saved_empty))
                }
                if (uiState.invalid && uiState.isEditingProfile) {
                    Text(androidx.compose.ui.res.stringResource(com.ecodala.R.string.invalid_profile), color = MaterialTheme.colorScheme.error)
                }
                if (uiState.isLoading || uiState.saving) {
                    EcoInlineLoading(label = androidx.compose.ui.res.stringResource(com.ecodala.R.string.data_refresh))
                    Spacer(modifier = Modifier.height(12.dp))
                }

                uiState.errorMessage?.let {
                    EcoErrorState(
                        message = androidx.compose.ui.res.stringResource(com.ecodala.R.string.data_failed),
                        onRetryClick = onRetryClick
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (uiState.isEditingProfile) {
                    EditProfileCard(
                        fullName = uiState.editFullName,
                        email = uiState.editEmail,
                        onFullNameChange = onFullNameChange,
                        onEmailChange = onEmailChange,
                        onSaveClick = onSaveProfileClick,
                        onCancelClick = onCancelProfileEdit
                    )
                } else {
                    EditProfileButton(onClick = onEditProfileClick)
                }

                Spacer(modifier = Modifier.height(18.dp))

                StatsRow(uiState = uiState)

                Spacer(modifier = Modifier.height(18.dp))

                StreakStatusCard(uiState = uiState)

                Spacer(modifier = Modifier.height(18.dp))

                val rating = com.ecodala.core.domain.model.EcoRatingCalculator.calculate(uiState.totalPoints)
                SustainabilityScoreCard(
                    score = rating.progressPercent,
                    monthlyPoints = uiState.thisMonthPoints,
                    nextLevel = (rating.level + 1).coerceAtMost(com.ecodala.core.domain.model.EcoRatingCalculator.MaxLevel)
                )

                Spacer(modifier = Modifier.height(16.dp))

                ProfileMenu(
                    hasUnread = uiState.hasUnread,
                    onAchievementsClick = onAchievementsClick,
                    onRecyclingHistoryClick = onRecyclingHistoryClick,
                    onNotificationsClick = onNotificationsClick,
                    onSettingsClick = onSettingsClick,
                    onSupportClick = onSupportClick
                )

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onLogoutClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EcoPalette.Green83,
                        contentColor = EcoGreen
                    )
                ) {
                    Text(
                        text = LocalEcoStrings.current.logout,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun EditProfileButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(EcoGreen.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.size(7.dp))
        Text(
            text = LocalEcoStrings.current.editProfile,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EditProfileCard(
    fullName: String,
    email: String,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val strings = LocalEcoStrings.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.editAccountInfo,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            ProfileInput(
                label = strings.fullName,
                value = fullName,
                onValueChange = onFullNameChange
            )
            ProfileInput(
                label = strings.emailAddress,
                value = email,
                onValueChange = onEmailChange
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onSaveClick,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onCancelClick,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(strings.cancel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ProfileInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = EcoTypeScale.Size14,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun StreakStatusCard(uiState: ProfileUiState) {
    val strings = LocalEcoStrings.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(EcoGreen.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Whatshot,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.streakSummary(uiState.streakDays, uiState.longestStreakDays).substringBefore(" - "),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.streakSummary(uiState.streakDays, uiState.longestStreakDays).substringAfter(" - "),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ProfileTopBar(
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = androidx.compose.ui.res.stringResource(com.ecodala.R.string.navigate_back),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "EcoDala",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = LocalEcoStrings.current.settings,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileHeader(user: EcoUser) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.BottomCenter) {
            Avatar(userName = user.fullName)
            Text(
                text = LocalEcoStrings.current.level(user.level),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(EcoGreen)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                color = Color.White,
                fontSize = EcoTypeScale.Size9,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = user.fullName,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (user.joinedAt.isNotBlank()) {
            Text(
                text = LocalEcoStrings.current.memberSince(user.joinedAt),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun Avatar(userName: String) {
    Box(
        modifier = Modifier
            .size(86.dp)
            .clip(CircleShape)
            .background(EcoPalette.Green91Variant2),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawProfileAvatar(userName)
        }
    }
}

@Composable
private fun StatsRow(uiState: ProfileUiState) {
    val strings = LocalEcoStrings.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            icon = Icons.Filled.Recycling,
            value = uiState.thisMonthKg.toInt().toString(),
            label = strings.kgWaste + " · " + androidx.compose.ui.res.stringResource(com.ecodala.R.string.progress_month),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = Icons.Filled.Spa,
            value = uiState.totalPoints.toString(),
            label = strings.pointsLabel,
            modifier = Modifier.weight(1f),
            highlighted = true
        )
        StatCard(
            icon = Icons.Filled.Yard,
            value = uiState.trees.toString(),
            label = androidx.compose.ui.res.stringResource(com.ecodala.R.string.tree_level_label),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Card(
        modifier = modifier.heightIn(min = 100.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) EcoGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = value,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = EcoTypeScale.Size11
            )
        }
    }
}

@Composable
private fun SustainabilityScoreCard(score: Int, monthlyPoints: Int, nextLevel: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = LocalEcoStrings.current.sustainabilityScore,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = androidx.compose.ui.res.stringResource(com.ecodala.R.string.progress_month) +
                            " · " + LocalEcoStrings.current.points(monthlyPoints),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                ScoreRing(score = score)
            }

            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(EcoPalette.Neutral90Variant2)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (score == 100) LocalEcoStrings.current.level(nextLevel)
                        else LocalEcoStrings.current.progressToNextLevel(nextLevel),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Filled.BarChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ScoreRing(score: Int) {
    val progressColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier.size(86.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = EcoPalette.Neutral90,
                radius = size.minDimension / 2 - 6.dp.toPx(),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 7.dp.toPx())
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * score / 100f,
                useCenter = false,
                topLeft = Offset(6.dp.toPx(), 6.dp.toPx()),
                size = Size(size.width - 12.dp.toPx(), size.height - 12.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 7.dp.toPx())
            )
        }
        Text(
            text = "$score%",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ProfileMenu(
    hasUnread: Boolean,
    onAchievementsClick: () -> Unit,
    onRecyclingHistoryClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSupportClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val strings = LocalEcoStrings.current
        ProfileMenuItem(Icons.Filled.EmojiEvents, strings.myAchievements, onAchievementsClick)
        ProfileMenuItem(Icons.Filled.History, strings.recyclingHistory, onRecyclingHistoryClick)
        ProfileMenuItem(Icons.Filled.Notifications, strings.notifications, onNotificationsClick, showDot = hasUnread)
        ProfileMenuItem(Icons.Filled.Settings, strings.settings, onSettingsClick)
        ProfileMenuItem(Icons.Filled.SupportAgent, strings.support, onSupportClick)
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    showDot: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        if (showDot) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(EcoPalette.Red55, CircleShape)
            )
            Spacer(modifier = Modifier.size(10.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun DrawScope.drawProfileAvatar(userName: String) {
    drawCircle(
        brush = Brush.verticalGradient(listOf(EcoPalette.Green26, EcoPalette.Green11)),
        radius = size.minDimension / 2
    )
    drawCircle(
        color = EcoPalette.Orange60,
        radius = size.minDimension * 0.16f,
        center = Offset(size.width * 0.50f, size.height * 0.34f)
    )
    drawRoundRect(
        color = EcoPalette.Green34Variant2,
        topLeft = Offset(size.width * 0.31f, size.height * 0.56f),
        size = Size(size.width * 0.38f, size.height * 0.28f),
        cornerRadius = CornerRadius(size.width * 0.12f)
    )
    drawOval(
        color = EcoPalette.Neutral09,
        topLeft = Offset(size.width * 0.35f, size.height * 0.16f),
        size = Size(size.width * 0.30f, size.height * 0.18f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.10f),
        radius = size.minDimension * 0.42f,
        center = Offset(size.width * 0.28f, size.height * 0.20f)
    )
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun ProfileScreenPreview() {
    EcoDalaTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        ProfileScreen(
            user = DummyEcoData.currentUser,
            onBackClick = {},
            onAchievementsClick = {},
            onRecyclingHistoryClick = {},
            onNotificationsClick = {},
            onSettingsClick = {},
            onSupportClick = {},
            onLogoutClick = {}
        )
    }
}
