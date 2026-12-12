
package com.mystiq.ui.screens.Spread

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

// Mystiq Theme Colors
private val MystiqRose = Color(0xFF956B7D)
private val MystiqCream = Color(0xFFFFF8E9)
private val MystiqPink = Color(0xFFF2D9EC)
private val MystiqPlum = Color(0xFF3B2938)
private val MystiqSoftPink = Color(0xFFF5E1EF)

@Composable
fun SpreadRoute(
    repository: com.mystiq.data.repository.SpreadRepository,
    userId: Long,
    onNavigateBack: () -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onNavigateWearTracker: () -> Unit = {}
) {
    val factory = androidx.compose.runtime.remember(repository, userId) {
        SpreadViewModelFactory(repository, userId)
    }

    val viewModel: SpreadViewModel = viewModel(
        key = "spread_$userId",
        factory = factory
    )

    val state by viewModel.uiState.collectAsState()

    SpreadScreen(
        state = state,
        onBackClick = onNavigateBack,
        onHomeClick = onNavigateHome,
        onWearTrackerClick = onNavigateWearTracker
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpreadScreen(
    state: SpreadUiState,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onWearTrackerClick: () -> Unit
) {
    Scaffold(
        containerColor = MystiqRose,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MystiqSoftPink
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onHomeClick) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home",
                            tint = MystiqSoftPink
                        )
                    }

                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            tint = MystiqSoftPink
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MystiqRose
                )
            )
        },
        bottomBar = {
            // Connect shared BottomBar here if needed.
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Your Closet Spread",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MystiqSoftPink
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SpreadCategoryCard(
                    title = "Shoes",
                    percentage = "${state.shoesPercentage}%",
                    modifier = Modifier.weight(1f)
                )

                SpreadCategoryCard(
                    title = "Shirts",
                    percentage = "${state.shirtsPercentage}%",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SpreadCategoryCard(
                    title = "Jeans",
                    percentage = "${state.jeansPercentage}%",
                    modifier = Modifier.weight(1f)
                )

                SpreadCategoryCard(
                    title = "Hats",
                    percentage = "${state.hatsPercentage}%",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Dominant Color
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MystiqPlum)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${state.dominantColorPercentage}%",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MystiqSoftPink
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = state.dominantColorName,
                    fontSize = 16.sp,
                    color = MystiqPink
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onWearTrackerClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MystiqPink,
                    contentColor = MystiqPlum
                )
            ) {
                Text(
                    text = "Wear Tracker",
                    color = MystiqPlum,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SpreadCategoryCard(
    title: String,
    percentage: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MystiqCream)
            .padding(horizontal = 10.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            color = MystiqRose,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MystiqPink)
        )

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = percentage,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MystiqPlum
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = "View",
            fontSize = 13.sp,
            color = MystiqRose
        )
    }
}
