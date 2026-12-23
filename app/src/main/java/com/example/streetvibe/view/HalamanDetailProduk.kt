package com.example.streetvibe.view

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.viewmodel.DetailProdukViewModel
import com.example.streetvibe.viewmodel.provider.PenyediaViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailProduk(
    onNavigateBack: () -> Unit,
    onBeliClick: (ProductData) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: DetailProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val product = uiState.product

    val density = LocalDensity.current
    val textHeading = with(density) { dimensionResource(R.dimen.text_heading).toSp() }
    val textTitle = with(density) { dimensionResource(R.dimen.text_title).toSp() }
    val textBody = with(density) { dimensionResource(R.dimen.text_body).toSp() }
    val textSmall = with(density) { dimensionResource(R.dimen.text_small).toSp() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_detail_produk),
                        fontSize = textTitle,
                        fontWeight = FontWeight.SemiBold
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
            if (product != null) {
                val isTersedia =
                    product.status.equals("Tersedia", ignoreCase = true) && product.stok > 0
                Surface(
                    tonalElevation = dimensionResource(R.dimen.card_elevation),
                    shadowElevation = dimensionResource(R.dimen.card_elevation),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_medium))
                    ) {
                        Button(
                            onClick = { onBeliClick(product) },
                            enabled = isTersedia,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.corner_radius_medium)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.button_height))
                        ) {
                            Text(
                                text = if (isTersedia) {
                                    stringResource(R.string.btn_beli_sekarang)
                                } else {
                                    stringResource(R.string.status_terjual)
                                },
                                fontSize = textBody,
                                fontWeight = FontWeight.SemiBold
                            )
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
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                        Text(
                            text = stringResource(R.string.loading),
                            fontSize = textBody,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            !uiState.errorMessage.isNullOrBlank() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(dimensionResource(R.dimen.padding_large)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.errorMessage.orEmpty(),
                            fontSize = textBody,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                        Button(
                            onClick = { viewModel.loadDetail() },
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.corner_radius_medium)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.retry),
                                fontSize = textBody
                            )
                        }
                    }
                }
            }

            product != null -> {
                val context = LocalContext.current
                val imageUrl = product.resolveImageUrl(uiState.baseUrl)
                val isTersedia = product.status.equals("Tersedia", ignoreCase = true)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Gambar utama produk via Coil
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.image_height_detail))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Checkroom,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(
                                dimensionResource(R.dimen.padding_extra_large) * 2
                            )
                        )
                        if (!imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(imageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = product.namaProduk,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_medium))
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.padding_small)
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!product.namaKategori.isNullOrBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.corner_radius_small)
                                    )
                                ) {
                                    Text(
                                        text = product.namaKategori,
                                        fontSize = textSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(
                                            horizontal = dimensionResource(R.dimen.padding_small),
                                            vertical = dimensionResource(R.dimen.spacing_tiny)
                                        )
                                    )
                                }
                            }

                            Surface(
                                color = if (isTersedia) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.errorContainer
                                },
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.corner_radius_small)
                                )
                            ) {
                                Text(
                                    text = if (isTersedia) {
                                        stringResource(R.string.status_tersedia)
                                    } else {
                                        stringResource(R.string.status_terjual)
                                    },
                                    fontSize = textSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isTersedia) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    },
                                    modifier = Modifier.padding(
                                        horizontal = dimensionResource(R.dimen.padding_small),
                                        vertical = dimensionResource(R.dimen.spacing_tiny)
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

                        Text(
                            text = product.namaProduk,
                            fontSize = textTitle,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_tiny)))

                        Text(
                            text = formatRupiahDetail(product.harga),
                            fontSize = textHeading,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))

                        // Spesifikasi produk
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.corner_radius_medium)
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = dimensionResource(R.dimen.card_elevation)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.padding_medium))
                            ) {
                                SpecRow(
                                    label = stringResource(R.string.label_brand),
                                    value = product.brand,
                                    fontSize = textBody
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(
                                        vertical = dimensionResource(R.dimen.padding_small)
                                    )
                                )
                                SpecRow(
                                    label = stringResource(R.string.label_ukuran),
                                    value = product.ukuran,
                                    fontSize = textBody
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(
                                        vertical = dimensionResource(R.dimen.padding_small)
                                    )
                                )
                                SpecRow(
                                    label = stringResource(R.string.label_kondisi),
                                    value = product.kondisi,
                                    fontSize = textBody
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(
                                        vertical = dimensionResource(R.dimen.padding_small)
                                    )
                                )
                                SpecRow(
                                    label = stringResource(R.string.label_status),
                                    value = if (isTersedia) {
                                        stringResource(R.string.status_tersedia)
                                    } else {
                                        stringResource(R.string.status_terjual)
                                    },
                                    fontSize = textBody
                                )
                            }
                        }

                        if (!product.deskripsi.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.corner_radius_medium)
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = dimensionResource(R.dimen.card_elevation)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(dimensionResource(R.dimen.padding_medium))
                                ) {
                                    Text(
                                        text = stringResource(R.string.label_deskripsi),
                                        fontSize = textBody,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(
                                        modifier = Modifier.height(
                                            dimensionResource(R.dimen.padding_small)
                                        )
                                    )
                                    Text(
                                        text = product.deskripsi,
                                        fontSize = textBody,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (!product.namaSeller.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.corner_radius_medium)
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = dimensionResource(R.dimen.card_elevation)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(dimensionResource(R.dimen.padding_medium)),
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.padding_small)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(R.string.label_penjual),
                                        fontSize = textBody,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.padding_small)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Storefront,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(
                                                dimensionResource(R.dimen.icon_size_small)
                                            )
                                        )
                                        Text(
                                            text = product.namaSeller,
                                            fontSize = textBody,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (!product.noHpSeller.isNullOrBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(
                                                dimensionResource(R.dimen.padding_small)
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Phone,
                                                contentDescription = stringResource(R.string.label_no_hp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(
                                                    dimensionResource(R.dimen.icon_size_small)
                                                )
                                            )
                                            Text(
                                                text = product.noHpSeller,
                                                fontSize = textSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (!product.alamatSeller.isNullOrBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(
                                                dimensionResource(R.dimen.padding_small)
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocationOn,
                                                contentDescription = stringResource(R.string.label_alamat),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(
                                                    dimensionResource(R.dimen.icon_size_small)
                                                )
                                            )
                                            Text(
                                                text = product.alamatSeller,
                                                fontSize = textSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_large)))
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecRow(
    label: String,
    value: String,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = fontSize,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun formatRupiahDetail(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 0
    }
    return formatter.format(amount)
}