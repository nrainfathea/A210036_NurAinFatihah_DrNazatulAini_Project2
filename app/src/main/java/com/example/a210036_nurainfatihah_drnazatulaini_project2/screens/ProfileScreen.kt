package com.example.a210036_nurainfatihah_drnazatulaini_project2.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.a210036_nurainfatihah_drnazatulaini_project2.R
import com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel.PantryViewModel

@Composable
fun ProfileScreen(viewModel: PantryViewModel, navController: NavHostController) {
    val scrollState = rememberScrollState()
    var showEditDialog by remember { mutableStateOf(false) }

    val allFoodItems by viewModel.allFoodItemsState.collectAsState()
    val shoppingItems by viewModel.shoppingItems.collectAsState()

    val totalItemsCount = allFoodItems.size
    val toBuyItemsCount = shoppingItems.size

    val currentUsername = viewModel.activeUsernameState.ifEmpty {
        if(viewModel.currentLoggedInUser.isNotEmpty()) viewModel.currentLoggedInUser else "User"
    }
    val currentAvatarRes = viewModel.selectedProfileImageRes

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.displaySmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .size(130.dp)
                .clickable { showEditDialog = true },
            contentAlignment = Alignment.BottomEnd
        ) {
            Image(
                painter = painterResource(id = currentAvatarRes),
                contentDescription = "Profile Picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
            )
            SmallFloatingActionButton(
                onClick = { showEditDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Hi, $currentUsername",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                label = "Total Items",
                value = totalItemsCount.toString(),
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
            StatCard(
                modifier = Modifier.weight(1f),
                label = "To Buy",
                value = toBuyItemsCount.toString(),
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

        ProfileMenuItem(
            label = "Saved Recipes",
            icon = Icons.Default.Bookmark,
            color = MaterialTheme.colorScheme.primary,
            onClick = { navController.navigate("saved_recipes") }
        )

        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

        ProfileMenuItem(
            label = "Food Waste Analytics",
            icon = Icons.Default.BarChart,
            color = MaterialTheme.colorScheme.primary,
            onClick = { navController.navigate("food_waste_analytics") }
        )

        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

        ProfileMenuItem(
            label = "Logout",
            icon = Icons.Default.ExitToApp,
            color = MaterialTheme.colorScheme.error,
            onClick = {
                viewModel.logout()
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
            }
        )

        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
    }

    if (showEditDialog) {
        EditProfileDialog(
            currentName = currentUsername,
            initialImageRes = currentAvatarRes,
            onDismiss = { showEditDialog = false },
            onSave = { updatedName, updatedImgRes ->
                viewModel.saveProfileChanges(updatedName, updatedImgRes)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun StatCard(modifier: Modifier, label: String, value: String, containerColor: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ProfileMenuItem(label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, style = MaterialTheme.typography.bodyLarge, color = color)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    currentName: String,
    initialImageRes: Int,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var editableUsername by remember { mutableStateOf(currentName) }
    var temporarilySelectedImage by remember { mutableStateOf(initialImageRes) }

    val availableAvatars = listOf(
        R.drawable.profile1,
        R.drawable.profile2,
        R.drawable.profile3,
        R.drawable.profile4,
        R.drawable.profile5
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Back", modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Edit Profile",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                // FIXED: Changed layout label property indicator string parameter value to "Profile Name"
                OutlinedTextField(
                    value = editableUsername,
                    onValueChange = { editableUsername = it },
                    label = { Text("Profile Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(
                    text = "Choose Profile Picture:",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.secondary
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(availableAvatars) { avatarRes ->
                        val isSelected = temporarilySelectedImage == avatarRes
                        Image(
                            painter = painterResource(id = avatarRes),
                            contentDescription = "Avatar Option",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { temporarilySelectedImage = avatarRes }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(editableUsername, temporarilySelectedImage) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Changes", fontWeight = FontWeight.Bold)
            }
        }
    )
}