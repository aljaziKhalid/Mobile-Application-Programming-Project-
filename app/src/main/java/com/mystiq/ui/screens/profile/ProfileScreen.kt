
package com.mystiq.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mystiq.ui.components.MystiqBottomBar
import com.mystiq.ui.theme.Mystiq_FinalTheme

private val CardShape = RoundedCornerShape(22.dp)
private val DarkPurple = Color(0xFF382D38)

@Suppress("UNUSED_PARAMETER")
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onEditProfileClick: () -> Unit,
    onBodyShapeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPreferencesClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onClosetClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onOutfitsClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            MystiqBottomBar(
                selectedTab = "profile",
                onHomeClick = onHomeClick,
                onClosetClick = onClosetClick,
                onAddClick = onAddClick,
                onOutfitsClick = onOutfitsClick,
                onProfileClick = {}
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "My Profile",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )

            Spacer(modifier = Modifier.height(28.dp))

            ProfileHeader(
                username = uiState.username,
                email = uiState.email,
                onEditProfileClick = onEditProfileClick
            )

            Spacer(modifier = Modifier.height(28.dp))

            ClosetCard(
                subtitle = "${uiState.closetItemsCount} Items",
                onClick = onClosetClick
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "ACCOUNT & STYLE",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, bottom = 10.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = DarkPurple
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CardShape,
                colors = CardDefaults.cardColors(
                    containerColor = colors.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
            ) {

                ProfileOptionRow(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = "My Wishlist",
                    subtitle = "Pieces you want to buy",
                    onClick = onWishlistClick
                )

                OptionDivider()

                ProfileOptionRow(
                    icon = Icons.Outlined.AccessibilityNew,
                    title = "Body Shape",
                    subtitle = uiState.bodyShape,
                    onClick = onBodyShapeClick
                )

                OptionDivider()

                ProfileOptionRow(
                    icon = Icons.Outlined.Settings,
                    title = "Settings",
                    subtitle = "Manage your account",
                    onClick = onSettingsClick
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedButton(
                onClick = onLogoutClick,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    colors.error.copy(alpha = 0.5f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = colors.error
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "Log Out",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileHeader(
    username: String,
    email: String,
    onEditProfileClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(112.dp)
                .border(
                    width = 3.dp,
                    color = colors.tertiaryContainer,
                    shape = CircleShape
                )
                .padding(7.dp)
                .background(
                    color = colors.tertiaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = username.firstOrNull()?.uppercase() ?: "M",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onTertiaryContainer
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = username,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = email,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        FilledTonalButton(
            onClick = onEditProfileClick,
            shape = RoundedCornerShape(50.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer
            ),
            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 8.dp
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Edit Profile",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ClosetCard(
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = colors.primary
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 20.dp,
                    vertical = 20.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconBadge(
                icon = Icons.Outlined.Checkroom,
                size = 50.dp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "My Closet",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimary
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimary.copy(alpha = 0.85f)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onPrimary
            )
        }
    }
}

@Composable
private fun ProfileOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = 18.dp,
                vertical = 15.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        IconBadge(
            icon = icon,
            size = 44.dp
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = DarkPurple
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun IconBadge(
    icon: ImageVector,
    size: androidx.compose.ui.unit.Dp
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .size(size)
            .background(
                color = colors.tertiaryContainer,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.onTertiaryContainer,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

@Composable
private fun OptionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(
            start = 76.dp,
            end = 18.dp
        ),
        color = MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = 0.6f
        )
    )
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    Mystiq_FinalTheme {
        ProfileScreen(
            uiState = ProfileUiState(
                username = "Jane Doe",
                email = "jane.doe@example.com",
                closetItemsCount = 42,
                bodyShape = "Hourglass",
                isLoading = false
            ),
            onEditProfileClick = {},
            onBodyShapeClick = {},
            onSettingsClick = {},
            onPreferencesClick = {},
            onLogoutClick = {},
            onClosetClick = {}
        )
    }
}
