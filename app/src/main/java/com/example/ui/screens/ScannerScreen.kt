package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.FamilyRole
import com.example.data.FoodProductRecord
import com.example.data.FoodScanResult
import com.example.data.LocalizedCopy
import com.example.data.SatyadharConfig
import com.example.data.SatyadharStrings
import com.example.data.VerdictLevel
import com.example.ui.components.FamilyRoleSwitcherRow
import com.example.ui.components.LiveBarcodeScannerView
import com.example.ui.components.TirangaGlassCard
import com.example.ui.components.VerdictBadge
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaChakraSoft
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaGreenSoft
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaSaffronSoft
import com.example.ui.theme.VerdictGreen
import com.example.ui.theme.VerdictGreenSoft
import com.example.ui.theme.VerdictRed
import com.example.ui.theme.VerdictRedSoft
import com.example.ui.theme.VerdictYellow
import com.example.ui.theme.VerdictYellowSoft
import com.example.viewmodel.SatyadharUiState

@Composable
fun ScannerScreen(
    state: SatyadharUiState,
    copy: LocalizedCopy,
    onSelectFamilyRole: (FamilyRole) -> Unit,
    onSetLiveCameraOpen: (Boolean, Boolean) -> Unit,
    onBarcodeDetected: (String) -> Unit,
    onCaptureOcrBitmap: (Bitmap) -> Unit,
    onManualBarcodeChange: (String) -> Unit,
    onLookupBarcode: (String) -> Unit,
    onProductNameQueryChange: (String) -> Unit,
    onSearchByProductName: () -> Unit,
    onSelectSearchedProduct: (FoodProductRecord) -> Unit,
    onScanLabelPhoto: (Uri) -> Unit,
    onToggleSpeakVerdict: () -> Unit,
    onMarkJunkAvoided: () -> Unit,
    onSubmitMissingProduct: (String, String, String, String) -> Unit,
    onAskAiAboutProduct: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var pendingOcrCameraAfterPerm by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onSetLiveCameraOpen(true, pendingOcrCameraAfterPerm)
    }

    // Play-Policy Compliant Android Photo Picker (Zero Storage Permissions!)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onScanLabelPhoto(uri)
    }

    fun openCameraWithPerm(ocrMode: Boolean) {
        pendingOcrCameraAfterPerm = ocrMode
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            onSetLiveCameraOpen(true, ocrMode)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Multi-Member Family Role Switcher (strictness adjusts instantaneously!)
        item {
            FamilyRoleSwitcherRow(
                activeRole = state.profile.activeFamilyRole,
                copy = copy,
                onSelectRole = onSelectFamilyRole
            )
        }

        // 2. Scanner Control Deck (CameraX Torch/Zoom/Focus + Photo OCR + Product Name Search + Barcode Input)
        item {
            TirangaGlassCard(accentBorderColor = AshokaChakraBlue.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            tint = TirangaSaffron,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = copy.scannerTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = copy.scannerSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = TirangaGreenSoft,
                        border = BorderStroke(1.dp, TirangaGreenBright.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = TirangaGreenBright, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${state.junkAvoidedCount} Saved",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TirangaGreenBright
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Live Camera + Photo OCR Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (state.isLiveCameraOpen) {
                                onSetLiveCameraOpen(false, false)
                            } else {
                                openCameraWithPerm(ocrMode = false)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("scanner_live_camera_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isLiveCameraOpen) VerdictRed else TirangaSaffron,
                            contentColor = if (state.isLiveCameraOpen) TextPrimary else AshokaNavyDeep
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isLiveCameraOpen) Icons.Rounded.StopCircle else Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isLiveCameraOpen) copy.stopCameraBtn else copy.liveCameraBtn,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("scanner_photo_ocr_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AshokaChakraBlue)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DocumentScanner,
                            contentDescription = null,
                            tint = AshokaChakraBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = copy.photoOcrBtn,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (state.isLiveCameraOpen) {
                    Spacer(modifier = Modifier.height(14.dp))
                    LiveBarcodeScannerView(
                        ocrCaptureMode = state.cameraInOcrMode,
                        onBarcodeScanned = onBarcodeDetected,
                        onCaptureOcrBitmap = onCaptureOcrBitmap
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Layer 4: Product Name Search (Offline Pantry + in.openfoodfacts.org)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.productNameQuery,
                        onValueChange = onProductNameQueryChange,
                        placeholder = {
                            Text(
                                text = copy.productSearchPlaceholder,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = TirangaSaffron, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (state.productNameQuery.isNotEmpty()) {
                                IconButton(onClick = { onProductNameQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("scanner_product_name_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TirangaSaffron,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = AshokaNavyDeep,
                            unfocusedContainerColor = AshokaNavyDeep
                        )
                    )
                    Button(
                        onClick = onSearchByProductName,
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("scanner_name_search_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AshokaChakraBlue,
                            contentColor = AshokaNavyDeep
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        if (state.isSearchingByName) {
                            CircularProgressIndicator(color = AshokaNavyDeep, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.Rounded.Search, contentDescription = "Search by name", modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Instant Search Results Dropdown
                if (state.productNameResults.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AshokaNavyDeep,
                        border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(6.dp)) {
                            state.productNameResults.take(6).forEach { record ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectSearchedProduct(record) }
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = record.productName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${record.brand} • ${record.source}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AshokaChakraBlue,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "Check →",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TirangaSaffron
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Manual Barcode Input Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.manualBarcodeInput,
                        onValueChange = onManualBarcodeChange,
                        placeholder = {
                            Text(
                                text = copy.barcodePlaceholder,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("scanner_barcode_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AshokaChakraBlue,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = AshokaNavyDeep,
                            unfocusedContainerColor = AshokaNavyDeep
                        )
                    )
                    Button(
                        onClick = { onLookupBarcode(state.manualBarcodeInput) },
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("scanner_lookup_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TirangaGreenBright,
                            contentColor = AshokaNavyDeep
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = copy.searchBtn,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // One-Tap Indian Pantry Test Samples (Dabur Chyawanprash + Roasted Makhana)
                Text(
                    text = copy.sampleProductsLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onLookupBarcode("8901207900631") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sample_dabur_btn"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VerdictYellow.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = copy.sampleUnhealthyBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = VerdictYellow,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { onLookupBarcode("8901491101837") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sample_green_btn"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VerdictGreen.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = copy.sampleHealthyBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = VerdictGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Loading indicator
        if (state.isScanningLookup) {
            item {
                TirangaGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = TirangaSaffron,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Checking 5-Layer Indian Food Truth Waterfall...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // 3. Upgraded Verdict Card (Truth Score 0-100, NOVA 1-4, FSSAI Verify, INS Decoder, Desi Clean Swap, Junk Avoided)
        state.scanResult?.let { result ->
            item {
                VerdictResultCard(
                    result = result,
                    copy = copy,
                    isSpeaking = state.isSpeakingAudio,
                    onToggleSpeak = onToggleSpeakVerdict,
                    onVerifyFssai = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(SatyadharConfig.FSSAI_FOSCOS_PORTAL_URL))
                            )
                        }
                    },
                    onMarkJunkAvoided = onMarkJunkAvoided,
                    onAskAi = {
                        val prompt = "Check the latest FSSAI safety reports, ingredients, and health verdict for ${result.productName} (${result.brand}). Ingredients: ${result.ingredientsText.take(260)}"
                        onAskAiAboutProduct(prompt)
                    }
                )
            }
        }

        // 4. Layer 5 Zero-Dead-End OCR Bridge & Community Submission Form
        state.notFoundBarcode?.let { missingCode ->
            item {
                ZeroDeadEndOcrCard(
                    barcode = missingCode,
                    prefilledIngredients = state.pendingOcrIngredientsForSubmit,
                    detectedFssai = state.pendingOcrFssaiForSubmit,
                    copy = copy,
                    onScanBackLabelLive = { openCameraWithPerm(ocrMode = true) },
                    onScanBackLabelGallery = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onSubmit = onSubmitMissingProduct
                )
            }
        }

        // 5. Offline Scan History List
        if (state.scanHistory.isNotEmpty()) {
            item {
                TirangaGlassCard(accentBorderColor = GlassBorder) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = AshokaChakraBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = copy.scanHistoryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    state.scanHistory.take(8).forEach { entry ->
                        val vColor = when (entry.verdict) {
                            VerdictLevel.RED -> VerdictRed
                            VerdictLevel.YELLOW -> VerdictYellow
                            VerdictLevel.GREEN -> VerdictGreen
                        }
                        Surface(
                            onClick = {
                                if (entry.barcode.all { it.isDigit() } && entry.barcode.length >= 8) {
                                    onLookupBarcode(entry.barcode)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = AshokaNavyDeep,
                            border = BorderStroke(1.dp, GlassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.productName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${entry.brand} • NOVA ${entry.novaLevel} • ${entry.timestampLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = vColor.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, vColor)
                                ) {
                                    Text(
                                        text = "${entry.score}/100",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = vColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun VerdictResultCard(
    result: FoodScanResult,
    copy: LocalizedCopy,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onVerifyFssai: () -> Unit,
    onMarkJunkAvoided: () -> Unit,
    onAskAi: () -> Unit
) {
    val accent = when (result.verdict) {
        VerdictLevel.RED -> VerdictRed
        VerdictLevel.YELLOW -> VerdictYellow
        VerdictLevel.GREEN -> VerdictGreen
    }
    val novaLabel = when (result.novaLevel) {
        1 -> "NOVA 1 • Whole Food"
        2 -> "NOVA 2 • Culinary"
        3 -> "NOVA 3 • Processed"
        else -> "NOVA 4 • Ultra-Processed"
    }

    TirangaGlassCard(
        accentBorderColor = accent.copy(alpha = 0.7f),
        modifier = Modifier.testTag("scanner_verdict_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            VerdictBadge(verdict = result.verdict, copy = copy)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AshokaNavyDeep,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "Score ${result.score}/100",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AshokaNavyDeep,
                    border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "NOVA ${result.novaLevel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AshokaChakraBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = result.productName,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )
        Text(
            text = "${result.brand} • $novaLabel • ${result.source}",
            style = MaterialTheme.typography.labelMedium,
            color = AshokaChakraBlue
        )
        Text(
            text = "Evaluated for: ${SatyadharStrings.roleLabel(result.evaluatedForRole, copy)}",
            style = MaterialTheme.typography.labelSmall,
            color = TirangaSaffron
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Summary + TTS Listen Button
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AshokaNavyDeep,
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = result.translatedSummary ?: result.verdictSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onToggleSpeak,
                    modifier = Modifier.testTag("scanner_listen_tts_btn"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, TirangaSaffron),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = TirangaSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSpeaking) copy.stopAudioBtn else copy.listenVerdictBtn,
                        style = MaterialTheme.typography.labelLarge,
                        color = TirangaSaffron
                    )
                }
            }
        }

        // Strict Family / Goal Alert
        result.strictGoalAlert?.let { alert ->
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VerdictRedSoft,
                border = BorderStroke(1.dp, VerdictRed.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = VerdictRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = alert, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
            }
        }

        // 14-Digit FSSAI License Verifier Strip
        result.fssaiLicense?.let { lic ->
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AshokaChakraSoft,
                border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = TirangaGreenBright, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "FSSAI Lic. No. $lic",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Auto-extracted 14-digit license",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onVerifyFssai,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AshokaChakraBlue),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("verify_fssai_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = AshokaChakraBlue, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("FoSCoS", style = MaterialTheme.typography.labelSmall, color = AshokaChakraBlue)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Detected Flags
        Text(
            text = copy.detectedFlagsTitle,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))

        if (result.flags.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VerdictGreenSoft,
                border = BorderStroke(1.dp, VerdictGreen.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VerdictGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = copy.noFlagsSafeMsg, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                result.flags.forEach { flag ->
                    val flagColor = when (flag.severity) {
                        VerdictLevel.RED -> VerdictRed
                        VerdictLevel.YELLOW -> VerdictYellow
                        VerdictLevel.GREEN -> VerdictGreen
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = flagColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, flagColor.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "${flag.category} (${flag.matchedTerm})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = flagColor
                            )
                            Text(
                                text = flag.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Offline INS / E-Number & Hidden Sugar Decoder
        if (result.decodedAdditives.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Science, contentDescription = null, tint = TirangaSaffron, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = copy.additiveDecoderTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                result.decodedAdditives.forEach { add ->
                    val c = when (add.riskLevel) {
                        VerdictLevel.RED -> VerdictRed
                        VerdictLevel.YELLOW -> VerdictYellow
                        VerdictLevel.GREEN -> VerdictGreen
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AshokaNavyDeep,
                        border = BorderStroke(1.dp, c.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "${add.code} • ${add.name} (${add.category})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = c
                            )
                            Text(
                                text = add.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Desi Clean Swap Recommendation + "I Avoided This Junk Packet (+1)" on RED/YELLOW
        if (result.verdict != VerdictLevel.GREEN && result.desiCleanSwap.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VerdictGreenSoft,
                border = BorderStroke(1.dp, VerdictGreen.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = VerdictGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Desi Clean Swap",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = VerdictGreen
                        )
                        Text(
                            text = result.desiCleanSwap,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onMarkJunkAvoided,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("mark_junk_avoided_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TirangaGreenBright,
                    contentColor = AshokaNavyDeep
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = copy.junkAvoidedBtn,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onAskAi,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .testTag("scanner_ask_ai_google_search_btn"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, AshokaChakraBlue)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = AshokaChakraBlue,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Ask Swasthya AI + Live Google Search",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = AshokaChakraBlue
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "${copy.ingredientsLabel}:",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Text(
            text = result.ingredientsText,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun ZeroDeadEndOcrCard(
    barcode: String,
    prefilledIngredients: String,
    detectedFssai: String?,
    copy: LocalizedCopy,
    onScanBackLabelLive: () -> Unit,
    onScanBackLabelGallery: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    var productName by remember(barcode) { mutableStateOf("") }
    var brand by remember(barcode) { mutableStateOf("") }
    var ingredients by remember(barcode, prefilledIngredients) { mutableStateOf(prefilledIngredients) }

    TirangaGlassCard(
        accentBorderColor = TirangaSaffron.copy(alpha = 0.7f),
        modifier = Modifier.testTag("missing_product_form")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = TirangaSaffron)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = copy.notFoundTitle,
                style = MaterialTheme.typography.titleMedium,
                color = TirangaSaffron
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Barcode $barcode missed online databases. Snap the back ingredients label now for instant offline verdict + 1-tap save for all of India!",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Prominent 1-Tap Back-Label OCR Bridge
        Button(
            onClick = onScanBackLabelLive,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("scan_back_label_now_btn"),
            colors = ButtonDefaults.buttonColors(
                containerColor = TirangaSaffron,
                contentColor = AshokaNavyDeep
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = copy.scanBackLabelNowBtn,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onScanBackLabelGallery,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, AshokaChakraBlue)
        ) {
            Text("Or Pick Label Photo from Gallery", color = AshokaChakraBlue, style = MaterialTheme.typography.labelMedium)
        }

        if (detectedFssai != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Auto-detected FSSAI License: $detectedFssai",
                style = MaterialTheme.typography.labelSmall,
                color = TirangaGreenBright
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = productName,
            onValueChange = { productName = it },
            label = { Text(copy.productNameLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TirangaSaffron,
                unfocusedBorderColor = GlassBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = brand,
            onValueChange = { brand = it },
            label = { Text(copy.brandLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TirangaSaffron,
                unfocusedBorderColor = GlassBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = ingredients,
            onValueChange = { ingredients = it },
            label = { Text(copy.ingredientsLabel) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TirangaSaffron,
                unfocusedBorderColor = GlassBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { onSubmit(barcode, productName, brand, ingredients) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("submit_missing_product_btn"),
            colors = ButtonDefaults.buttonColors(
                containerColor = TirangaGreenBright,
                contentColor = AshokaNavyDeep
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = copy.saveForIndiaBtn,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
