package com.example.streetvibe.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.viewmodel.HomeViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanHome(
    viewModel: HomeViewModel,
    onProductClick: (Int) -> Unit,
    onLogoutSuccess: () -> Unit,
    onNavigateToProfile: (() -> Unit)? = null,
    onNavigateToTransactions: (() -> Unit)? = null,
    onNavigateToSeller: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState
    val padMed = dimensionResource(R.dimen.padding_medium)
    val spaceSmall = dimensionResource(R.dimen.spacing_small)
    val spaceMed = dimensionResource(R.dimen.spacing_medium)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (onNavigateToSeller != null && uiState.user?.role == "seller") {
                        IconButton(onClick = onNavigateToSeller) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = stringResource(R.string.title_etalase_seller)
                            )
                        }
                    }
                    if (onNavigateToTransactions != null) {
                        IconButton(onClick = onNavigateToTransactions) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = stringResource(R.string.title_riwayat_transaksi)
                            )
                        }
                    }
                    if (onNavigateToProfile != null) {
                        IconButton(onClick = onNavigateToProfile) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = stringResource(R.string.title_profil)
                            )
                        }
                    }
                    IconButton(onClick = viewModel::requestLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.cd_logout)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Baris Search + Tombol Filter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = padMed, vertical = spaceSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spaceSmall)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text(stringResource(R.string.hint_search_produk)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = viewModel::onClearSearch) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { viewModel.onSearchSubmit() }),
                    modifier = Modifier.weight(1f)
                )

                FilledTonalIconButton(
                    onClick = viewModel::openFilterSheet,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_large))
                ) {
                    val count = uiState.appliedFilter.activeCount
                    if (count > 0) {
                        BadgedBox(
                            badge = { Badge { Text(count.toString()) } }
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = stringResource(R.string.btn_filter)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = stringResource(R.string.btn_filter)
                        )
                    }
                }
            }

            // Chip 7 Kategori SRS
            LazyRow(
                contentPadding = PaddingValues(horizontal = padMed),
                horizontalArrangement = Arrangement.spacedBy(spaceSmall)
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedCategoryId == null,
                        onClick = { viewModel.onSelectCategory(null) },
                        label = { Text(stringResource(R.string.chip_semua)) }
                    )
                }
                items(uiState.categories, key = { it.idKategori }) { category ->
                    FilterChip(
                        selected = uiState.selectedCategoryId == category.idKategori,
                        onClick = { viewModel.onSelectCategory(category.idKategori) },
                        label = { Text(category.namaKategori) }
                    )
                }
            }

            // Ringkasan Filter Aktif (bisa dihapus satu per satu)
            if (uiState.appliedFilter.activeCount > 0) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = padMed, vertical = spaceSmall / 2),
                    horizontalArrangement = Arrangement.spacedBy(spaceSmall)
                ) {
                    uiState.appliedFilter.ukuran?.takeIf { it.isNotBlank() }?.let { ukuran ->
                        InputChip(
                            selected = true,
                            onClick = { viewModel.removeSingleFilter(HomeViewModel.FILTER_UKURAN) },
                            label = { Text("${stringResource(R.string.label_ukuran)}: $ukuran") },
                            trailingIcon = {
                                Icon(Icons.Default.Close, contentDescription = null, Modifier.size(16.dp))
                            }
                        )
                    }
                    uiState.appliedFilter.kondisi?.takeIf { it.isNotBlank() }?.let { kondisi ->
                        InputChip(
                            selected = true,
                            onClick = { viewModel.removeSingleFilter(HomeViewModel.FILTER_KONDISI) },
                            label = { Text(kondisi) },
                            trailingIcon = {
                                Icon(Icons.Default.Close, contentDescription = null, Modifier.size(16.dp))
                            }
                        )
                    }
                    if (uiState.appliedFilter.minHarga.isNotBlank() || uiState.appliedFilter.maxHarga.isNotBlank()) {
                        val minTxt = uiState.appliedFilter.minHarga.toDoubleOrNull()?.let { formatRupiah(it) } ?: "0"
                        val maxTxt = uiState.appliedFilter.maxHarga.toDoubleOrNull()?.let { formatRupiah(it) } ?: "∞"
                        InputChip(
                            selected = true,
                            onClick = { viewModel.removeSingleFilter(HomeViewModel.FILTER_HARGA) },
                            label = { Text("$minTxt – $maxTxt") },
                            trailingIcon = {
                                Icon(Icons.Default.Close, contentDescription = null, Modifier.size(16.dp))
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spaceSmall))

            // Area Konten Produk
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padMed),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(spaceMed))
                        Button(onClick = viewModel::loadProducts) {
                            Text(stringResource(R.string.btn_coba_lagi))
                        }
                    }
                }

                uiState.products.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padMed),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.empty_products),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (uiState.appliedFilter.activeCount > 0 || uiState.searchQuery.isNotBlank()) {
                            Spacer(modifier = Modifier.height(spaceSmall))
                            TextButton(
                                onClick = {
                                    viewModel.onClearSearch()
                                    viewModel.resetFilters()
                                }
                            ) {
                                Text(stringResource(R.string.btn_reset))
                            }
                        }
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(padMed),
                        verticalArrangement = Arrangement.spacedBy(spaceMed),
                        horizontalArrangement = Arrangement.spacedBy(spaceMed),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.products, key = { it.idProduk }) { product ->
                            ProductGridCard(
                                product = product,
                                baseUrl = viewModel.baseUrl,
                                onClick = { onProductClick(product.idProduk) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheet Multi-Filter
    if (uiState.showFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissFilterSheet,
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = padMed)
                    .padding(bottom = padMed * 2)
            ) {
                Text(
                    text = stringResource(R.string.title_filter),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(spaceMed))

                // Kondisi (sesuai enum backend)
                Text(
                    text = stringResource(R.string.label_kondisi),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(spaceSmall))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spaceSmall),
                    verticalArrangement = Arrangement.spacedBy(spaceSmall / 2)
                ) {
                    HomeViewModel.KONDISI_OPTIONS.forEach { opsi ->
                        FilterChip(
                            selected = uiState.draftFilter.kondisi == opsi,
                            onClick = { viewModel.onDraftKondisiChange(opsi) },
                            label = { Text(opsi) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spaceMed))

                // Ukuran (pilihan cepat + input kustom)
                Text(
                    text = stringResource(R.string.label_ukuran),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(spaceSmall))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spaceSmall),
                    verticalArrangement = Arrangement.spacedBy(spaceSmall / 2)
                ) {
                    HomeViewModel.UKURAN_QUICK_OPTIONS.forEach { size ->
                        FilterChip(
                            selected = uiState.draftFilter.ukuran.equals(size, ignoreCase = true),
                            onClick = {
                                val next = if (uiState.draftFilter.ukuran.equals(size, ignoreCase = true)) {
                                    null
                                } else {
                                    size
                                }
                                viewModel.onDraftUkuranChange(next)
                            },
                            label = { Text(size) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(spaceSmall))
                OutlinedTextField(
                    value = uiState.draftFilter.ukuran ?: "",
                    onValueChange = { viewModel.onDraftUkuranChange(it.ifBlank { null }) },
                    placeholder = { Text(stringResource(R.string.hint_ukuran_custom)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(spaceMed))

                // Rentang Harga
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spaceSmall)
                ) {
                    OutlinedTextField(
                        value = uiState.draftFilter.minHarga,
                        onValueChange = viewModel::onDraftMinHargaChange,
                        label = { Text(stringResource(R.string.label_harga_min)) },
                        isError = uiState.filterErrorRes != null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = uiState.draftFilter.maxHarga,
                        onValueChange = viewModel::onDraftMaxHargaChange,
                        label = { Text(stringResource(R.string.label_harga_max)) },
                        isError = uiState.filterErrorRes != null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                uiState.filterErrorRes?.let { resId ->
                    Text(
                        text = stringResource(resId),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = spaceSmall / 2)
                    )
                }

                Spacer(modifier = Modifier.height(spaceMed))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spaceSmall)
                ) {
                    OutlinedButton(
                        onClick = viewModel::resetFilters,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.btn_reset))
                    }
                    Button(
                        onClick = viewModel::applyFilter,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.btn_terapkan))
                    }
                }
            }
        }
    }

    // Pop-up Konfirmasi Logout
    if (uiState.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissLogoutDialog,
            title = { Text(stringResource(R.string.dialog_logout_title)) },
            text = { Text(stringResource(R.string.dialog_logout_msg)) },
            confirmButton = {
                Button(onClick = { viewModel.confirmLogout(onLogoutSuccess) }) {
                    Text(stringResource(R.string.btn_ya))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissLogoutDialog) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}

@Composable
private fun ProductGridCard(
    product: ProductData,
    baseUrl: String,
    onClick: () -> Unit
) {
    val imageUrl = resolveProductImageUrl(baseUrl, product.gambarUrl)
    val padSmall = dimensionResource(R.dimen.padding_small)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius))
    ) {
        Column {
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = product.namaProduk,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(
                            RoundedCornerShape(
                                topStart = dimensionResource(R.dimen.card_corner_radius),
                                topEnd = dimensionResource(R.dimen.card_corner_radius)
                            )
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_large))
                    )
                }
            }

            Column(modifier = Modifier.padding(padSmall)) {
                Text(
                    text = product.namaProduk,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${product.brand} • ${product.ukuran}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.kondisi,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatRupiah(product.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun resolveProductImageUrl(baseUrl: String, path: String?): String? {
    if (path.isNullOrBlank()) return null
    return if (path.startsWith("http://") || path.startsWith("https://")) {
        path
    } else {
        baseUrl.trimEnd('/') + "/" + path.trimStart('/')
    }
}

private fun formatRupiah(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(
        Locale.Builder().setLanguage("id").setRegion("ID").build()
    )
    format.maximumFractionDigits = 0
    return format.format(value)
}