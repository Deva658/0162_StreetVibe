package com.example.streetvibe.view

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.streetvibe.R
import com.example.streetvibe.viewmodel.CategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKelolaKategori(
    viewModel: CategoryViewModel,
    onNavigateBack: () -> Unit,
    onDataChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    val padMed = dimensionResource(R.dimen.padding_medium)
    val spaceTiny = dimensionResource(R.dimen.spacing_tiny)
    val spaceSmall = dimensionResource(R.dimen.spacing_small)
    val spaceMed = dimensionResource(R.dimen.spacing_medium)

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = { Column {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_kelola_kategori),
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
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = { Text(stringResource(R.string.hint_cari_kategori)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = padMed)
            )
        } },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::openAddDialog) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.title_tambah_kategori)
                )
            }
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
                    Button(onClick = { viewModel.loadCategories() }) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }

            uiState.categories.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(padMed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.empty_categories),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = padMed,
                        end = padMed,
                        top = spaceSmall,
                        bottom = padMed * 5
                    ),
                    verticalArrangement = Arrangement.spacedBy(spaceSmall),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    items(uiState.categories, key = { it.idKategori }) { category ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = dimensionResource(R.dimen.card_elevation)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(padMed),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = category.namaKategori,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val desc = category.deskripsi.orEmpty()
                                    if (desc.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(spaceTiny))
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { viewModel.openEditDialog(category) }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = stringResource(R.string.btn_edit),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.requestDeleteCategory(category) },
                                    enabled = !uiState.isSaving
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.btn_hapus),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Tambah / Edit Kategori
    if (uiState.showFormDialog) {
        AlertDialog(
            onDismissRequest = { if (!uiState.isSaving) viewModel.dismissFormDialog() },
            title = {
                Text(
                    text = stringResource(
                        if (uiState.editingCategory == null) {
                            R.string.title_tambah_kategori
                        } else {
                            R.string.title_edit_kategori
                        }
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(spaceSmall)) {
                    OutlinedTextField(
                        value = uiState.namaInput,
                        onValueChange = viewModel::onNamaInputChange,
                        label = { Text(stringResource(R.string.label_nama_kategori)) },
                        isError = uiState.namaErrorRes != null,
                        supportingText = {
                            uiState.namaErrorRes?.let { resId ->
                                Text(text = stringResource(resId))
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.deskripsiInput,
                        onValueChange = viewModel::onDeskripsiInputChange,
                        label = { Text(stringResource(R.string.label_deskripsi_kategori)) },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.saveCategory(onDataChanged) },
                    enabled = !uiState.isSaving
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small)),
                            strokeWidth = dimensionResource(R.dimen.divider_thickness) * 2,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(stringResource(R.string.btn_simpan))
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::dismissFormDialog,
                    enabled = !uiState.isSaving
                ) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Kategori
    if (uiState.categoryPendingDelete != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            title = { Text(stringResource(R.string.dialog_hapus_kategori_title)) },
            text = { Text(stringResource(R.string.dialog_hapus_kategori_msg)) },
            confirmButton = {
                Button(onClick = { viewModel.confirmDeleteCategory(onDataChanged) }) {
                    Text(stringResource(R.string.btn_ya))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDeleteDialog) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}