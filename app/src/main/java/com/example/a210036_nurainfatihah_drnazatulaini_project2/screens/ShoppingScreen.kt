package com.example.a210036_nurainfatihah_drnazatulaini_project2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel.PantryViewModel
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.PantryDatabase
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.PantryRepository
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.ShoppingItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingScreen(viewModel: PantryViewModel) {
    val shoppingItems by viewModel.shoppingItems.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 16.dp, end = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Shopping",
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (shoppingItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "🛒", fontSize = 70.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Shopping List is Empty",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Keep track of items you need to restock. Tap the '+' button below to assemble your upcoming grocery list.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(shoppingItems, key = { it.id }) { item ->
                        ShoppingListCard(
                            item = item,
                            onDelete = { viewModel.removeItem(item) },
                            onQuantityChange = { newQty ->
                                viewModel.updateShoppingQuantity(item, newQty)
                            }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddShoppingItemDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, emoji, qty, unit ->
                    if (name.isNotBlank()) {
                        viewModel.addShoppingItem(name, emoji, qty, unit)
                    }
                    showAddDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddShoppingItemDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("1") }
    var selectedUnit by remember { mutableStateOf("kg") }
    var selectedEmoji by remember { mutableStateOf("🛒") }

    val units = listOf("kg", "g", "box", "l", "ml", "unit", "pack")
    val emojis = listOf("🍎", "🥛", "🍗", "🥦", "🍞", "🧀", "🥚", "🍪")

    LaunchedEffect(name) {
        val lowerName = name.lowercase()
        selectedEmoji = when {
            lowerName.contains("milk") || lowerName.contains("susu") -> "🥛"
            lowerName.contains("apple") || lowerName.contains("epal") -> "🍎"
            lowerName.contains("chicken") || lowerName.contains("ayam") -> "🍗"
            lowerName.contains("bread") || lowerName.contains("roti") -> "🍞"
            lowerName.contains("egg") || lowerName.contains("telur") -> "🥚"
            else -> "🛒"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Shopping Item", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedEmoji,
                        fontSize = 40.sp,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .padding(12.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    OutlinedTextField(
                        value = selectedEmoji,
                        onValueChange = { input ->
                            if (input.length <= 2) {
                                selectedEmoji = input
                            }
                        },
                        label = { Text("Custom Emoji") },
                        placeholder = { Text("🍕") },
                        singleLine = true,
                        modifier = Modifier.width(110.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    emojis.forEach { emoji ->
                        Text(
                            text = emoji,
                            modifier = Modifier.clickable { selectedEmoji = emoji }.padding(4.dp),
                            fontSize = 24.sp
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedUnit,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Unit") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            units.forEach { unit ->
                                DropdownMenuItem(
                                    text = { Text(unit) },
                                    onClick = { selectedUnit = unit; expanded = false }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, selectedEmoji, amount, selectedUnit) }) {
                Text("Add to List")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ShoppingListCard(item: ShoppingItem, onDelete: () -> Unit, onQuantityChange: (Int) -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.emoji, fontSize = 30.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${item.initialQuantity} ${item.weight}",
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    if (item.initialQuantity > 1) onQuantityChange(item.initialQuantity - 1) else onDelete()
                }) {
                    Icon(
                        imageVector = if (item.initialQuantity > 1) Icons.Outlined.RemoveCircleOutline else Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = if (item.initialQuantity > 1) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    text = item.initialQuantity.toString(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(onClick = { onQuantityChange(item.initialQuantity + 1) }) {
                    Icon(
                        Icons.Outlined.AddCircleOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ShoppingScreenPreview() {
    val context = LocalContext.current
    val database = PantryDatabase.getDatabase(context)
    val repository = PantryRepository(database)
    val dummyViewModel = PantryViewModel(repository)

    MaterialTheme {
        ShoppingScreen(viewModel = dummyViewModel)
    }
}