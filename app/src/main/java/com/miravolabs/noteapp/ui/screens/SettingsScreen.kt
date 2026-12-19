package com.miravolabs.noteapp.ui.screens

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.miravolabs.noteapp.data.repository.ThemeMode
import com.miravolabs.noteapp.ui.AppTopBar
import com.miravolabs.noteapp.ui.theme.Poppins
import kotlinx.coroutines.delay

data class ThemeOption(
    val mode: ThemeMode,
    val label: String,
    val icon: ImageVector
)

@Composable
fun SettingsScreen(
    currentTheme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onNavigateToAppInfo: () -> Unit,
    onNavigateToChangeLog: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val density = LocalDensity.current

    val themeOptions = remember {
        listOf(
            ThemeOption(ThemeMode.SYSTEM, "System", Icons.Rounded.BrightnessAuto),
            ThemeOption(ThemeMode.LIGHT, "Light", Icons.Default.LightMode),
            ThemeOption(ThemeMode.DARK, "Dark", Icons.Default.DarkMode)
        )
    }

    // Bottom-bar friendly instant GPU stagger (zero blank screen, zero layout jump)
    var card1Visible by remember { mutableStateOf(false) }
    var card2Visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        card1Visible = true
        delay(60)
        card2Visible = true
    }

    val card1Progress by animateFloatAsState(
        targetValue = if (card1Visible) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f),
        label = "SettingsCard1"
    )
    val card2Progress by animateFloatAsState(
        targetValue = if (card2Visible) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 380f),
        label = "SettingsCard2"
    )

    val card1OffsetPx = remember(density) { with(density) { 18.dp.toPx() } }
    val card2OffsetPx = remember(density) { with(density) { 26.dp.toPx() } }

    Scaffold(
        topBar = {
            Column {
                AppTopBar(
                    title = {
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val p = card1Progress.coerceIn(0f, 1f)
                        alpha = p
                        translationY = (1f - card1Progress) * card1OffsetPx
                        val scale = 0.96f + 0.04f * card1Progress
                        scaleX = scale
                        scaleY = scale
                    },
                shape = RoundedCornerShape(size = 24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Theme",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 18.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            themeOptions.forEachIndexed { _, option ->
                                val isSelected = currentTheme == option.mode

                                val iconScale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.08f else 0.95f,
                                    animationSpec = spring(
                                        dampingRatio = 0.6f,
                                        stiffness = 500f
                                    ),
                                    label = "ThemeIconScale"
                                )
                                val containerColor by animateColorAsState(
                                    targetValue = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        Color.Transparent
                                    },
                                    animationSpec = tween(
                                        durationMillis = 250,
                                        easing = FastOutSlowInEasing
                                    ),
                                    label = "ThemeContainerColor"
                                )
                                val contentColor by animateColorAsState(
                                    targetValue = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    animationSpec = tween(
                                        durationMillis = 250,
                                        easing = FastOutSlowInEasing
                                    ),
                                    label = "ThemeContentColor"
                                )

                                SegmentedButton(
                                    shape = CircleShape,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onThemeChange(option.mode)
                                    },
                                    selected = isSelected,
                                    icon = {
                                        Icon(
                                            imageVector = option.icon,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(SegmentedButtonDefaults.IconSize)
                                                .graphicsLayer {
                                                    scaleX = iconScale
                                                    scaleY = iconScale
                                                }
                                        )
                                    },
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = containerColor,
                                        activeContentColor = contentColor,
                                        inactiveContainerColor = containerColor,
                                        inactiveContentColor = contentColor,
                                        activeBorderColor = Color.Transparent,
                                        inactiveBorderColor = Color.Transparent
                                    )
                                ) {
                                    Text(
                                        text = option.label,
                                        fontFamily = Poppins,
                                        fontSize = 14.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val p = card2Progress.coerceIn(0f, 1f)
                        alpha = p
                        translationY = (1f - card2Progress) * card2OffsetPx
                        val scale = 0.96f + 0.04f * card2Progress
                        scaleX = scale
                        scaleY = scale
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        text = "About & Share",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    SettingsActionRow(
                        icon = Icons.Default.Share,
                        title = "Share this app",
                        onClickLabel = "Share this app",
                        onClick = {
                            val chooserTitle = "Share app"
                            val shareText =
                                "Discover Note, a beautiful and fast app designed for notes and tasks with a clean modern UI. Capture ideas, organize daily work, set reminders, and stay productive effortlessly. Simple, smooth, and secure, it helps you manage everything in one place. Try it today for free. Developed by Ahadujjaman Abir, Miravolabs."
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            val shareIntent = Intent.createChooser(intent, chooserTitle)
                            context.startActivity(shareIntent)
                        }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f),
                        thickness = 1.dp
                    )

                    SettingsActionRow(
                        icon = Icons.Outlined.Star,
                        title = "Rate this app",
                        onClickLabel = "Rate this app",
                        onClick = { /* action */ }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f),
                        thickness = 1.dp
                    )

                    SettingsActionRow(
                        icon = Icons.Rounded.History,
                        title = "ChangeLog",
                        onClickLabel = "ChangeLog",
                        onClick = onNavigateToChangeLog
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f),
                        thickness = 1.dp
                    )

                    SettingsActionRow(
                        icon = Icons.Outlined.Info,
                        title = "AppInfo",
                        onClickLabel = "App Info",
                        onClick = onNavigateToAppInfo
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f),
                        thickness = 1.dp
                    )

                    SettingsActionRow(
                        icon = Icons.Default.PrivacyTip,
                        title = "Privacy Policy",
                        onClickLabel = "Privacy Policy",
                        onClick = onNavigateToPrivacyPolicy
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    onClickLabel: String,
    onClick: () -> Unit
) {
    val density = LocalDensity.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val rowScale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
        label = "SettingsRowScale"
    )
    val arrowMaxOffsetPx = remember(density) { with(density) { 4.dp.toPx() } }
    val arrowOffsetPx by animateFloatAsState(
        targetValue = if (isPressed) arrowMaxOffsetPx else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 550f),
        label = "SettingsArrowOffset"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp)
            .graphicsLayer {
                scaleX = rowScale
                scaleY = rowScale
            }
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClickLabel = onClickLabel,
                onClick = onClick
            )
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.graphicsLayer {
                translationX = arrowOffsetPx
            }
        )
    }
}