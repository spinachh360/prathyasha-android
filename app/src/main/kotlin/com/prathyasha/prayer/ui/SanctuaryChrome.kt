package com.prathyasha.prayer.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Church
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prathyasha.prayer.R
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.LocalizedText
import com.prathyasha.prayer.data.ThemeMode
import com.prathyasha.prayer.ui.theme.CreamBackground
import com.prathyasha.prayer.ui.theme.ForestMid
import com.prathyasha.prayer.ui.theme.ForestPrimary
import com.prathyasha.prayer.ui.theme.ForestPrimaryContainer

data class NavTab(
    val mlLabel: String,
    val enLabel: String,
    val icon: ImageVector,
    @androidx.annotation.DrawableRes val iconRes: Int? = null
)

enum class AppDestination {
    HOME,
    BIBLE,
    BIBLE_READINGS,
    PRAYERS,
    ROSARY,
    SETTINGS,
    NOTES,
    ART_CREDITS,
    VERSE_CARD
}

@Composable
fun PrathyashaDrawerSheet(
    language: AppLanguage,
    currentDestination: AppDestination,
    selectedRiteTitle: String,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onSelectThemeMode: (ThemeMode) -> Unit = {},
    onSelectHome: () -> Unit,
    onSelectBible: () -> Unit,
    onSelectBibleReadings: () -> Unit = {},
    onSelectRosary: () -> Unit,
    onSelectPrayers: () -> Unit,
    onSelectNovenas: () -> Unit,
    onSelectWayOfCross: () -> Unit,
    onSelectNotes: () -> Unit,
    onSelectSaved: () -> Unit,
    onSelectSettings: () -> Unit
) {
    val context = LocalContext.current

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.width(304.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
            // Drawer Banner Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(ForestPrimary, ForestMid)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.thumb_holy_family),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Text(
                            text = if (language == AppLanguage.ML) "പ്രത്യാശ" else "Prathyasha",
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.headlineSmall,
                            color = CreamBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "നിത്യപ്രത്യാശയുടെ കൂട്ടാളി"
                            } else {
                                "Ad-free Catholic companion"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            DrawerRowItem(
                label = if (language == AppLanguage.ML) "ഇന്നത്തെ വെളിച്ചം (ഹോം)" else "Today's Light (Home)",
                icon = Icons.Rounded.AutoAwesome,
                selected = currentDestination == AppDestination.HOME,
                onClick = onSelectHome
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "വിശുദ്ധ ബൈബിൾ" else "Holy Bible",
                icon = Icons.Rounded.AutoStories,
                selected = currentDestination == AppDestination.BIBLE,
                onClick = onSelectBible
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "പ്രതിദിന വായനകൾ" else "Daily Readings",
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                selected = currentDestination == AppDestination.BIBLE_READINGS,
                onClick = onSelectBibleReadings
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "ജപമാലകൾ" else "Holy Rosary",
                icon = Icons.Rounded.Spa,
                iconRes = R.drawable.ic_rosary_hands,
                selected = currentDestination == AppDestination.ROSARY,
                onClick = onSelectRosary
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            DrawerRowItem(
                label = if (language == AppLanguage.ML) "എല്ലാ പ്രാർത്ഥനകളും" else "All Prayers",
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                selected = currentDestination == AppDestination.PRAYERS,
                onClick = onSelectPrayers
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "നൊവേനകളും ഭക്തികൃത്യങ്ങളും" else "Novenas & Devotions",
                icon = Icons.Rounded.Church,
                selected = false,
                onClick = onSelectNovenas
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "കുരിശിന്റെ വഴി (14 സ്ഥലങ്ങൾ)" else "Way of the Cross",
                icon = Icons.Rounded.Favorite,
                selected = false,
                onClick = onSelectWayOfCross
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            DrawerRowItem(
                label = if (language == AppLanguage.ML) "പ്രാർത്ഥനാ കുറിപ്പ്" else "Prayer Intentions",
                icon = Icons.Rounded.EditNote,
                selected = currentDestination == AppDestination.NOTES,
                onClick = onSelectNotes
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "പ്രിയപ്പെട്ടത്" else "Saved Prayers",
                icon = Icons.Rounded.Bookmark,
                selected = false,
                onClick = onSelectSaved
            )
            DrawerRowItem(
                label = if (language == AppLanguage.ML) "ക്രമീകരണങ്ങൾ" else "Settings",
                icon = Icons.Rounded.Settings,
                selected = currentDestination == AppDestination.SETTINGS,
                onClick = onSelectSettings
            )

            Spacer(modifier = Modifier.height(12.dp))
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Quick Theme Switcher (System / Light / Dark)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.ML) "ദൃശ്യരൂപം" else "Appearance",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )
                val themeOptions = listOf(
                    Triple(ThemeMode.SYSTEM, LocalizedText("സിസ്റ്റം", "System").get(language), Icons.Rounded.BrightnessAuto),
                    Triple(ThemeMode.LIGHT, LocalizedText("ലൈറ്റ്", "Light").get(language), Icons.Rounded.LightMode),
                    Triple(ThemeMode.DARK, LocalizedText("ഡാർക്ക്", "Dark").get(language), Icons.Rounded.DarkMode)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        themeOptions.forEach { (mode, label, icon) ->
                            val selected = themeMode == mode
                            val pillBg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                animationSpec = tween(180, easing = SanctuaryMotion.EaseOut),
                                label = "theme_pill_bg"
                            )
                            val contentColor by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = tween(180, easing = SanctuaryMotion.EaseOut),
                                label = "theme_pill_fg"
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(pillBg)
                                    .selectable(selected = selected, role = Role.Tab) { onSelectThemeMode(mode) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = contentColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = contentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (language == AppLanguage.ML) "വിശ്വാസത്തോടെ ഒരുക്കിയത്: Robin Baby" else "Created with faith by Robin Baby",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (language == AppLanguage.ML) "അഭിപ്രായങ്ങളും നിർദ്ദേശങ്ങളും" else "Feedback & suggestions",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "prathyasha.app@gmail.com",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button) {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:prathyasha.app@gmail.com")
                                putExtra(Intent.EXTRA_SUBJECT, "Prathyasha App Feedback")
                            }
                            try {
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(
                                    context,
                                    "prathyasha.app@gmail.com",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun DrawerRowItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    @androidx.annotation.DrawableRes iconRes: Int? = null,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        selected = selected,
        onClick = onClick,
        icon = {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            }
        },
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary
        )
    )
}

/**
 * Adaptive bottom navigation bar for compact phone widths (< 600dp).
 * Supports [selectedIndex] == -1 (e.g. drawer-only screens like Notes) by smoothly hiding the pill.
 */
@Composable
fun AnimatedSanctuaryNavBar(
    tabs: List<NavTab>,
    selectedIndex: Int,
    language: AppLanguage,
    onSelect: (Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val hasActiveTab = selectedIndex in tabs.indices

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val tabWidth = maxWidth / tabs.size
                val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }
                val targetIndex = if (hasActiveTab) selectedIndex else 0
                val indicatorOffsetPx by animateFloatAsState(
                    targetValue = tabWidthPx * targetIndex,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "nav_sliding_pill"
                )
                val pillAlpha by animateFloatAsState(
                    targetValue = if (hasActiveTab) 1f else 0f,
                    animationSpec = tween(160, easing = SanctuaryMotion.EaseOut),
                    label = "nav_pill_alpha"
                )

                // Gliding pill highlight behind active tab icon (GPU translationX — skips relayout)
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = indicatorOffsetPx
                            alpha = pillAlpha
                        }
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(29.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = selectedIndex == index
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.06f else 0.96f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "nav_icon_scale_$index"
                        )
                        val tint by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(160, easing = SanctuaryMotion.EaseOut),
                            label = "nav_tint_$index"
                        )
                        val labelColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(160, easing = SanctuaryMotion.EaseOut),
                            label = "nav_label_$index"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .semantics(mergeDescendants = true) {
                                    role = Role.Tab
                                    selected = isSelected
                                    contentDescription =
                                        if (language == AppLanguage.ML) tab.mlLabel else tab.enLabel
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Tab
                                ) {
                                    if (!isSelected) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelect(index)
                                    }
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier.height(29.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (tab.iconRes != null) {
                                    Icon(
                                        painter = painterResource(id = tab.iconRes),
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier
                                            .size(23.dp)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                    )
                                } else {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier
                                            .size(21.dp)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (language == AppLanguage.ML) tab.mlLabel else tab.enLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = labelColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Adaptive navigation rail for tablets, landscape phones, and unfolded foldables (>= 600dp).
 */
@Composable
fun SanctuaryNavigationRail(
    tabs: List<NavTab>,
    selectedIndex: Int,
    language: AppLanguage,
    onSelect: (Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        tabs.forEachIndexed { index, tab ->
            val isSelected = selectedIndex == index
            NavigationRailItem(
                selected = isSelected,
                onClick = {
                    if (!isSelected) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(index)
                    }
                },
                icon = {
                    if (tab.iconRes != null) {
                        Icon(
                            painter = painterResource(id = tab.iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = if (language == AppLanguage.ML) tab.mlLabel else tab.enLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

/**
 * Gentle, bilingual opt-in dialog shown once after the user enters the app
 * inviting them to enable daily verses and prayer reminder notifications.
 */
@Composable
fun NotificationPromptDialog(
    language: AppLanguage,
    onEnable: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(26.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = if (language == AppLanguage.ML) {
                    "ഓരോ ദിവസവും കൂടുതൽ മനോഹരമാക്കൂ"
                } else {
                    "Make Every Day More Beautiful"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = if (language == AppLanguage.ML) {
                    "ഒരു ശാന്തമായ നിത്യവചനത്തോടും ദൈനംദിന പ്രാർത്ഥനാ ഓർമ്മപ്പെടുത്തലുകളോടും കൂടി നിങ്ങളുടെ ദിവസം പ്രകാശപൂർണ്ണമാക്കൂ. പ്രഭാതപ്രാർത്ഥന, ത്രികാലജപം, ജപമാല എന്നിവയ്ക്കായി നോട്ടിഫിക്കേഷൻ അനുവദിക്കൂ — പരസ്യങ്ങളില്ല, എപ്പോൾ വേണമെങ്കിലും ക്രമീകരിക്കാം."
                } else {
                    "Brighten each morning with a daily Bible verse and gentle prayer reminders for Morning Prayer, Angelus, and Rosary. Ad-free peace, right on your screen — customizable anytime in Settings."
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onEnable,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (language == AppLanguage.ML) "നോട്ടിഫിക്കേഷൻ അനുവദിക്കുക" else "Allow Notifications",
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (language == AppLanguage.ML) "പിന്നീട്" else "Not Now",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

/**
 * Clean 3-step quick tour shown once on a new user's first launch.
 * Highlights the side panel (Settings & theme pills), Daily Verse sharing,
 * and Bible reading progress tracking.
 */
@Composable
fun GuidedTourDialog(
    language: AppLanguage,
    onFinish: () -> Unit,
    onDismiss: () -> Unit = onFinish
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val steps = remember(language) {
        listOf(
            Triple(
                Icons.Rounded.SwipeRight,
                LocalizedText("ക്വിക്ക് മെനു & തീം", "Quick Menu & Theme").get(language),
                LocalizedText(
                    "ക്രമീകരണങ്ങൾ, പ്രാർത്ഥനാ കുറിപ്പുകൾ, സിസ്റ്റം / ലൈറ്റ് / ഡാർക്ക് തീം എന്നിവയ്ക്കായി ഇടത് വശത്തുനിന്ന് സ്വൈപ്പ് ചെയ്യുകയോ ☰ അമർത്തുകയോ ചെയ്യുക.",
                    "Swipe from the left edge (or tap ☰) anytime for Settings, Prayer Intentions, and System / Light / Dark theme pills."
                ).get(language)
            ),
            Triple(
                Icons.Rounded.Share,
                LocalizedText("ദൈനംദിന വചന കാർഡുകൾ", "Daily Verse Cards").get(language),
                LocalizedText(
                    "ഹോം പേജിലെ ഇന്നത്തെ വചനത്തിലെ ഷെയർ ഐക്കൺ അമർത്തി മനോഹരമായ കാർഡ് ഉണ്ടാക്കി പങ്കുവെക്കാം.",
                    "Find today's Bible verse on Home. Tap its Share icon to design and share a verse card with friends."
                ).get(language)
            ),
            Triple(
                Icons.Rounded.AutoStories,
                LocalizedText("ബൈബിൾ വായനാ പുരോഗതി", "Track Your Reading").get(language),
                LocalizedText(
                    "ഏത് അദ്ധ്യായവും ഓഫ്‌ലൈനായി വായിക്കുക — 'അടുത്ത അദ്ധ്യായം' അമർത്തുമ്പോൾ പുരോഗതി (%) തനിയെ സേവ് ആകും.",
                    "Read any chapter offline with audio. Tapping Next automatically saves your progress with checkmarks and %."
                ).get(language)
            )
        )
    }
    val (icon, title, body) = steps[step]
    val isLast = step == steps.lastIndex

    AlertDialog(
        // Outside tap / back only hides the tour for now; it does not mark it completed.
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { idx ->
                        val active = idx == step
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isLast) onFinish() else step++
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (isLast) {
                        if (language == AppLanguage.ML) "തുടങ്ങാം" else "Get Started"
                    } else {
                        if (language == AppLanguage.ML) "അടുത്തത്" else "Next"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onFinish) {
                Text(
                    text = if (language == AppLanguage.ML) "ഒഴിവാക്കുക" else "Skip",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}
