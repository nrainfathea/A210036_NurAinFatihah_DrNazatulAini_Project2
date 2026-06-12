package com.example.a210036_nurainfatihah_drnazatulaini_project2.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel.PantryViewModel
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.PantryDatabase
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.PantryItem
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.PantryRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TheaPantryHomeScreen(navController: NavHostController, viewModel: PantryViewModel) {
    val pantryLists by viewModel.pantryLists.collectAsState()
    val allFoodItems by viewModel.allFoodItemsState.collectAsState()

    var isAddingNew by remember { mutableStateOf(false) }
    var newPantryName by remember { mutableStateOf("") }

    var isSelectionMode by remember { mutableStateOf(false) }
    val selectedItemIds = remember { mutableStateListOf<Int>() }

    LaunchedEffect(pantryLists) {
        if (pantryLists.isEmpty()) {
            isSelectionMode = false
            selectedItemIds.clear()
        }
    }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = isSelectionMode,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 8.dp,
                    shadowElevation = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                if (selectedItemIds.size == pantryLists.size) {
                                    selectedItemIds.clear()
                                } else {
                                    selectedItemIds.clear()
                                    selectedItemIds.addAll(pantryLists.map { it.id })
                                }
                            }
                        ) {
                            Text(
                                text = if (selectedItemIds.size == pantryLists.size) "Deselect All" else "Select All",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Button(
                            onClick = {
                                pantryLists.filter { it.id in selectedItemIds }.forEach { item ->
                                    viewModel.removePantryItem(item)
                                }
                                selectedItemIds.clear()
                                isSelectionMode = false
                            },
                            enabled = selectedItemIds.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Delete (${selectedItemIds.size})", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TheaPantryHeader()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pantryLists.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            isSelectionMode = !isSelectionMode
                            selectedItemIds.clear()
                        }
                    ) {
                        Text(
                            text = if (isSelectionMode) "Cancel" else "Select",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (isSelectionMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                if (pantryLists.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp, start = 40.dp, end = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = "📦", fontSize = 70.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Your Pantry is Empty",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap the button below to add your customized storage spaces like a Fridge, Freezer, or dry cabinet storage.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(pantryLists, key = { it.id }) { item ->
                        val expiringCount = viewModel.getExpiringSoonCount(item.title, allFoodItems)
                        val isChecked = item.id in selectedItemIds

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedVisibility(
                                visible = isSelectionMode,
                                enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 }),
                                exit = fadeOut()
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        if (checked) selectedItemIds.add(item.id) else selectedItemIds.remove(item.id)
                                    },
                                    modifier = Modifier.padding(start = 20.dp)
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                MainListCard(
                                    title = item.title,
                                    expiry = if (expiringCount > 0) "$expiringCount EXPIRING" else null,
                                    count = item.count,
                                    icon = item.icon,
                                    // FIX: Pass null if imageRes is 0 or invalid
                                    imageRes = if (item.imageRes != null && item.imageRes != 0) item.imageRes else null,
                                    onNavigate = {
                                        if (isSelectionMode) {
                                            if (isChecked) selectedItemIds.remove(item.id) else selectedItemIds.add(item.id)
                                        } else {
                                            navController.navigate("pantry_detail/${item.title}")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    if (isAddingNew) {
                        Card(
                            modifier = Modifier.padding(horizontal = 24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = newPantryName,
                                    onValueChange = { newPantryName = it },
                                    label = { Text("New Pantry Name") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        if (newPantryName.isNotBlank()) {
                                            viewModel.addPantryItem(newPantryName)
                                            newPantryName = ""
                                            isAddingNew = false
                                        }
                                    },
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(top = 8.dp)
                                ) {
                                    Text("Confirm Add")
                                }
                            }
                        }
                    } else {
                        TextButton(
                            onClick = { isAddingNew = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("+ New List", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TheaPantryHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp, start = 24.dp, end = 24.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Thea",
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pantry",
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "Sustainable Kitchen Management",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
fun MainListCard(
    title: String,
    expiry: String?,
    count: Int,
    icon: String,
    imageRes: Int?,   // FIX: Changed from Int to Int? (nullable)
    onNavigate: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clickable { onNavigate() }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {

            // SAFE: validate resource ID is non-null, non-zero, and actually resolvable
            val context = LocalContext.current
            val isValidRes = imageRes != null && imageRes != 0 && runCatching {
                context.resources.getResourceName(imageRes)
            }.isSuccess

            if (isValidRes && imageRes != null) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.4f)
                )
            } else {
                // Fallback background when no image is available
                Spacer(
                    modifier = Modifier
                        .matchParentSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                )
            }

            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (expiry != null) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    text = expiry,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                    Text(text = icon, fontSize = 40.sp)
                }
                Text(
                    text = "$count ITEMS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tap to manage items",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TheaPantryHomeScreenPreview() {
    val context = LocalContext.current
    val database = PantryDatabase.getDatabase(context)
    val repository = PantryRepository(database)
    val dummyViewModel = PantryViewModel(repository)
    val dummyNavController = rememberNavController()

    MaterialTheme {
        TheaPantryHomeScreen(
            navController = dummyNavController,
            viewModel = dummyViewModel
        )
    }
}