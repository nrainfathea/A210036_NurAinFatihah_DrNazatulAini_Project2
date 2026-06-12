package com.example.a210036_nurainfatihah_drnazatulaini_project2.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel.PantryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodWasteScreen(navController: NavHostController, viewModel: PantryViewModel) {
    val consumed = viewModel.consumedCount
    val wasted = viewModel.wastedCount
    val totalItems = consumed + wasted

    val consumedRatio = if (totalItems > 0) consumed.toFloat() / totalItems else 0f
    val wastedRatio = if (totalItems > 0) wasted.toFloat() / totalItems else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Waste Analytics",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.PieChart,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Total Logged Items",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "$totalItems items",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Text(
                text = "Domestic Waste Metrics",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricProgressBar(
                    label = "Consumed (Eaten)",
                    countValue = consumed,
                    percentageValue = (consumedRatio * 100).toInt(),
                    progressFactor = consumedRatio,
                    barColor = Color(0xFF4CAF50)
                )

                MetricProgressBar(
                    label = "Wasted (Expired/Thrown)",
                    countValue = wasted,
                    percentageValue = (wastedRatio * 100).toInt(),
                    progressFactor = wastedRatio,
                    barColor = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💡 Quick Eco-Tip",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try using Community Recipes feed to look up quick meals that utilize ingredients close to their expiry date!",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun MetricProgressBar(
    label: String,
    countValue: Int,
    percentageValue: Int,
    progressFactor: Float,
    barColor: Color
) {
    val animatedProgress = animateFloatAsState(targetValue = progressFactor, label = "progressAnimation")

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(
                text = "$countValue units ($percentageValue%)",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = barColor
            )
        }
        LinearProgressIndicator(
            progress = { animatedProgress.value },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .background(barColor.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp))
                .padding(0.dp), // placeholder to balance the modifier chain if needed
            color = barColor,
            trackColor = barColor.copy(alpha = 0.15f)
        )
    }
}