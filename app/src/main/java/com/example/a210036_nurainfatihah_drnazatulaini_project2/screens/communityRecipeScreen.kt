package com.example.a210036_nurainfatihah_drnazatulaini_project2.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel.CommunityRecipe
import com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel.PantryViewModel
import com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel.SpoonacularRecipe
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.SavedRecipe

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityRecipeScreen(navController: NavHostController, viewModel: PantryViewModel) {

    val communityRecipes    by viewModel.communityRecipes.collectAsState()
    val internetRecipes     by viewModel.internetRecipes.collectAsState()
    val isLoadingCommunity  by viewModel.isRecipesLoading.collectAsState()
    val isLoadingInternet   by viewModel.isInternetRecipesLoading.collectAsState()
    val recipeError         by viewModel.recipeError.collectAsState()
    val postSuccess         by viewModel.postRecipeSuccess.collectAsState()
    val savedRecipes        by viewModel.savedRecipes.collectAsState()
    val currentUserId       = viewModel.currentLoggedInUser

    var selectedTab         by remember { mutableIntStateOf(0) }
    var showPostDialog      by remember { mutableStateOf(false) }

    // Detail / edit / delete state
    var selectedRecipe      by remember { mutableStateOf<CommunityRecipe?>(null) }
    var showDetailDialog    by remember { mutableStateOf(false) }
    var showEditDialog      by remember { mutableStateOf(false) }
    var showDeleteConfirm   by remember { mutableStateOf(false) }

    // Internet recipe detail dialog state
    var selectedInternetRecipe   by remember { mutableStateOf<SpoonacularRecipe?>(null) }
    var showInternetDetailDialog by remember { mutableStateOf(false) }

    // Auto-dismiss post success banner
    LaunchedEffect(postSuccess) {
        if (postSuccess) {
            kotlinx.coroutines.delay(2000)
            viewModel.resetPostSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Community",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Recipes", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text("Reduce Food Waste, Create Delicious Meals ", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadCommunityRecipes() }) {
                        Icon(Icons.Default.Refresh, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { showPostDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Recipe", tint = Color.White)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            // ── Tab row ───────────────────────────────────────────────────────
            TabRow(selectedTabIndex = selectedTab, modifier = Modifier.padding(vertical = 8.dp)) {
                Tab(
                    selected = selectedTab == 0, onClick = { selectedTab = 0 },
                    text = { Text("Community") },
                    icon = { Icon(Icons.Default.People, null, Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1, onClick = { selectedTab = 1 },
                    text = { Text("Internet") },
                    icon = { Icon(Icons.Default.Public, null, Modifier.size(18.dp)) }
                )
            }

            // ── Error banner ──────────────────────────────────────────────────
            AnimatedVisibility(visible = recipeError != null, enter = fadeIn(), exit = fadeOut()) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "⚠️ ${recipeError ?: ""}",
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 13.sp
                    )
                }
            }

            // ── Post success banner ───────────────────────────────────────────
            AnimatedVisibility(visible = postSuccess, enter = fadeIn(), exit = fadeOut()) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    color = Color(0xFF4CAF50).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "✅ Recipe posted to the community!",
                        modifier = Modifier.padding(12.dp),
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // ── Tab content ───────────────────────────────────────────────────
            when (selectedTab) {

                // ── COMMUNITY TAB ─────────────────────────────────────────────
                0 -> {
                    if (isLoadingCommunity) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator()
                                Text("Loading community recipes…", color = Color.Gray)
                            }
                        }
                    } else if (communityRecipes.isEmpty()) {
                        EmptyRecipeState(
                            emoji = "👨‍🍳",
                            title = "No Community Recipes Yet",
                            subtitle = "Be the first to share a recipe! Tap + to post yours.",
                            onAction = { showPostDialog = true },
                            actionLabel = "Post a Recipe"
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp)
                        ) {
                            items(communityRecipes, key = { it.id }) { recipe ->
                                val isSaved  = savedRecipes.any { it.recipeId == recipe.id }
                                val isOwner  = recipe.authorId == currentUserId

                                CommunityRecipeCard(
                                    recipe  = recipe,
                                    isSaved = isSaved,
                                    isOwner = isOwner,
                                    // Tap card → show detail
                                    onClick = {
                                        selectedRecipe   = recipe
                                        showDetailDialog = true
                                    },
                                    // Save / unsave
                                    onSave = {
                                        if (isSaved) {
                                            val saved = savedRecipes.find { it.recipeId == recipe.id }
                                            if (saved != null) viewModel.unsaveRecipe(saved)
                                        } else {
                                            viewModel.saveRecipe(
                                                SavedRecipe(
                                                    recipeId     = recipe.id,
                                                    userId       = currentUserId,
                                                    title        = recipe.title,
                                                    authorName   = recipe.authorName,
                                                    ingredients  = recipe.ingredients,
                                                    instructions = recipe.instructions,
                                                    emoji        = recipe.emoji,
                                                    source       = "community"
                                                )
                                            )
                                        }
                                    },
                                    // Edit — owner only
                                    onEdit = if (isOwner) {
                                        {
                                            selectedRecipe = recipe
                                            showEditDialog = true
                                        }
                                    } else null,
                                    // Delete — owner only
                                    onDelete = if (isOwner) {
                                        {
                                            selectedRecipe   = recipe
                                            showDeleteConfirm = true
                                        }
                                    } else null
                                )
                            }
                        }
                    }
                }

                // -- INTERNET TAB ---------------------------------------------
                1 -> {
                    Column(modifier = Modifier.fillMaxSize()) {

                        Spacer(Modifier.height(12.dp))

                        // Info card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color    = MaterialTheme.colorScheme.primaryContainer,
                            shape    = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🧠", fontSize = 28.sp)
                                Column {
                                    Text(
                                        "Smart Recipe Suggestions",
                                        fontWeight = FontWeight.Bold,
                                        fontSize   = 14.sp,
                                        color      = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        "Find recipes that use your current pantry ingredients and reduce food waste!",
                                        fontSize   = 12.sp,
                                        color      = MaterialTheme.colorScheme.onPrimaryContainer,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Main action button
                        Button(
                            onClick  = { viewModel.searchRecipesByPantryIngredients() },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape    = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Suggest Recipes from My Pantry",
                                fontWeight = FontWeight.Bold,
                                fontSize   = 15.sp
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        if (isLoadingInternet) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text("Finding recipes for your pantry...", color = Color.Gray)
                                }
                            }
                        } else if (internetRecipes.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier            = Modifier.padding(32.dp)
                                ) {
                                    Text("🍽️", fontSize = 64.sp)
                                    Text(
                                        "No Recipes Yet",
                                        fontWeight = FontWeight.Bold,
                                        style      = MaterialTheme.typography.titleLarge,
                                        textAlign  = TextAlign.Center
                                    )
                                    Text(
                                        "Make sure you have items in your pantry, then tap the button above to get recipe suggestions.",
                                        color     = MaterialTheme.colorScheme.secondary,
                                        fontSize  = 14.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            Text(
                                "Found ${internetRecipes.size} recipes using your ingredients",
                                fontSize   = 12.sp,
                                color      = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Medium,
                                modifier   = Modifier.padding(bottom = 8.dp)
                            )
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding      = PaddingValues(bottom = 80.dp)
                            ) {
                                items(internetRecipes, key = { it.id }) { recipe ->
                                    val recipeId = "spoon_${recipe.id}"
                                    val isSaved  = savedRecipes.any { it.recipeId == recipeId }
                                    InternetRecipeCard(
                                        recipe  = recipe,
                                        isSaved = isSaved,
                                        onClick = {
                                            selectedInternetRecipe   = recipe
                                            showInternetDetailDialog = true
                                        },
                                        onSave  = {
                                            if (isSaved) {
                                                val saved = savedRecipes.find { it.recipeId == recipeId }
                                                if (saved != null) viewModel.unsaveRecipe(saved)
                                            } else {
                                                val allIngredients = (recipe.usedIngredients + recipe.missedIngredients)
                                                    .joinToString(", ") { it.name }
                                                viewModel.saveRecipe(
                                                    SavedRecipe(
                                                        recipeId     = recipeId,
                                                        userId       = currentUserId,
                                                        title        = recipe.title,
                                                        authorName   = "Spoonacular",
                                                        ingredients  = allIngredients,
                                                        instructions = "See full recipe on Spoonacular (ID: ${recipe.id})",
                                                        emoji        = "🌐",
                                                        source       = "internet"
                                                    )
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ── Recipe Detail Dialog ──────────────────────────────────────────────────
    if (showDetailDialog && selectedRecipe != null) {
        RecipeDetailDialog(
            recipe    = selectedRecipe!!,
            onDismiss = { showDetailDialog = false }
        )
    }

    // ── Edit Recipe Dialog ────────────────────────────────────────────────────
    if (showEditDialog && selectedRecipe != null) {
        EditRecipeDialog(
            recipe    = selectedRecipe!!,
            onDismiss = { showEditDialog = false },
            onSave    = { title, ingredients, instructions, emoji ->
                viewModel.updateCommunityRecipe(
                    recipeId     = selectedRecipe!!.id,
                    title        = title,
                    ingredients  = ingredients,
                    instructions = instructions,
                    emoji        = emoji
                )
                showEditDialog = false
            }
        )
    }

    // ── Delete Confirmation Dialog ────────────────────────────────────────────
    if (showDeleteConfirm && selectedRecipe != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            icon  = { Icon(Icons.Default.DeleteForever, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Recipe?") },
            text  = {
                Text("\"${selectedRecipe!!.title}\" will be permanently deleted from the community.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCommunityRecipe(selectedRecipe!!.id)
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    // ── Internet Recipe Detail Dialog ─────────────────────────────────────────
    if (showInternetDetailDialog && selectedInternetRecipe != null) {
        InternetRecipeDetailDialog(
            recipe       = selectedInternetRecipe!!,
            onDismiss    = { showInternetDetailDialog = false },
            onAddMissing = {
                viewModel.addMissingIngredientsToShopping(
                    selectedInternetRecipe!!.missedIngredients.joinToString(",") { it.name }
                )
                showInternetDetailDialog = false
            }
        )
    }

    // ── Post Recipe Dialog ────────────────────────────────────────────────────
    if (showPostDialog) {
        PostRecipeDialog(
            onDismiss = { showPostDialog = false },
            onPost    = { title, ingredients, instructions, emoji ->
                viewModel.postCommunityRecipe(title, ingredients, instructions, emoji)
                showPostDialog = false
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Community Recipe Card
// Shows: emoji + title + author | save button (everyone)
//        edit + delete buttons  (owner only, shown at bottom-right)
//        ingredient chips + instructions preview
//        Tap anywhere on card → detail popup
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun CommunityRecipeCard(
    recipe   : CommunityRecipe,
    isSaved  : Boolean,
    isOwner  : Boolean,
    onClick  : () -> Unit,
    onSave   : () -> Unit,
    onEdit   : (() -> Unit)?,
    onDelete : (() -> Unit)?
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Title row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(recipe.emoji, fontSize = 28.sp)
                    Column {
                        Text(
                            recipe.title,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 15.sp,
                            maxLines   = 1,
                            overflow   = TextOverflow.Ellipsis
                        )
                        Text(
                            "by ${recipe.authorName}",
                            fontSize = 11.sp,
                            color    = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Save button — visible to everyone
                IconButton(onClick = onSave) {
                    Icon(
                        if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isSaved) "Unsave" else "Save",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            }

            // Ingredient chips
            Text(
                "Ingredients:",
                fontSize   = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color      = MaterialTheme.colorScheme.secondary
            )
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

            // Instructions preview
            Text(
                recipe.instructions,
                fontSize = 12.sp,
                color    = Color.Gray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // "Tap to read more" hint + owner action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Tap to read full recipe →",
                    fontSize   = 11.sp,
                    color      = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )

                // Edit & Delete — owner only
                if (isOwner) {
                    Row {
                        IconButton(onClick = { onEdit?.invoke() }) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit recipe",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onDelete?.invoke() }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete recipe",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Recipe Detail Dialog
// Shows full recipe: image, emoji + title, author, ingredients, instructions
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun RecipeDetailDialog(recipe: CommunityRecipe, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape         = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier      = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // Header — emoji + title + author
                Row(
                    verticalAlignment      = Alignment.CenterVertically,
                    horizontalArrangement  = Arrangement.spacedBy(12.dp)
                ) {
                    Text(recipe.emoji, fontSize = 44.sp)
                    Column {
                        Text(recipe.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "by ${recipe.authorName}",
                            fontSize = 12.sp,
                            color    = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                HorizontalDivider()

                // Ingredients
                Text(
                    "🥕 Ingredients",
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 14.sp,
                    color      = MaterialTheme.colorScheme.primary
                )
                val ingredientList = recipe.ingredients
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotBlank() }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ingredientList.forEach { ing ->
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color  = MaterialTheme.colorScheme.primaryContainer,
                                shape  = CircleShape,
                                modifier = Modifier.size(6.dp)
                            ) {}
                            Text(ing, fontSize = 13.sp)
                        }
                    }
                }

                HorizontalDivider()

                // Instructions
                Text(
                    "📋 Instructions",
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 14.sp,
                    color      = MaterialTheme.colorScheme.primary
                )
                Text(
                    recipe.instructions,
                    fontSize    = 13.sp,
                    color       = Color.DarkGray,
                    lineHeight  = 20.sp
                )

                // Close button
                Button(
                    onClick  = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(12.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Edit Recipe Dialog — pre-fills current values, owner only
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun EditRecipeDialog(
    recipe    : CommunityRecipe,
    onDismiss : () -> Unit,
    onSave    : (String, String, String, String) -> Unit
) {
    var title        by remember { mutableStateOf(recipe.title) }
    var ingredients  by remember { mutableStateOf(recipe.ingredients) }
    var instructions by remember { mutableStateOf(recipe.instructions) }
    var emoji        by remember { mutableStateOf(recipe.emoji) }

    val emojiOptions = listOf("🍽️", "🥗", "🍲", "🍜", "🥘", "🍱", "🥙", "🍛", "🍝", "🥣")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Recipe", fontWeight = FontWeight.Bold) },
        text  = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier            = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Choose an emoji:", fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(emojiOptions) { e ->
                        Surface(
                            onClick = { emoji = e },
                            shape   = RoundedCornerShape(10.dp),
                            color   = if (emoji == e)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(e, modifier = Modifier.padding(8.dp), fontSize = 22.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value         = title,
                    onValueChange = { title = it },
                    label         = { Text("Recipe Title") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    shape         = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value         = ingredients,
                    onValueChange = { ingredients = it },
                    label         = { Text("Ingredients (comma-separated)") },
                    modifier      = Modifier.fillMaxWidth(),
                    minLines      = 2,
                    maxLines      = 4,
                    shape         = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value         = instructions,
                    onValueChange = { instructions = it },
                    label         = { Text("Instructions") },
                    modifier      = Modifier.fillMaxWidth(),
                    minLines      = 3,
                    maxLines      = 6,
                    shape         = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick  = { onSave(title, ingredients, instructions, emoji) },
                enabled  = title.isNotBlank() && ingredients.isNotBlank() && instructions.isNotBlank(),
                shape    = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Changes", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Internet Recipe Card
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun InternetRecipeCard(recipe: SpoonacularRecipe, isSaved: Boolean, onClick: () -> Unit, onSave: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment      = Alignment.CenterVertically,
                    horizontalArrangement  = Arrangement.spacedBy(8.dp),
                    modifier               = Modifier.weight(1f)
                ) {
                    Text("🌐", fontSize = 28.sp)
                    Column {
                        Text(
                            recipe.title,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 15.sp,
                            maxLines   = 2,
                            overflow   = TextOverflow.Ellipsis
                        )
                        Text("Spoonacular", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                IconButton(onClick = onSave) {
                    Icon(
                        if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isSaved) "Unsave" else "Save",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            }

            if (recipe.usedIngredients.isNotEmpty() || recipe.missedIngredients.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (recipe.usedIngredients.isNotEmpty()) {
                        Surface(
                            color = Color(0xFF4CAF50).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "✅ ${recipe.usedIngredients.size} you have",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                color    = Color(0xFF2E7D32)
                            )
                        }
                    }
                    if (recipe.missedIngredients.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "❌ ${recipe.missedIngredients.size} missing",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                color    = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Tap hint
            Text(
                "Tap to view details →",
                fontSize   = 11.sp,
                color      = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Internet Recipe Detail Dialog
// Shows: title, used ingredients, missing ingredients, link to Spoonacular,
//        and a button to add missing items to shopping list
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun InternetRecipeDetailDialog(
    recipe       : SpoonacularRecipe,
    onDismiss    : () -> Unit,
    onAddMissing : () -> Unit
) {
    val context = LocalContext.current
    val spoonacularUrl = "https://spoonacular.com/recipes/${recipe.title.replace(" ", "-").lowercase()}-${recipe.id}"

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
                    Text("🌐", fontSize = 40.sp)
                    Column {
                        Text(
                            recipe.title,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 17.sp,
                            lineHeight = 22.sp
                        )
                        Text(
                            "via Spoonacular",
                            fontSize = 12.sp,
                            color    = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                HorizontalDivider()

                // ── Ingredients you HAVE ──────────────────────────────────────
                if (recipe.usedIngredients.isNotEmpty()) {
                    Text(
                        "✅ Ingredients You Have (${recipe.usedIngredients.size})",
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 14.sp,
                        color      = Color(0xFF2E7D32)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        recipe.usedIngredients.forEach { ing ->
                            Row(
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color    = Color(0xFF4CAF50),
                                    shape    = CircleShape,
                                    modifier = Modifier.size(6.dp)
                                ) {}
                                Text(ing.original.ifBlank { ing.name }, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // ── Missing ingredients ───────────────────────────────────────
                if (recipe.missedIngredients.isNotEmpty()) {
                    Text(
                        "❌ Missing Ingredients (${recipe.missedIngredients.size})",
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 14.sp,
                        color      = MaterialTheme.colorScheme.error
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        recipe.missedIngredients.forEach { ing ->
                            Row(
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color    = MaterialTheme.colorScheme.error,
                                    shape    = CircleShape,
                                    modifier = Modifier.size(6.dp)
                                ) {}
                                Text(ing.original.ifBlank { ing.name }, fontSize = 13.sp)
                            }
                        }
                    }
                }

                HorizontalDivider()

                // ── Spoonacular link ──────────────────────────────────────────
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

                // ── Add missing to shopping list ──────────────────────────────
                if (recipe.missedIngredients.isNotEmpty()) {
                    Button(
                        onClick  = onAddMissing,
                        modifier = Modifier.fillMaxWidth(),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Icon(Icons.Default.AddShoppingCart, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Add ${recipe.missedIngredients.size} Missing Items to Shopping List",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // ── Close ─────────────────────────────────────────────────────
                TextButton(
                    onClick  = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close")
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Empty State
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun EmptyRecipeState(
    emoji       : String,
    title       : String,
    subtitle    : String,
    onAction    : () -> Unit,
    actionLabel : String
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier            = Modifier.padding(40.dp)
        ) {
            Text(emoji, fontSize = 72.sp)
            Text(
                title,
                fontWeight = FontWeight.Bold,
                style      = MaterialTheme.typography.titleLarge,
                textAlign  = TextAlign.Center
            )
            Text(subtitle, color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp, textAlign = TextAlign.Center)
            Button(onClick = onAction, shape = RoundedCornerShape(12.dp)) {
                Text(actionLabel)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Post Recipe Dialog
// Fields: emoji picker, recipe title, picture (optional), ingredients, instructions
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun PostRecipeDialog(
    onDismiss : () -> Unit,
    onPost    : (String, String, String, String) -> Unit
) {
    var title        by remember { mutableStateOf("") }
    var ingredients  by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var emoji        by remember { mutableStateOf("🍽️") }

    val emojiOptions = listOf("🍽️", "🥗", "🍲", "🍜", "🥘", "🍱", "🥙", "🍛", "🍝", "🥣")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share a Recipe 🍳", fontWeight = FontWeight.Bold) },
        text  = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier            = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {

                // Emoji picker
                Text("Choose an emoji:", fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(emojiOptions) { e ->
                        Surface(
                            onClick = { emoji = e },
                            shape   = RoundedCornerShape(10.dp),
                            color   = if (emoji == e)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(e, modifier = Modifier.padding(8.dp), fontSize = 22.sp)
                        }
                    }
                }

                // Recipe title
                OutlinedTextField(
                    value         = title,
                    onValueChange = { title = it },
                    label         = { Text("Recipe Title") },
                    placeholder   = { Text("e.g. Nasi Goreng Kampung") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    shape         = RoundedCornerShape(12.dp),
                    leadingIcon   = { Icon(Icons.Default.MenuBook, null) }
                )

                // Ingredients
                OutlinedTextField(
                    value         = ingredients,
                    onValueChange = { ingredients = it },
                    label         = { Text("Ingredients") },
                    placeholder   = { Text("e.g. rice, egg, garlic, soy sauce") },
                    modifier      = Modifier.fillMaxWidth(),
                    minLines      = 2,
                    maxLines      = 4,
                    shape         = RoundedCornerShape(12.dp),
                    leadingIcon   = { Icon(Icons.Default.Egg, null) }
                )

                // Instructions
                OutlinedTextField(
                    value         = instructions,
                    onValueChange = { instructions = it },
                    label         = { Text("Instructions") },
                    placeholder   = { Text("Step 1: …\nStep 2: …\nStep 3: …") },
                    modifier      = Modifier.fillMaxWidth(),
                    minLines      = 4,
                    maxLines      = 8,
                    shape         = RoundedCornerShape(12.dp),
                    leadingIcon   = { Icon(Icons.Default.ListAlt, null) }
                )
            }
        },
        confirmButton = {
            Button(
                onClick  = { onPost(title, ingredients, instructions, emoji) },
                enabled  = title.isNotBlank() && ingredients.isNotBlank() && instructions.isNotBlank(),
                shape    = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Send, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Post Recipe", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}