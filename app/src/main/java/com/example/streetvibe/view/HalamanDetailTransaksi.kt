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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.TransactionItemData
import com.example.streetvibe.viewmodel.DetailTransaksiViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailTransaksi(
    viewModel: DetailTransaksiViewModel,
    onNavigateBack: () -> Unit,
    onOpenReceipt: (String) -> Unit,
    onStatusChanged: (String) -> Unit,
    onReceiptSaved: () -> Unit,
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
                        text = stringResource(R.string.title_detail_transaksi),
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
                    Button(onClick = viewModel::loadDetail) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }

            uiState.detail != null -> {
                val detail = uiState.detail
                val tx = detail.transaction
                val statusLower = tx.statusTransaksi.lowercase()
                val isPending = statusLower.contains("menunggu") || statusLower.contains("pending")
                val isDiproses = statusLower.contains("diproses")
                val isDikirim = statusLower == "dikirim"
                val showSellerProcess = uiState.isSellerOfOrder && isPending
                val showSellerShip = uiState.isSellerOfOrder && isDiproses
                val showBuyerComplete = uiState.isBuyerOfOrder && isDikirim
                val showCancelButton =
                    (uiState.isBuyerOfOrder && isPending) ||
                            (uiState.isSellerOfOrder && (isPending || isDiproses))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(padMed),
                    verticalArrangement = Arrangement.spacedBy(spaceMed)
                ) {
                    // Status & Metadata Transaksi
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = dimensionResource(R.dimen.card_elevation)
                        )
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
                                    text = stringResource(R.string.label_status_pesanan),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Surface(
                                    color = when (statusLower) {
                                        "selesai" -> MaterialTheme.colorScheme.primaryContainer
                                        "dibatalkan" -> MaterialTheme.colorScheme.errorContainer
                                        "dikirim" -> MaterialTheme.colorScheme.tertiaryContainer
                                        else -> MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.badge_corner))
                                ) {
                                    Text(
                                        text = tx.statusTransaksi,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(
                                            horizontal = padSmall,
                                            vertical = spaceTiny
                                        )
                                    )
                                }
                            }
                            HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                            DetailInfoRow(
                                label = stringResource(R.string.label_id_transaksi),
                                value = "#${tx.idTransaksi}"
                            )
                            DetailInfoRow(
                                label = stringResource(R.string.label_kode_struk),
                                value = uiState.effectiveKodeStruk
                            )
                            DetailInfoRow(
                                label = stringResource(R.string.label_tanggal_transaksi),
                                value = formatDetailDate(tx.tanggalTransaksi)
                            )
                            detail.eReceipt?.waktuCetak?.takeIf { it.isNotBlank() }?.let { cetak ->
                                DetailInfoRow(
                                    label = stringResource(R.string.label_waktu_cetak),
                                    value = formatDetailDate(cetak)
                                )
                            }
                        }
                    }

                    // Info Pembeli & Pengiriman
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = dimensionResource(R.dimen.card_elevation)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(padMed),
                            verticalArrangement = Arrangement.spacedBy(spaceSmall)
                        ) {
                            Text(
                                text = stringResource(R.string.label_info_pengiriman),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                            if (!tx.namaBuyer.isNullOrBlank()) {
                                DetailInfoRow(
                                    label = stringResource(R.string.label_pembeli),
                                    value = tx.namaBuyer
                                )
                            }
                            if (!tx.noHpBuyer.isNullOrBlank()) {
                                DetailInfoRow(
                                    label = stringResource(R.string.label_no_hp),
                                    value = tx.noHpBuyer
                                )
                            }
                            if (!tx.alamatPengiriman.isNullOrBlank()) {
                                DetailInfoRow(
                                    label = stringResource(R.string.label_alamat),
                                    value = tx.alamatPengiriman
                                )
                            }
                            if (!tx.kurir.isNullOrBlank()) {
                                DetailInfoRow(
                                    label = stringResource(R.string.label_kurir),
                                    value = tx.kurir
                                )
                            }
                            if (!tx.nomorResi.isNullOrBlank()) {
                                DetailInfoRow(
                                    label = stringResource(R.string.label_nomor_resi),
                                    value = tx.nomorResi
                                )
                            }
                            DetailInfoRow(
                                label = stringResource(R.string.label_metode_pembayaran),
                                value = tx.metodePembayaran
                            )
                        }
                    }

                    // Daftar Item Transaksi
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = dimensionResource(R.dimen.card_elevation)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(padMed),
                            verticalArrangement = Arrangement.spacedBy(spaceSmall)
                        ) {
                            Text(
                                text = stringResource(R.string.label_daftar_item),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                            detail.items.forEachIndexed { index, item ->
                                TransactionItemRow(item = item, baseUrl = viewModel.baseUrl)
                                if (index < detail.items.lastIndex) {
                                    HorizontalDivider(
                                        thickness = dimensionResource(R.dimen.divider_thickness)
                                    )
                                }
                            }
                            HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.label_total_harga),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatDetailRupiah(tx.totalHarga),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Aksi Lifecycle (sesuai peran Seller / Buyer)
                    if (showSellerProcess || showSellerShip || showBuyerComplete || showCancelButton) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = dimensionResource(R.dimen.card_elevation)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(padMed),
                                verticalArrangement = Arrangement.spacedBy(spaceSmall)
                            ) {
                                if (showSellerProcess) {
                                    Button(
                                        onClick = { viewModel.processOrder(onStatusChanged) },
                                        enabled = !uiState.isUpdating,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(dimensionResource(R.dimen.button_height))
                                    ) {
                                        Text(stringResource(R.string.btn_proses_pesanan))
                                    }
                                }

                                if (showSellerShip) {
                                    OutlinedTextField(
                                        value = uiState.resiInput,
                                        onValueChange = viewModel::onResiInputChange,
                                        label = { Text(stringResource(R.string.label_nomor_resi)) },
                                        isError = uiState.resiErrorRes != null,
                                        supportingText = {
                                            uiState.resiErrorRes?.let { resId ->
                                                Text(text = stringResource(resId))
                                            }
                                        },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = { viewModel.shipOrder(onStatusChanged) },
                                        enabled = !uiState.isUpdating,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(dimensionResource(R.dimen.button_height))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalShipping,
                                            contentDescription = null,
                                            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                        )
                                        Spacer(modifier = Modifier.width(padSmall))
                                        Text(stringResource(R.string.btn_kirim_pesanan))
                                    }
                                }

                                if (showBuyerComplete) {
                                    Button(
                                        onClick = viewModel::requestCompleteDialog,
                                        enabled = !uiState.isUpdating,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(dimensionResource(R.dimen.button_height))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                        )
                                        Spacer(modifier = Modifier.width(padSmall))
                                        Text(stringResource(R.string.btn_konfirmasi_selesai))
                                    }
                                }

                                if (showCancelButton) {
                                    OutlinedButton(
                                        onClick = viewModel::requestCancelDialog,
                                        enabled = !uiState.isUpdating,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(dimensionResource(R.dimen.button_height))
                                    ) {
                                        Text(
                                            text = stringResource(R.string.btn_batalkan_pesanan),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Arsip E-Receipt Offline
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                        colors = CardDefaults.cardColors(
                            containerColor = if (uiState.isReceiptSaved) {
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
                            if (uiState.isReceiptSaved) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                    )
                                    Spacer(modifier = Modifier.width(padSmall))
                                    Text(
                                        text = stringResource(R.string.info_receipt_tersimpan),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Button(
                                    onClick = { onOpenReceipt(uiState.effectiveKodeStruk) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Receipt,
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                    )
                                    Spacer(modifier = Modifier.width(padSmall))
                                    Text(stringResource(R.string.btn_buka_receipt))
                                }
                                OutlinedButton(
                                    onClick = { viewModel.saveOfflineReceipt(onReceiptSaved) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(stringResource(R.string.btn_perbarui_receipt))
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.saveOfflineReceipt(onReceiptSaved) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(dimensionResource(R.dimen.button_height))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Save,
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                    )
                                    Spacer(modifier = Modifier.width(padSmall))
                                    Text(stringResource(R.string.btn_simpan_receipt))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spaceMed))
                }
            }
        }
    }

    if (uiState.showCancelDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissCancelDialog,
            title = { Text(stringResource(R.string.dialog_batal_pesanan_title)) },
            text = { Text(stringResource(R.string.dialog_batal_pesanan_msg)) },
            confirmButton = {
                Button(onClick = { viewModel.confirmCancelOrder(onStatusChanged) }) {
                    Text(stringResource(R.string.btn_ya))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissCancelDialog) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }

    if (uiState.showCompleteDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissCompleteDialog,
            title = { Text(stringResource(R.string.dialog_selesai_title)) },
            text = { Text(stringResource(R.string.dialog_selesai_msg)) },
            confirmButton = {
                Button(onClick = { viewModel.confirmCompleteOrder(onStatusChanged) }) {
                    Text(stringResource(R.string.btn_ya))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissCompleteDialog) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
private fun TransactionItemRow(
    item: TransactionItemData,
    baseUrl: String
) {
    val thumbSize = dimensionResource(R.dimen.image_size_thumb)
    val cornerSmall = dimensionResource(R.dimen.corner_radius_small)
    val imageUrl = resolveTransactionImageUrl(baseUrl, item.gambarUrl)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = item.namaProduk,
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
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.namaProduk,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${item.brand} • ${item.ukuran} • ${item.kondisi}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!item.namaSeller.isNullOrBlank()) {
                Text(
                    text = "${stringResource(R.string.label_penjual)}: ${item.namaSeller}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${item.jumlah} × ${formatDetailRupiah(item.hargaSatuan)} = ${formatDetailRupiah(item.subtotal)}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun resolveTransactionImageUrl(baseUrl: String, path: String?): String? {
    if (path.isNullOrBlank()) return null
    return if (path.startsWith("http://") || path.startsWith("https://")) {
        path
    } else {
        baseUrl.trimEnd('/') + "/" + path.trimStart('/')
    }
}

private fun formatDetailRupiah(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 0
    }
    return format.format(value)
}

private fun formatDetailDate(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd HH:mm:ss"
    )
    val output = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    for (pattern in patterns) {
        try {
            val parser = SimpleDateFormat(pattern, Locale.US).apply {
                if (pattern.endsWith("'Z'")) {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
            }
            val parsed = parser.parse(raw)
            if (parsed != null) return output.format(parsed)
        } catch (_: Exception) {
            // Lanjut ke pola tanggal berikutnya
        }
    }
    return raw
}