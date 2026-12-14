package com.mystiq.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.mystiq.R
import com.mystiq.ui.components.MystiqBottomBar
import com.mystiq.ui.components.OutfitCollage
import com.mystiq.ui.theme.Mystiq_FinalTheme
import java.util.Calendar

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onClosetClick: () -> Unit,
    onVaultClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onCameraClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    onHomeClick: () -> Unit = {},
    onAddClick: () -> Unit = onCameraClick,
    onOutfitsClick: () -> Unit = {},
    onRetryClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    Scaffold(
        modifier = modifier,
        containerColor = colors.background,
        bottomBar = {
            MystiqBottomBar(
                selectedTab = "home",
                onHomeClick = onHomeClick,
                onClosetClick = onClosetClick,
                onAddClick = onAddClick,
                onOutfitsClick = onOutfitsClick,
                onProfileClick = onProfileClick
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            item {
                HomeHeader(
                    onProfileClick = onProfileClick,
                    onWishlistClick = onWishlistClick
                )
            }

            item {
                HeroCard(onCameraClick = onCameraClick)
            }

            item {
                Section(
                    title = stringResource(
                        R.string.home_wardrobe_summary
                    )
                ) {
                    SummaryRow(uiState)
                }
            }

            item {
                Section(
                    title = stringResource(
                        R.string.home_quick_actions
                    )
                ) {
                    QuickActions(
                        onClosetClick = onClosetClick,
                        onVaultClick = onVaultClick,
                        onArchiveClick = onArchiveClick,
                        onCameraClick = onCameraClick
                    )
                }
            }

            item {
                Section(
                    title = stringResource(
                        R.string.home_recent_fits
                    )
                ) {
                    RecentFitsContent(
                        uiState = uiState,
                        onCameraClick = onCameraClick,
                        onRetryClick = onRetryClick,
                        onVaultClick = onVaultClick,
                        onOutfitClick = onOutfitsClick
                    )
                }
            }

            if (
                !uiState.isLoading &&
                uiState.errorMessage == null
            ) {
                item {
                    Section(
                        title = stringResource(
                            R.string.home_recently_added
                        )
                    ) {
                        RecentlyAddedContent(uiState)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    onProfileClick: () -> Unit,
    onWishlistClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val greetingRes = when (
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    ) {
        in 5..11 -> R.string.home_good_morning
        in 12..16 -> R.string.home_good_afternoon
        in 17..21 -> R.string.home_good_evening
        else -> R.string.home_welcome_back
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Column(modifier = Modifier.weight(1f)) {

            Text(
                text = stringResource(greetingRes),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onBackground
            )

            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground,
                modifier = Modifier.semantics {
                    heading()
                }
            )
        }

        HeaderButton(
            icon = Icons.Outlined.FavoriteBorder,
            description = stringResource(
                R.string.home_wishlist
            ),
            onClick = onWishlistClick
        )

        HeaderButton(
            icon = Icons.Outlined.Person,
            description = stringResource(
                R.string.home_profile
            ),
            onClick = onProfileClick
        )
    }
}

@Composable
private fun HeaderButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.surfaceVariant,
        modifier = Modifier.size(48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HeroCard(
    onCameraClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.primary
    ) {

        Box(modifier = Modifier.fillMaxWidth()) {

            Icon(
                imageVector = Icons.Outlined.Checkroom,
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 20.dp, y = (-6).dp)
                    .size(130.dp)
                    .alpha(0.12f)
            )

            Column(modifier = Modifier.padding(22.dp)) {

                Text(
                    text = stringResource(
                        R.string.home_hero_title
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimary
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = stringResource(
                        R.string.home_hero_message
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimary
                )

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onCameraClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.onPrimary,
                        contentColor = colors.primary
                    )
                ) {

                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        stringResource(
                            R.string.home_scan_item
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun Section(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics {
                heading()
            }
        )

        content()
    }
}

@Composable
private fun IconBadge(
    icon: ImageVector,
    size: Dp = 40.dp
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .size(size)
            .background(
                colors.tertiaryContainer,
                CircleShape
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
private fun SummaryRow(
    uiState: HomeUiState
) {
    val fontScale = LocalDensity.current.fontScale

    val statistics = listOf(
        Triple(
            Icons.Outlined.Checkroom,
            uiState.clothingCount,
            stringResource(R.string.home_items)
        ),
        Triple(
            Icons.Outlined.AutoAwesome,
            uiState.outfitCount,
            stringResource(R.string.home_outfits)
        ),
        Triple(
            Icons.Outlined.Archive,
            uiState.archivedCount,
            stringResource(R.string.home_archived)
        )
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {

        if (maxWidth < 320.dp || fontScale > 1.3f) {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {
                statistics.forEach { (icon, value, label) ->

                    SummaryCard(
                        icon = icon,
                        value = value,
                        label = label,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

        } else {

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                statistics.forEach { (icon, value, label) ->

                    SummaryCard(
                        icon = icon,
                        value = value,
                        label = label,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    icon: ImageVector,
    value: Int?,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceVariant
    ) {

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            IconBadge(icon = icon, size = 36.dp)

            Text(
                text = value?.toString()
                    ?: stringResource(
                        R.string.home_unavailable
                    ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurfaceVariant
            )

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

private data class HomeQuickAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit
)

@Composable
private fun QuickActions(
    onClosetClick: () -> Unit,
    onVaultClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onCameraClick: () -> Unit
) {

    val fontScale = LocalDensity.current.fontScale

    val actions = listOf(
        HomeQuickAction(
            Icons.Outlined.Checkroom,
            stringResource(R.string.home_closet),
            onClosetClick
        ),
        HomeQuickAction(
            Icons.Outlined.Lock,
            stringResource(R.string.home_vault),
            onVaultClick
        ),
        HomeQuickAction(
            Icons.Outlined.Inventory2,
            stringResource(R.string.home_archive),
            onArchiveClick
        ),
        HomeQuickAction(
            Icons.Outlined.CameraAlt,
            stringResource(R.string.home_camera),
            onCameraClick
        )
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {

        val columnCount =
            if (maxWidth < 320.dp || fontScale > 1.3f) {
                1
            } else {
                2
            }

        Column(
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            actions.chunked(columnCount)
                .forEach { rowActions ->

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        rowActions.forEach { action ->

                            QuickActionCard(
                                icon = action.icon,
                                label = action.label,
                                onClick = action.onClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 72.dp),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceVariant
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 12.dp,
                    vertical = 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            IconBadge(icon = icon, size = 36.dp)

            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RecentFitsContent(
    uiState: HomeUiState,
    onCameraClick: () -> Unit,
    onRetryClick: () -> Unit,
    onVaultClick: () -> Unit,
    onOutfitClick: () -> Unit
) {

    val error = uiState.errorMessage

    when {

        uiState.isLoading -> {
            HomeLoadingState()
        }

        error != null -> {
            ErrorCard(
                message = error,
                onRetryClick = onRetryClick
            )
        }

        uiState.outfitCount == null -> {

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        stringResource(
                            R.string.home_unavailable
                        )
                    )

                    TextButton(onClick = onVaultClick) {
                        Text(
                            stringResource(
                                R.string.home_vault
                            )
                        )
                    }
                }
            }
        }

        uiState.recentOutfits.isEmpty() -> {
            EmptyRecentFits(
                onCameraClick = onCameraClick
            )
        }

        else -> {

            LazyRow(
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = uiState.recentOutfits,
                    key = { it.id }
                ) { outfit ->

                    OutfitPreviewCard(
                        outfit = outfit,
                        width = 150.dp,
                        onClick = onOutfitClick
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeLoadingState() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        CircularProgressIndicator()

        Text(
            text = stringResource(
                R.string.home_loading
            ),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ErrorCard(
    message: String,
    onRetryClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.errorContainer
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = colors.onErrorContainer,
                modifier = Modifier.size(36.dp)
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onErrorContainer,
                textAlign = TextAlign.Center
            )

            OutlinedButton(
                onClick = onRetryClick,
                shape = RoundedCornerShape(14.dp)
            ) {

                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = stringResource(
                        R.string.home_retry
                    ),
                    color = colors.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun EmptyRecentFits(
    onCameraClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceVariant
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            IconBadge(
                icon = Icons.Outlined.AutoAwesome,
                size = 56.dp
            )

            Text(
                text = stringResource(
                    R.string.home_no_outfits
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant
            )

            Text(
                text = stringResource(
                    R.string.home_no_outfits_message
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onCameraClick,
                shape = RoundedCornerShape(14.dp)
            ) {

                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    stringResource(
                        R.string.home_scan_first_item
                    )
                )
            }
        }
    }
}

@Composable
private fun RecentlyAddedContent(
    uiState: HomeUiState
) {
    val colors = MaterialTheme.colorScheme

    if (uiState.recentItems.isEmpty()) {

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.surfaceVariant
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                IconBadge(
                    icon = Icons.Outlined.Checkroom,
                    size = 44.dp
                )

                Text(
                    text = stringResource(
                        R.string.home_no_items
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

    } else {

        LazyRow(
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            items(
                items = uiState.recentItems,
                key = { it.id }
            ) { item ->

                PreviewCard(
                    icon = Icons.Outlined.Checkroom,
                    title = item.name,
                    subtitle = item.category,
                    width = 130.dp,
                    imageUri = item.imageUri
                )
            }
        }
    }
}

@Composable
private fun PreviewCard(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    width: Dp,
    imageUri: String? = null
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.width(width),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceVariant
    ) {

        Column {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(colors.tertiaryContainer),
                contentAlignment = Alignment.Center
            ) {

                if (!imageUri.isNullOrBlank()) {

                    SubcomposeAsyncImage(
                        model = imageUri,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            PreviewPlaceholder(icon)
                        },
                        error = {
                            PreviewPlaceholder(icon)
                        }
                    )

                } else {

                    PreviewPlaceholder(icon)
                }
            }

            Column(
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 10.dp
                )
            ) {

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!subtitle.isNullOrBlank()) {

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun OutfitPreviewCard(
    outfit: HomeOutfitPreview,
    width: Dp,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        modifier = Modifier.width(width),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceVariant
    ) {

        Column {

            OutfitCollage(
                imageUris = outfit.imageUris,
                totalCount = outfit.itemCount,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            )

            Text(
                text = outfit.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 10.dp
                )
            )
        }
    }
}

@Composable
private fun PreviewPlaceholder(
    icon: ImageVector
) {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.size(40.dp)
        )
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun HomeScreenEmptyPreview() {

    Mystiq_FinalTheme {

        HomeScreen(
            uiState = HomeUiState(
                clothingCount = 0,
                outfitCount = 0,
                archivedCount = 0
            ),
            onClosetClick = {},
            onVaultClick = {},
            onArchiveClick = {},
            onCameraClick = {},
            onProfileClick = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun HomeScreenWithDataPreview() {

    Mystiq_FinalTheme {

        HomeScreen(
            uiState = HomeUiState(
                clothingCount = 12,
                outfitCount = 3,
                archivedCount = 1,
                recentOutfits = listOf(
                    HomeOutfitPreview(
                        id = 1,
                        name = stringResource(
                            R.string.home_outfit_name,
                            1
                        ),
                        imageUris = listOf(null, null),
                        itemCount = 2
                    ),
                    HomeOutfitPreview(
                        id = 2,
                        name = stringResource(
                            R.string.home_outfit_name,
                            2
                        ),
                        imageUris = listOf(null, null, null),
                        itemCount = 3
                    )
                ),
                recentItems = listOf(
                    HomeClothingPreview(
                        id = 1,
                        name = "Linen shirt",
                        category = "Tops"
                    ),
                    HomeClothingPreview(
                        id = 2,
                        name = "Black jeans",
                        category = "Bottoms"
                    )
                )
            ),
            onClosetClick = {},
            onVaultClick = {},
            onArchiveClick = {},
            onCameraClick = {},
            onProfileClick = {}
        )
    }
}