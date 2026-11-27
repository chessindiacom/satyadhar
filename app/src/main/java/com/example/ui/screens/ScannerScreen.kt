package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.FoodScanResult
import com.example.data.LocalizedCopy
import com.example.data.StarterData
import com.example.data.VerdictLevel
import com.example.ui.components.LiveBarcodeScannerView
import com.example.ui.components.TirangaGlassCard
import com.example.ui.components.VerdictBadge
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaChakraSoft
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaGreenSoft
import com.example.ui.theme.TirangaSaffron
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
    onSetLiveCameraOpen: (Boolean) -> Unit,
    onBarcodeDetected: (String) -> Unit,
    onManualBarcodeChange: (String) -> Unit,
    onLookupBarcode: (String) -> Unit,
    onScanLabelPhoto: (Uri) -> Unit,
    onToggleSpeakVerdict: () -> Unit,
    onSubmitMissingProduct: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetLiveCameraOpen(true)
        }
    }

    // Zero-permission Android Photo Picker for ingredient label OCR
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onScanLabelPhoto(uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Dual Camera / Photo OCR Controls
        item {
            TirangaGlassCard(accentBorderColor = AshokaChakraBlue.copy(alpha = 0.4f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        tint = TirangaSaffron,
                        modifier = Modifier.size(24.dp)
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

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (state.isLiveCameraOpen) {
                                onSetLiveCameraOpen(false)
                            } else {
                                val hasCam = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasCam) {
                                    onSetLiveCameraOpen(true)
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("toggle_live_camera_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isLiveCameraOpen) VerdictRed else TirangaSaffron,
                            contentColor = if (state.isLiveCameraOpen) TextPrimary else AshokaNavyDeep
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isLiveCameraOpen) copy.stopCameraBtn else copy.liveCameraBtn,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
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
                            .height(50.dp)
                            .testTag("photo_ocr_btn"),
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
                            color = TextPrimary
                        )
                    }
                }

                // Live Camera Barcode Scanner Stream
                if (state.isLiveCameraOpen) {
                    Spacer(modifier = Modifier.height(14.dp))
                    LiveBarcodeScannerView(
                        onBarcodeScanned = onBarcodeDetected,
                        modifier = Modifier.testTag("live_barcode_camera_view")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Manual Barcode Search Input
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
                                color = TextSecondary
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { onLookupBarcode(state.manualBarcodeInput) }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manual_barcode_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = scannerFieldColors()
                    )

                    Button(
                        onClick = { onLookupBarcode(state.manualBarcodeInput) },
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("barcode_search_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AshokaChakraBlue,
                            contentColor = AshokaNavyDeep
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = copy.searchBtn
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2 One-Tap Indian Product Sample Buttons
                Text(
                    text = copy.sampleProductsLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onLookupBarcode(StarterData.SAMPLE_BARCODE_RED) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sample_product_red_btn"),
                        border = BorderStroke(1.dp, VerdictRed.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = copy.sampleUnhealthyBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = VerdictRed
                        )
                    }

                    OutlinedButton(
                        onClick = { onLookupBarcode(StarterData.SAMPLE_BARCODE_GREEN) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sample_product_green_btn"),
                        border = BorderStroke(1.dp, VerdictGreen.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = copy.sampleHealthyBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = VerdictGreen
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = TirangaSaffron,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Analyzing ingredients & food truth...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Verdict Result Card
        state.scanResult?.let { result ->
            item {
                ScanVerdictCard(
                    result = result,
                    copy = copy,
                    isSpeaking = state.isSpeakingAudio,
                    onToggleSpeak = onToggleSpeakVerdict
                )
            }
        }

        // Community "Submit Missing Product" Form when barcode is not found
        state.notFoundBarcode?.let { missingCode ->
            item {
                MissingProductFormCard(
                    barcode = missingCode,
                    copy = copy,
                    onSubmit = onSubmitMissingProduct
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ScanVerdictCard(
    result: FoodScanResult,
    copy: LocalizedCopy,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit
) {
    val borderColor = when (result.verdict) {
        VerdictLevel.RED -> VerdictRed.copy(alpha = 0.65f)
        VerdictLevel.YELLOW -> VerdictYellow.copy(alpha = 0.65f)
        VerdictLevel.GREEN -> VerdictGreen.copy(alpha = 0.65f)
    }

    TirangaGlassCard(
        accentBorderColor = borderColor,
        modifier = Modifier.testTag("scan_verdict_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            VerdictBadge(verdict = result.verdict, copy = copy)
            Surface(
                shape = RoundedCornerShape(50),
                color = AshokaNavyDeep,
                border = BorderStroke(1.dp, borderColor)
            ) {
                Text(
                    text = "Score ${result.score}/100",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = result.productName,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )
        Text(
            text = "${result.brand} • ${result.source}",
            style = MaterialTheme.typography.bodySmall,
            color = AshokaChakraBlue
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Verdict Headline + Multilingual Summary
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AshokaNavyDeep,
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = result.verdictHeadline,
                    style = MaterialTheme.typography.titleSmall,
                    color = borderColor
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = result.translatedSummary ?: result.verdictSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        }

        // Extra-strict Diabetes / Kids Goal Alert
        if (result.strictGoalAlert != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VerdictRedSoft,
                border = BorderStroke(1.dp, VerdictRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = result.strictGoalAlert,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Listen (TTS) Button
        Button(
            onClick = onToggleSpeak,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("listen_verdict_btn"),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSpeaking) VerdictRed else AshokaChakraSoft,
                contentColor = if (isSpeaking) TextPrimary else AshokaChakraBlue
            ),
            border = BorderStroke(1.dp, if (isSpeaking) VerdictRed else AshokaChakraBlue),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSpeaking) copy.stopAudioBtn else copy.listenVerdictBtn,
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = copy.detectedFlagsTitle,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (result.flags.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VerdictGreenSoft,
                border = BorderStroke(1.dp, VerdictGreen.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = VerdictGreen
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = copy.noFlagsSafeMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        } else {
            result.flags.forEach { flag ->
                val flagColor = if (flag.severity == VerdictLevel.RED) VerdictRed else VerdictYellow
                val flagBg = if (flag.severity == VerdictLevel.RED) VerdictRedSoft else VerdictYellowSoft
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = flagBg,
                    border = BorderStroke(1.dp, flagColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = flagColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${flag.category} (${flag.matchedTerm})",
                                style = MaterialTheme.typography.labelLarge,
                                color = flagColor
                            )
                            Text(
                                text = flag.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = copy.ingredientsLabel,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = result.ingredientsText,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun MissingProductFormCard(
    barcode: String,
    copy: LocalizedCopy,
    onSubmit: (String, String, String, String) -> Unit
) {
    var name by remember(barcode) { mutableStateOf("") }
    var brand by remember(barcode) { mutableStateOf("") }
    var ingredients by remember(barcode) { mutableStateOf("") }

    TirangaGlassCard(
        accentBorderColor = TirangaSaffron.copy(alpha = 0.6f),
        modifier = Modifier.testTag("missing_product_form")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.AddCircle,
                contentDescription = null,
                tint = TirangaSaffron
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = copy.notFoundTitle,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Barcode: $barcode",
            style = MaterialTheme.typography.labelMedium,
            color = AshokaChakraBlue
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(copy.productNameLabel) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("submit_product_name_input"),
            colors = scannerFieldColors(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = brand,
            onValueChange = { brand = it },
            label = { Text(copy.brandLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = scannerFieldColors(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = ingredients,
            onValueChange = { ingredients = it },
            label = { Text(copy.ingredientsLabel) },
            minLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("submit_product_ingredients_input"),
            colors = scannerFieldColors(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { onSubmit(barcode, name, brand, ingredients) },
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
            Text(
                text = copy.submitProductBtn,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun scannerFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AshokaChakraBlue,
    unfocusedBorderColor = GlassBorder,
    focusedLabelColor = AshokaChakraBlue,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = TirangaSaffron,
    focusedContainerColor = AshokaNavyDeep,
    unfocusedContainerColor = AshokaNavyDeep
)
