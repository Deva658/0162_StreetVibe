package com.example.streetvibe.view

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.viewmodel.SellerProductsViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEtalaseSeller(
    viewModel: SellerProductsViewModel,
    onNavigateBack: () -> Unit,
    onAddProduct: () -> Unit,
    onEditProduct: (Int) -> Unit,
    onManageCategories: () -> Unit,
    onDataChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    val padMed = dimensionResource(R.dimen.padding_medium)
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
                        text = stringResource(R.string.title_etalase_seller),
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
                    IconButton(onClick = onManageCategories) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = stringResource(R.string.btn_kelola_kategori)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddProduct) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.title_tambah_produk)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Filter Tab Status Produk Seller
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = padMed, vertical = spaceSmall),
                horizontalArrangement = Arrangement.spacedBy(spaceSmall)
            ) {
                FilterChip(
                    selected = uiState.selectedStatusFilter == null,
                    onClick = { viewModel.onStatusFilterChange(null) },
                    label = { Text(stringResource(R.string.chip_semua)) }
                )
                FilterChip(
                    selected = uiState.selectedStatusFilter == "Tersedia",
                    onClick = { viewModel.onStatusFilterChange("Tersedia") },
                    label = { Text(stringResource(R.string.status_tersedia)) }
                )
                FilterChip(
                    selected = uiState.selectedStatusFilter == "Terjual",
                    onClick = { viewModel.onStatusFilterChange("Terjual") },
                    label = { Text(stringResource(R.string.status_terjual)) }
                )
            }

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
                        Button(onClick = viewModel::loadSellerProducts) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }

                uiState.displayedProducts.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padMed),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.empty_seller_products),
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
                        verticalArrangement = Arrangement.spacedBy(spaceMed),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.displayedProducts, key = { it.idProduk }) { product ->
                            SellerProductCard(
                                product = product,
                                baseUrl = viewModel.baseUrl,
                                isDeleting = uiState.isDeleting,
                                onEditClick = { onEditProduct(product.idProduk) },
                                onDeleteClick = { viewModel.requestDelete(product) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.productPendingDelete != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            title = { Text(stringResource(R.string.dialog_hapus_produk_title)) },
            text = { Text(stringResource(R.string.dialog_hapus_produk_msg)) },
            confirmButton = {
                Button(onClick = { viewModel.confirmDelete(onDataChanged) }) {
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

@Composable
private fun SellerProductCard(
    product: ProductData,
    baseUrl: String,
    isDeleting: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val thumbSize = dimensionResource(R.dimen.image_size_thumb)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val spaceTiny = dimensionResource(R.dimen.spacing_tiny)
    val spaceSmall = dimensionResource(R.dimen.spacing_small)
    val cornerSmall = dimensionResource(R.dimen.corner_radius_small)
    val imageUrl = resolveSellerImageUrl(baseUrl, product.gambarUrl)
    val isAvailable = product.status.equals("Tersedia", ignoreCase = true)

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
                .padding(padSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = product.namaProduk,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(thumbSize)
                        .clip(RoundedCornerShape(cornerSmall))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(thumbSize)
                        .clip(RoundedCornerShape(cornerSmall))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium))
                    )
                }
            }

            Spacer(modifier = Modifier.width(spaceSmall))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.namaProduk,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${product.brand} • ${product.ukuran} • ${product.kondisi}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(spaceTiny))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spaceSmall)
                ) {
                    Text(
                        text = formatSellerRupiah(product.harga),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = if (isAvailable) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        shape = RoundedCornerShape(dimensionResource(R.dimen.badge_corner))
                    ) {
                        Text(
                            text = if (isAvailable) {
                                stringResource(R.string.status_tersedia)
                            } else {
                                stringResource(R.string.status_terjual)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isAvailable) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            },
                            modifier = Modifier.padding(horizontal = padSmall, vertical = spaceTiny / 2)
                        )
                    }
                }
            }

            Column {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.btn_edit),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDeleteClick, enabled = !isDeleting) {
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

private fun resolveSellerImageUrl(baseUrl: String, path: String?): String? {
    if (path.isNullOrBlank()) return null
    return if (path.startsWith("http://") || path.startsWith("https://")) {
        path
    } else {
        baseUrl.trimEnd('/') + "/" + path.trimStart('/')
    }
}

private fun formatSellerRupiah(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(
        Locale.Builder().setLanguage("id").setRegion("ID").build()
    )
    format.maximumFractionDigits = 0
    return format.format(value)
}