package com.example.streetvibe.view

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import com.example.streetvibe.R
import com.example.streetvibe.viewmodel.CheckoutViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanCheckout(
    viewModel: CheckoutViewModel,
    onNavigateBack: () -> Unit,
    onOrderSuccess: (idTransaksi: Int, message: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val padMed = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val spaceTiny = dimensionResource(R.dimen.spacing_tiny)
    val spaceSmall = dimensionResource(R.dimen.spacing_small)
    val spaceMed = dimensionResource(R.dimen.spacing_medium)

    LaunchedEffect(uiState.snackbarMessage, uiState.snackbarMessageRes) {
        val text = uiState.snackbarMessage
            ?: uiState.snackbarMessageRes?.let { context.getString(it) }
            ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(text)
        viewModel.clearSnackbar()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_checkout),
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
        },
        bottomBar = {
            val product = uiState.product
            if (product != null) {
                val isTersedia =
                    product.status.equals("Tersedia", ignoreCase = true) && product.stok > 0
                Surface(
                    tonalElevation = dimensionResource(R.dimen.card_elevation),
                    shadowElevation = dimensionResource(R.dimen.card_elevation),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(padMed),
                        verticalArrangement = Arrangement.spacedBy(spaceSmall)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.label_total_harga),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatCheckoutRupiah(product.harga),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = { viewModel.submitOrder(onOrderSuccess) },
                            enabled = isTersedia && !uiState.isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.button_height))
                        ) {
                            if (uiState.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium)),
                                    strokeWidth = dimensionResource(R.dimen.divider_thickness) * 2,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text(
                                    text = if (isTersedia) {
                                        stringResource(R.string.btn_buat_pesanan)
                                    } else {
                                        stringResource(R.string.status_terjual)
                                    }
                                )
                            }
                        }
                    }
                }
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
                    Button(onClick = viewModel::loadProduct) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }

            uiState.product != null -> {
                val product = uiState.product
                val imageUrl = product.resolveImageUrl(viewModel.baseUrl)
                val thumbSize = dimensionResource(R.dimen.image_size_thumb)
                val cornerSmall = dimensionResource(R.dimen.corner_radius_small)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(padMed),
                    verticalArrangement = Arrangement.spacedBy(spaceMed)
                ) {
                    // Ringkasan Produk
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
                            if (!imageUrl.isNullOrBlank()) {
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
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${product.brand} • ${product.ukuran} • ${product.kondisi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!product.namaSeller.isNullOrBlank()) {
                                    Text(
                                        text = "${stringResource(R.string.label_penjual)}: ${product.namaSeller}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(spaceTiny))
                                Text(
                                    text = formatCheckoutRupiah(product.harga),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Alamat Pengiriman
                    OutlinedTextField(
                        value = uiState.alamatPengiriman,
                        onValueChange = viewModel::onAlamatChange,
                        label = { Text(stringResource(R.string.label_alamat)) },
                        isError = uiState.alamatErrorRes != null,
                        supportingText = {
                            uiState.alamatErrorRes?.let { resId ->
                                Text(text = stringResource(resId))
                            }
                        },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))

                    // Kurir Pengiriman
                    Column(verticalArrangement = Arrangement.spacedBy(spaceTiny)) {
                        Text(
                            text = stringResource(R.string.label_kurir),
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(spaceSmall),
                            verticalArrangement = Arrangement.spacedBy(spaceTiny)
                        ) {
                            CheckoutViewModel.KURIR_OPTIONS.forEach { kurir ->
                                FilterChip(
                                    selected = uiState.selectedKurir == kurir,
                                    onClick = { viewModel.onKurirSelect(kurir) },
                                    label = { Text(kurir) }
                                )
                            }
                        }
                    }

                    // Metode Pembayaran
                    Column(verticalArrangement = Arrangement.spacedBy(spaceTiny)) {
                        Text(
                            text = stringResource(R.string.label_metode_pembayaran),
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(spaceSmall),
                            verticalArrangement = Arrangement.spacedBy(spaceTiny)
                        ) {
                            CheckoutViewModel.METODE_OPTIONS.forEach { metode ->
                                FilterChip(
                                    selected = uiState.selectedMetode == metode,
                                    onClick = { viewModel.onMetodeSelect(metode) },
                                    label = { Text(metode) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatCheckoutRupiah(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 0
    }
    return format.format(value)
}