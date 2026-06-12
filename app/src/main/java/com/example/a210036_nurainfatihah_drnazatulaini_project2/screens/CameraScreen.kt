package com.example.a210036_nurainfatihah_drnazatulaini_project2.screens

import android.util.Log
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.Executors

// ─── OpenFoodFacts API models & interface ────────────────────────────────────

data class OpenFoodFactsResponse(val product: OpenFoodProduct?, val status: Int)
data class OpenFoodProduct(
    val product_name: String?,
    val quantity: String?,
    val categories_tags: List<String>?
)

interface OpenFoodFactsApi {
    @GET("api/v2/product/{barcode}.json")
    suspend fun getProduct(@Path("barcode") barcode: String): OpenFoodFactsResponse
}

object OpenFoodFactsClient {
    val api: OpenFoodFactsApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://world.openfoodfacts.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsApi::class.java)
    }
}

// ─── Estimated shelf-life helper ─────────────────────────────────────────────

/** Returns a yyyy-MM-dd expiry date estimated from category tags */
fun estimateExpiryFromCategories(categories: List<String>?): String {
    val cal = Calendar.getInstance()
    val daysToAdd = when {
        categories == null -> 7
        categories.any { "dairy" in it || "milk" in it } -> 7
        categories.any { "meat" in it || "fish" in it || "seafood" in it } -> 3
        categories.any { "bread" in it || "bakery" in it } -> 5
        categories.any { "frozen" in it } -> 180
        categories.any { "snack" in it || "chips" in it || "biscuit" in it } -> 180
        categories.any { "beverage" in it || "juice" in it || "drink" in it } -> 14
        categories.any { "vegetable" in it || "fruit" in it } -> 7
        else -> 30
    }
    cal.add(Calendar.DAY_OF_YEAR, daysToAdd)
    val y = cal.get(Calendar.YEAR)
    val m = String.format(Locale.US, "%02d", cal.get(Calendar.MONTH) + 1)
    val d = String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
    return "$y-$m-$d"
}

// ─── Scan result data class passed back to PantryDetailScreen ────────────────

data class ScannedFoodResult(
    val name: String,
    val estimatedExpiry: String,
    val barcode: String
)

// ─── Main CameraScreen ────────────────────────────────────────────────────────

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    pantryName: String,
    onClose: () -> Unit,
    onItemScanned: (ScannedFoodResult) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)
    val scope = rememberCoroutineScope()

    // State machine: idle → scanning → loading → result / error
    var scanState by remember { mutableStateOf<ScanState>(ScanState.Scanning) }
    var lastScannedBarcode by remember { mutableStateOf("") }

    if (!cameraPermissionState.status.isGranted) {
        PermissionRequestScreen { cameraPermissionState.launchPermissionRequest() }
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        // ── Live Camera Preview ──────────────────────────────────────────────
        val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
        val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { previewView ->
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    // ML Kit barcode analyser
                    val barcodeScanner = BarcodeScanning.getClient()
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    imageAnalysis.setAnalyzer(analysisExecutor) @androidx.camera.core.ExperimentalGetImage { imageProxy ->
                        // Only process new frames when idle/scanning
                        val currentState = scanState
                        if (currentState !is ScanState.Scanning) {
                            imageProxy.close()
                            return@setAnalyzer
                        }

                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val image = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )
                            barcodeScanner.process(image)
                                .addOnSuccessListener { barcodes ->
                                    val barcode = barcodes.firstOrNull {
                                        it.format != Barcode.FORMAT_UNKNOWN && it.rawValue != null
                                    }
                                    if (barcode != null && barcode.rawValue != lastScannedBarcode) {
                                        lastScannedBarcode = barcode.rawValue!!
                                        scanState = ScanState.Loading(lastScannedBarcode)

                                        // Fetch product info from OpenFoodFacts
                                        scope.launch {
                                            val result = fetchProductInfo(lastScannedBarcode)
                                            scanState = result
                                        }
                                    }
                                }
                                .addOnFailureListener { Log.e("CameraScreen", "Barcode scan failed", it) }
                                .addOnCompleteListener { imageProxy.close() }
                        } else {
                            imageProxy.close()
                        }
                    }

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageAnalysis
                        )
                    } catch (e: Exception) {
                        Log.e("CameraScreen", "Camera bind failed", e)
                    }
                }, ContextCompat.getMainExecutor(context))
            }
        )

        // ── Top bar overlay ──────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp)
                .align(Alignment.TopStart),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Scan for $pantryName",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        // ── Viewfinder guide box ─────────────────────────────────────────────
        if (scanState is ScanState.Scanning) {
            ViewfinderOverlay()
        }

        // ── Bottom state panel ───────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(24.dp)
        ) {
            when (val state = scanState) {
                is ScanState.Scanning -> ScanningPanel()
                is ScanState.Loading  -> LoadingPanel(state.barcode)
                is ScanState.Success  -> SuccessPanel(
                    result = state.result,
                    onConfirm = {
                        onItemScanned(state.result)
                        onClose()
                    },
                    onRescan = {
                        lastScannedBarcode = ""
                        scanState = ScanState.Scanning
                    }
                )
                is ScanState.Error    -> ErrorPanel(
                    barcode = state.barcode,
                    message = state.message,
                    onRetry = {
                        lastScannedBarcode = ""
                        scanState = ScanState.Scanning
                    }
                )
            }
        }
    }
}

// ─── Suspend function: call OpenFoodFacts & return ScanState ─────────────────

private suspend fun fetchProductInfo(barcode: String): ScanState {
    return withContext(Dispatchers.IO) {
        try {
            val response = OpenFoodFactsClient.api.getProduct(barcode)
            if (response.status == 1 && response.product != null) {
                val product = response.product
                val name = when {
                    !product.product_name.isNullOrBlank() -> product.product_name
                    else -> "Unknown Product"
                }
                val expiry = estimateExpiryFromCategories(product.categories_tags)
                ScanState.Success(ScannedFoodResult(name = name, estimatedExpiry = expiry, barcode = barcode))
            } else {
                ScanState.Error(barcode, "Product not found in database.\nYou can enter details manually.")
            }
        } catch (e: Exception) {
            Log.e("CameraScreen", "API fetch failed", e)
            ScanState.Error(barcode, "Network error. Check your connection.")
        }
    }
}

// ─── Sealed scan state ────────────────────────────────────────────────────────

sealed class ScanState {
    object Scanning : ScanState()
    data class Loading(val barcode: String) : ScanState()
    data class Success(val result: ScannedFoodResult) : ScanState()
    data class Error(val barcode: String, val message: String) : ScanState()
}

// ─── UI sub-composables ───────────────────────────────────────────────────────

@Composable
private fun ViewfinderOverlay() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.size(260.dp, 160.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            border = androidx.compose.foundation.BorderStroke(3.dp, Color.White.copy(alpha = 0.8f))
        ) {}
        Text(
            text = "Point at a product barcode",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 13.sp,
            modifier = Modifier.offset(y = 110.dp)
        )
    }
}

@Composable
private fun PermissionRequestScreen(onRequest: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("📷", fontSize = 64.sp)
            Text("Camera permission needed\nto scan barcodes", textAlign = TextAlign.Center, color = Color.White)
            Button(onClick = onRequest) { Text("Grant Permission") }
        }
    }
}

@Composable
private fun ScanningPanel() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Black.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
            Text("Scanning for barcode…", color = Color.White, fontWeight = FontWeight.Medium)
            Text("Supports EAN-13, EAN-8, UPC-A", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
        }
    }
}

@Composable
private fun LoadingPanel(barcode: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Black.copy(alpha = 0.85f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Text("Barcode detected!", color = Color.White, fontWeight = FontWeight.Bold)
            Text(barcode, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Text("Looking up product info…", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
        }
    }
}

@Composable
private fun SuccessPanel(result: ScannedFoodResult, onConfirm: () -> Unit, onRescan: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(24.dp))
                Text("Product Found!", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF4CAF50))
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Product Name", fontSize = 12.sp, color = Color.Gray)
                Text(result.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Est. Expiry", fontSize = 12.sp, color = Color.Gray)
                Text(result.estimatedExpiry, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Barcode", fontSize = 12.sp, color = Color.Gray)
                Text(result.barcode, fontSize = 11.sp, color = Color.Gray)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onRescan, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Rescan")
                }
                Button(onClick = onConfirm, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Add to Pantry", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ErrorPanel(barcode: String, message: String, onRetry: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("⚠️ ${if ("Network" in message) "Network Error" else "Not Found"}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Barcode: $barcode", fontSize = 12.sp, color = Color.Gray)
            Text(message, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Text("Scan Again")
            }
        }
    }
}