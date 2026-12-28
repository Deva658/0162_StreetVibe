package com.example.streetvibe.view

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.streetvibe.R
import com.example.streetvibe.viewmodel.FormProdukViewModel
import java.io.File

private val ALLOWED_IMAGE_MIMES = setOf(
    "image/jpeg",
    "image/jpg",
    "image/png",
    "image/webp"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanFormProduk(
    viewModel: FormProdukViewModel,
    onNavigateBack: () -> Unit,
    onSaveSuccess: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var categoryExpanded by remember { mutableStateOf(false) }

    // Disimpan dengan rememberSaveable agar aman saat Activity recreate ketika kamera terbuka
    var pendingCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCameraFilePath by rememberSaveable { mutableStateOf<String?>(null) }

    val padMed = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val spaceTiny = dimensionResource(R.dimen.spacing_tiny)
    val spaceSmall = dimensionResource(R.dimen.spacing_small)
    val spaceMed = dimensionResource(R.dimen.spacing_medium)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            if (isAllowedImageMime(context, uri)) {
                viewModel.onImageUriSelected(context, uri)
            } else {
                viewModel.onImagePickError(R.string.err_foto_format)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val savedUriString = pendingCameraUriString
        val savedFilePath = pendingCameraFilePath
        pendingCameraUriString = null
        pendingCameraFilePath = null

        if (success && savedUriString != null) {
            val capturedFile = savedFilePath?.let(::File)
            if (capturedFile != null && capturedFile.exists() && capturedFile.length() > 0L) {
                viewModel.onImageUriSelected(context, Uri.parse(savedUriString))
            } else {
                runCatching { capturedFile?.delete() }
                viewModel.onImagePickError(R.string.err_foto_format)
            }
        } else if (savedFilePath != null) {
            runCatching { File(savedFilePath).delete() }
        }
    }

    val launchCamera = {
        runCatching {
            val (tempFile, uri) = createCameraTempFileAndUri(context)
            pendingCameraFilePath = tempFile.absolutePath
            pendingCameraUriString = uri.toString()
            cameraLauncher.launch(uri)
        }.onFailure { err ->
            pendingCameraFilePath?.let { runCatching { File(it).delete() } }
            pendingCameraFilePath = null
            pendingCameraUriString = null
            val message = if (err is ActivityNotFoundException) {
                context.getString(R.string.err_kamera_tidak_tersedia)
            } else {
                context.getString(
                    R.string.err_kamera_gagal_buka,
                    err.localizedMessage ?: context.getString(R.string.err_kamera_generic)
                )
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (uiState.isEditMode) R.string.title_edit_produk else R.string.title_tambah_produk
                        ),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.kembali)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(spaceSmall))
                        Text(text = stringResource(R.string.loading))
                    }
                }
            }

            uiState.loadErrorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(padMed),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiState.loadErrorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(spaceMed))
                    Button(onClick = viewModel::loadInitialData) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }

            else -> {
                val previewModel: Any? = uiState.selectedImageFile
                    ?: resolveFormImageUrl(viewModel.baseUrl, uiState.existingImageUrl)
                val selectedCategoryName = uiState.categories
                    .firstOrNull { it.idKategori == uiState.selectedCategoryId }
                    ?.namaKategori
                    .orEmpty()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(padMed),
                    verticalArrangement = Arrangement.spacedBy(spaceSmall)
                ) {
                    // Area Foto Produk (dikompres otomatis <= 2 MB oleh ImageCompressor)
                    Text(
                        text = stringResource(R.string.label_foto_produk),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.image_height_preview))
                            .clip(RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (previewModel != null) {
                            AsyncImage(
                                model = previewModel,
                                contentDescription = stringResource(R.string.label_foto_produk),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_size_large))
                            )
                        }
                        if (uiState.isCompressingImage) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spaceSmall)
                    ) {
                        OutlinedButton(
                            onClick = { launchCamera() },
                            enabled = !uiState.isCompressingImage && !uiState.isSaving,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (uiState.isCompressingImage) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small)),
                                    strokeWidth = dimensionResource(R.dimen.divider_thickness) * 2
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                )
                            }
                            Spacer(modifier = Modifier.width(padSmall))
                            Text(text = stringResource(R.string.btn_kamera))
                        }

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    arrayOf("image/jpeg", "image/png", "image/webp")
                                )
                            },
                            enabled = !uiState.isCompressingImage && !uiState.isSaving,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                            )
                            Spacer(modifier = Modifier.width(padSmall))
                            Text(text = stringResource(R.string.btn_galeri))
                        }
                    }

                    if (uiState.selectedImageFile != null) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            TextButton(
                                onClick = viewModel::clearPickedImage,
                                enabled = !uiState.isCompressingImage && !uiState.isSaving,
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                Text(stringResource(R.string.btn_hapus_foto))
                            }
                        }
                    }

                    uiState.fotoErrorRes?.let { resId ->
                        Text(
                            text = stringResource(resId),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(spaceTiny))

                    // Nama Produk
                    OutlinedTextField(
                        value = uiState.namaProduk,
                        onValueChange = viewModel::onNamaProdukChange,
                        label = { Text(stringResource(R.string.label_nama_produk)) },
                        isError = uiState.namaErrorRes != null,
                        supportingText = {
                            uiState.namaErrorRes?.let { resId ->
                                Text(
                                    text = stringResource(resId),
                                    modifier = Modifier.padding(top = spaceTiny)
                                )
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Merek / Brand
                    OutlinedTextField(
                        value = uiState.brand,
                        onValueChange = viewModel::onBrandChange,
                        label = { Text(stringResource(R.string.label_brand)) },
                        isError = uiState.brandErrorRes != null,
                        supportingText = {
                            uiState.brandErrorRes?.let { resId ->
                                Text(
                                    text = stringResource(resId),
                                    modifier = Modifier.padding(top = spaceTiny)
                                )
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Dropdown Kategori (versi aman lintas rilis Material 3)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedCategoryName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.label_kategori)) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null
                                )
                            },
                            isError = uiState.categoryErrorRes != null,
                            supportingText = {
                                uiState.categoryErrorRes?.let { resId ->
                                    Text(
                                        text = stringResource(resId),
                                        modifier = Modifier.padding(top = spaceTiny)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable(enabled = uiState.categories.isNotEmpty()) {
                                    categoryExpanded = true
                                }
                        )
                        DropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            uiState.categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.namaKategori) },
                                    onClick = {
                                        viewModel.onCategorySelect(category.idKategori)
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Ukuran (Pilihan Cepat + Input Manual)
                    Text(
                        text = stringResource(R.string.label_ukuran),
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spaceSmall),
                        verticalArrangement = Arrangement.spacedBy(spaceTiny)
                    ) {
                        FormProdukViewModel.UKURAN_QUICK_OPTIONS.forEach { size ->
                            FilterChip(
                                selected = uiState.ukuran.equals(size, ignoreCase = true),
                                onClick = { viewModel.onUkuranChange(size) },
                                label = { Text(size) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = uiState.ukuran,
                        onValueChange = viewModel::onUkuranChange,
                        placeholder = { Text(stringResource(R.string.hint_ukuran_custom)) },
                        isError = uiState.ukuranErrorRes != null,
                        supportingText = {
                            uiState.ukuranErrorRes?.let { resId ->
                                Text(
                                    text = stringResource(resId),
                                    modifier = Modifier.padding(top = spaceTiny)
                                )
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Kondisi (sesuai CHECK constraint PostgreSQL)
                    Text(
                        text = stringResource(R.string.label_kondisi),
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spaceSmall),
                        verticalArrangement = Arrangement.spacedBy(spaceTiny)
                    ) {
                        FormProdukViewModel.KONDISI_OPTIONS.forEach { kondisi ->
                            FilterChip(
                                selected = uiState.kondisi == kondisi,
                                onClick = { viewModel.onKondisiChange(kondisi) },
                                label = { Text(kondisi) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spaceTiny))

                    // Harga (hanya angka)
                    OutlinedTextField(
                        value = uiState.harga,
                        onValueChange = viewModel::onHargaChange,
                        label = { Text(stringResource(R.string.label_harga)) },
                        isError = uiState.hargaErrorRes != null,
                        supportingText = {
                            uiState.hargaErrorRes?.let { resId ->
                                Text(
                                    text = stringResource(resId),
                                    modifier = Modifier.padding(top = spaceTiny)
                                )
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Status (hanya saat Edit Produk)
                    if (uiState.isEditMode) {
                        Text(
                            text = stringResource(R.string.label_status),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(spaceSmall)) {
                            FormProdukViewModel.STATUS_OPTIONS.forEach { statusOption ->
                                FilterChip(
                                    selected = uiState.status == statusOption,
                                    onClick = { viewModel.onStatusChange(statusOption) },
                                    label = { Text(statusOption) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(spaceTiny))
                    }

                    // Deskripsi (Opsional)
                    OutlinedTextField(
                        value = uiState.deskripsi,
                        onValueChange = viewModel::onDeskripsiChange,
                        label = { Text(stringResource(R.string.label_deskripsi)) },
                        minLines = 3,
                        maxLines = 5,
                        supportingText = {},
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { viewModel.saveProduct(onSaveSuccess) },
                        enabled = !uiState.isSaving && !uiState.isCompressingImage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height))
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium)),
                                strokeWidth = dimensionResource(R.dimen.divider_thickness) * 2,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(stringResource(R.string.btn_simpan))
                        }
                    }

                    Spacer(modifier = Modifier.height(spaceMed))
                }
            }
        }
    }
}

private fun createCameraTempFileAndUri(context: Context): Pair<File, Uri> {
    val cameraDir = File(context.cacheDir, "camera").apply {
        if (!exists()) mkdirs()
        // Bersihkan foto mentah sebelumnya agar cache tidak menumpuk
        listFiles()?.forEach { file ->
            runCatching { file.delete() }
        }
    }
    val tempFile = File.createTempFile("streetvibe_cam_", ".jpg", cameraDir)
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        tempFile
    )
    return tempFile to uri
}

private fun isAllowedImageMime(context: Context, uri: Uri): Boolean {
    val detectedMime = context.contentResolver.getType(uri)?.lowercase()
        ?: guessMimeFromDisplayName(context, uri)
    if (detectedMime.isBlank()) return true
    return detectedMime in ALLOWED_IMAGE_MIMES
}

private fun guessMimeFromDisplayName(context: Context, uri: Uri): String {
    var displayName: String? = null
    runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) displayName = cursor.getString(idx)
            }
        }
    }
    return when (displayName?.substringAfterLast('.', "")?.lowercase()) {
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        else -> ""
    }
}

private fun resolveFormImageUrl(baseUrl: String, path: String?): String? {
    if (path.isNullOrBlank()) return null
    return if (path.startsWith("http://") || path.startsWith("https://")) {
        path
    } else {
        baseUrl.trimEnd('/') + "/" + path.trimStart('/')
    }
}