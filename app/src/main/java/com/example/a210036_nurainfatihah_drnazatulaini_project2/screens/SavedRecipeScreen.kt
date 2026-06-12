package com.example.a210036_nurainfatihah_drnazatulaini_project2.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel.PantryViewModel
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.SavedRecipe

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedRecipesScreen(navController: NavHostController, viewModel: PantryViewModel) {

    val savedRecipes        by viewModel.savedRecipes.collectAsState()
    var selectedRecipe      by remember { mutableStateOf<SavedRecipe?>(null) }
    var showDetailDialog    by remember { mutableStateOf(false) }
    var justAddedId         by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Saved", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text("Recipes", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text("${savedRecipes.size} recipes saved locally", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->

        if (savedRecipes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(40.dp)
                ) {
                    Text("🔖", fontSize = 72.sp)
                    Text("No Saved Recipes", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Browse community recipes or search the internet, then tap the bookmark icon to save recipes here.",
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { navController.navigate("community_recipes") },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Browse Recipes")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
            ) {
                items(savedRecipes, key = { it.recipeId }) { recipe ->
                    SavedRecipeCard(
                        recipe  = recipe,
                        onClick = {
                            selectedRecipe   = recipe
                            showDetailDialog = true
                        },
                        onUnsave = { viewModel.unsaveRecipe(recipe) }
                    )
                }
            }
        }
    }

    // ── Detail popup dialog ───────────────────────────────────────────────────
    if (showDetailDialog && selectedRecipe != null) {
        SavedRecipeDetailDialog(
            recipe       = selectedRecipe!!,
            justAdded    = justAddedId == selectedRecipe!!.recipeId,
            onDismiss    = {
                showDetailDialog = false
                justAddedId = null
            },
            onAddToShopping = {
                viewModel.addMissingIngredientsToShopping(selectedRecipe!!.ingredients)
                justAddedId = selectedRecipe!!.recipeId
            },
            onUnsave = {
                viewModel.unsaveRecipe(selectedRecipe!!)
                showDetailDialog = false
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Saved Recipe Card — compact, tap to open detail popup
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SavedRecipeCard(
    recipe   : SavedRecipe,
    onClick  : () -> Unit,
    onUnsave : () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

            // Header row — emoji + title + source badge + unsave button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(recipe.emoji, fontSize = 30.sp)
                    Column {
                        Text(
                            recipe.title,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 15.sp,
                            maxLines   = 1,
                            overflow   = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text(
                                "by ${recipe.authorName}",
                                fontSize = 11.sp,
                                color    = MaterialTheme.colorScheme.secondary
                            )
                            // Source badge
                            Surface(
                                color = if (recipe.source == "internet")
                                    MaterialTheme.colorScheme.tertiaryContainer
                                else
                                    MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    if (recipe.source == "internet") "Internet" else "Community",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 9.sp,
                                    color    = if (recipe.source == "internet")
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                // Unsave button
                IconButton(onClick = onUnsave) {
                    Icon(
                        Icons.Default.BookmarkRemove,
                        null,
                        tint     = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Ingredient chips preview
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(
                    recipe.ingredients
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .take(5)
                ) { ing ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            ing,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            color    = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Tap hint
            Text(
                "Tap to read full recipe →",
                fontSize   = 11.sp,
                color      = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Saved Recipe Detail Dialog
// Community saved: shows title, emoji, author, ingredients (bullets), instructions
// Internet saved:  shows title, ingredients + link to Spoonacular
// Both:            "Add Missing Ingredients to Shopping" button (instead of Close)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SavedRecipeDetailDialog(
    recipe          : SavedRecipe,
    justAdded       : Boolean,
    onDismiss       : () -> Unit,
    onAddToShopping : () -> Unit,
    onUnsave        : () -> Unit
) {
    val context        = LocalContext.current
    val isInternet     = recipe.source == "internet"
    val spoonacularUrl = if (isInternet) {
        // Extract Spoonacular ID from recipeId "spoon_12345"
        val id = recipe.recipeId.removePrefix("spoon_")
        "https://spoonacular.com/recipes/${recipe.title.replace(" ", "-").lowercase()}-$id"
    } else ""

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape          = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier       = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // ── Header ────────────────────────────────────────────────────
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(recipe.emoji, fontSize = 44.sp)
                    Column {
                        Text(recipe.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 22.sp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text(
                                "by ${recipe.authorName}",
                                fontSize = 12.sp,
                                color    = MaterialTheme.colorScheme.secondary
                            )
                            Surface(
                                color = if (isInternet)
                                    MaterialTheme.colorScheme.tertiaryContainer
                                else
                                    MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    if (isInternet) "Internet" else "Community",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 9.sp,
                                    color    = if (isInternet)
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()

                // ── Ingredients ───────────────────────────────────────────────
                Text(
                    "🥕 Ingredients",
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 14.sp,
                    color      = MaterialTheme.colorScheme.primary
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    recipe.ingredients
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .forEach { ing ->
                            Row(
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color    = MaterialTheme.colorScheme.primaryContainer,
                                    shape    = CircleShape,
                                    modifier = Modifier.size(6.dp)
                                ) {}
                                Text(ing, fontSize = 13.sp)
                            }
                        }
                }

                // ── Instructions (community only) ─────────────────────────────
                if (!isInternet) {
                    HorizontalDivider()
                    Text(
                        "📋 Instructions",
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 14.sp,
                        color      = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        recipe.instructions,
                        fontSize   = 13.sp,
                        color      = Color.DarkGray,
                        lineHeight = 20.sp
                    )
                }

                // ── Spoonacular link (internet only) ──────────────────────────
                if (isInternet) {
                    HorizontalDivider()
                    Text(
                        "🔗 Full Recipe",
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 14.sp,
                        color      = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(
                        onClick  = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(spoonacularUrl))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape    = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.OpenInBrowser, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("View Full Recipe on Spoonacular")
                    }
                }

                HorizontalDivider()

                // ── Add Missing Ingredients to Shopping (replaces Close) ──────
                Button(
                    onClick  = onAddToShopping,
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = if (justAdded)
                        ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    else
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(
                        if (justAdded) Icons.Default.CheckCircle else Icons.Default.AddShoppingCart,
                        null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (justAdded) "Added to Shopping List! ✓" else "Add Missing Ingredients to Shopping",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (justAdded) {
                    Text(
                        "Ingredients you don't have in your pantry were added to your Shopping List.",
                        fontSize  = 11.sp,
                        color     = Color(0xFF2E7D32),
                        textAlign = TextAlign.Center,
                        modifier  = Modifier.fillMaxWidth()
                    )
                }

                // ── Unsave button ─────────────────────────────────────────────
                TextButton(
                    onClick  = onUnsave,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.BookmarkRemove,
                        null,
                        tint     = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Remove from Saved", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}