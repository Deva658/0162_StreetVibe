package com.example.streetvibe.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.example.streetvibe.R
import com.example.streetvibe.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanProfil(
    viewModel: ProfileViewModel,
    onNavigateBack: () -> Unit,
    onAccountDeleted: () -> Unit,
    onProfileChanged: () -> Unit,
    onNavigateToSeller: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    val padMed = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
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
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_profil),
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
                },
                actions = {
                    TextButton(onClick = { viewModel.showSearch(true) }) {
                        Text(stringResource(R.string.btn_cari_penjual))
                    }
                    TextButton(onClick = { viewModel.showDelete(true) }) {
                        Text(stringResource(R.string.btn_hapus_akun), color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading && uiState.user == null -> {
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

            uiState.loadErrorMessage != null && uiState.user == null -> {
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
                    Button(onClick = viewModel::loadProfile) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }

            else -> {
                val isSeller = uiState.user?.role.equals("seller", ignoreCase = true)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(padMed),
                    verticalArrangement = Arrangement.spacedBy(spaceSmall)
                ) {
                    // Header Profil & Lencana Role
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
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_size_large))
                            )
                            Spacer(modifier = Modifier.width(spaceMed))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.user?.nama.orEmpty(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = uiState.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(spaceTiny))
                                AssistChip(
                                    onClick = {},
                                    label = {
                                        Text(
                                            text = if (isSeller) {
                                                stringResource(R.string.role_seller)
                                            } else {
                                                stringResource(R.string.role_buyer)
                                            },
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spaceTiny))

                    // Form Edit Profil
                    OutlinedTextField(
                        value = uiState.email,
                        onValueChange = {},
                        label = { Text(stringResource(R.string.label_email)) },
                        enabled = false,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.nama,
                        onValueChange = viewModel::onNamaChange,
                        label = { Text(stringResource(R.string.label_nama)) },
                        isError = uiState.namaErrorRes != null,
                        supportingText = {
                            uiState.namaErrorRes?.let { resId ->
                                Text(
                                    text = stringResource(resId),
                                    modifier = Modifier.padding(top = spaceTiny, bottom = spaceTiny)
                                )
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.noHp,
                        onValueChange = viewModel::onNoHpChange,
                        label = { Text(stringResource(R.string.label_no_hp)) },
                        isError = uiState.noHpErrorRes != null,
                        supportingText = {
                            val helperText = uiState.noHpErrorRes?.let { stringResource(it) }
                                ?: stringResource(R.string.helper_no_hp)
                            Text(
                                text = helperText,
                                modifier = Modifier.padding(top = spaceTiny, bottom = spaceTiny)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.alamat,
                        onValueChange = viewModel::onAlamatChange,
                        label = { Text(stringResource(R.string.label_alamat)) },
                        minLines = 2,
                        maxLines = 4,
                        supportingText = {},
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { viewModel.saveProfile(onProfileChanged) },
                        enabled = !uiState.isSaving,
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
                            Text(stringResource(R.string.btn_simpan_profil))
                        }
                    }

                    Spacer(modifier = Modifier.height(spaceSmall))
                    HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                    Spacer(modifier = Modifier.height(spaceSmall))

                    // Kartu Status / Aktivasi Mode Seller
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSeller) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(padMed),
                            verticalArrangement = Arrangement.spacedBy(spaceSmall)
                        ) {
                            if (isSeller) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium))
                                    )
                                    Spacer(modifier = Modifier.width(padSmall))
                                    Text(
                                        text = stringResource(R.string.info_seller_aktif),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                if (onNavigateToSeller != null) {
                                    Button(
                                        onClick = onNavigateToSeller,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Storefront,
                                            contentDescription = null,
                                            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                        )
                                        Spacer(modifier = Modifier.width(padSmall))
                                        Text(stringResource(R.string.title_etalase_seller))
                                    }
                                }
                            } else {
                                Text(
                                    text = stringResource(R.string.info_buyer_note),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(
                                    onClick = viewModel::requestActivateSeller,
                                    enabled = !uiState.isSaving,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(dimensionResource(R.dimen.button_height))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Storefront,
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                    )
                                    Spacer(modifier = Modifier.width(padSmall))
                                    Text(stringResource(R.string.btn_aktifkan_seller))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showSearchDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showSearch(false) },
            title = { Text(stringResource(R.string.btn_cari_penjual)) },
            text = {
                Column {
                    OutlinedTextField(
                        value = uiState.sellerQuery,
                        onValueChange = viewModel::onSellerQueryChange,
                        label = { Text(stringResource(R.string.label_nama)) },
                        singleLine = true
                    )
                    uiState.sellers.take(5).forEach { Text("${it.nama} - ${it.alamat}") }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.showSearch(false) }) {
                    Text(stringResource(R.string.kembali))
                }
            }
        )
    }

    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showDelete(false) },
            title = { Text(stringResource(R.string.btn_hapus_akun)) },
            text = { Text(stringResource(R.string.dialog_hapus_akun_msg)) },
            confirmButton = {
                Button(onClick = { viewModel.deleteAccount(onAccountDeleted) }) {
                    Text(stringResource(R.string.btn_ya))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showDelete(false) }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }

    if (uiState.showSellerDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissSellerDialog,
            title = { Text(stringResource(R.string.dialog_seller_title)) },
            text = { Text(stringResource(R.string.dialog_seller_msg)) },
            confirmButton = {
                Button(onClick = { viewModel.confirmActivateSeller(onProfileChanged) }) {
                    Text(stringResource(R.string.btn_ya))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissSellerDialog) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}