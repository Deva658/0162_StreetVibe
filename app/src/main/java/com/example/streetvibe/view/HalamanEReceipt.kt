package com.example.streetvibe.view

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.streetvibe.R
import com.example.streetvibe.viewmodel.EReceiptViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEReceipt(
    viewModel: EReceiptViewModel,
    onNavigateBack: () -> Unit,
    onReceiptDeleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState
    val receipt = uiState.receipt

    val padMed = dimensionResource(R.dimen.padding_medium)
    val padLarge = dimensionResource(R.dimen.padding_large)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val spaceTiny = dimensionResource(R.dimen.spacing_tiny)
    val spaceSmall = dimensionResource(R.dimen.spacing_small)
    val spaceMed = dimensionResource(R.dimen.spacing_medium)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (receipt != null) {
                Column(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding()
                        .padding(dimensionResource(R.dimen.padding_medium))
                ) {
                    OutlinedTextField(
                        value = uiState.catatanInput,
                        onValueChange = viewModel::onCatatanChange,
                        label = { Text(stringResource(R.string.label_catatan)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(onClick = viewModel::saveCatatan) {
                        Text(stringResource(if (uiState.catatanTersimpan) R.string.msg_catatan_tersimpan else R.string.btn_simpan_catatan))
                    }
                }
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_e_receipt),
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
                    if (receipt != null) {
                        IconButton(onClick = viewModel::requestDelete) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.btn_hapus),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (receipt == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(padMed),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_large))
                    )
                    Spacer(modifier = Modifier.height(spaceSmall))
                    Text(
                        text = stringResource(R.string.msg_receipt_not_found),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(padMed),
                verticalArrangement = Arrangement.spacedBy(spaceMed)
            ) {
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
                            .padding(padLarge),
                        verticalArrangement = Arrangement.spacedBy(spaceSmall)
                    ) {
                        // Header Struk
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.app_name).uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = stringResource(R.string.tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(spaceSmall))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.badge_corner))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = padSmall, vertical = spaceTiny)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                    )
                                    Spacer(modifier = Modifier.width(spaceTiny))
                                    Text(
                                        text = stringResource(R.string.info_receipt_tersimpan),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))

                        // Metadata Struk
                        ReceiptRow(stringResource(R.string.label_kode_struk), receipt.kodeStruk)
                        ReceiptRow(stringResource(R.string.label_id_transaksi), "#${receipt.idTransaksi}")
                        ReceiptRow(
                            stringResource(R.string.label_waktu_cetak),
                            formatReceiptDate(receipt.waktuCetak)
                        )
                        ReceiptRow(
                            stringResource(R.string.label_tanggal_transaksi),
                            formatReceiptDate(receipt.tanggalTransaksi)
                        )
                        ReceiptRow(
                            stringResource(R.string.label_status_pesanan),
                            receipt.statusTransaksi
                        )

                        HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))

                        // Pembeli & Pengiriman
                        ReceiptRow(stringResource(R.string.label_pembeli), receipt.namaBuyer)
                        ReceiptRow(stringResource(R.string.label_alamat), receipt.alamatPengiriman)
                        ReceiptRow(stringResource(R.string.label_kurir), receipt.kurir)
                        receipt.nomorResi?.takeIf { it.isNotBlank() }?.let { resi ->
                            ReceiptRow(stringResource(R.string.label_nomor_resi), resi)
                        }
                        ReceiptRow(
                            stringResource(R.string.label_metode_pembayaran),
                            receipt.metodePembayaran
                        )

                        HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))

                        // Daftar Barang
                        Text(
                            text = stringResource(R.string.label_daftar_item),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        receipt.items.forEach { item ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(spaceTiny / 2)
                            ) {
                                Text(
                                    text = item.namaProduk,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${item.brand} • ${item.kategori} • ${item.ukuran} • ${item.kondisi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${item.jumlah} × ${formatReceiptRupiah(item.hargaSatuan)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = formatReceiptRupiah(item.subtotal),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))

                        // Total Harga
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.label_total_harga),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatReceiptRupiah(receipt.totalHarga),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(spaceTiny))
                        Text(
                            text = "${stringResource(R.string.label_waktu_tersimpan)}: ${formatSavedMillis(receipt.savedAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            title = { Text(stringResource(R.string.dialog_hapus_receipt_title)) },
            text = { Text(stringResource(R.string.dialog_hapus_receipt_msg)) },
            confirmButton = {
                Button(onClick = { viewModel.confirmDelete(onReceiptDeleted) }) {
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
private fun ReceiptRow(label: String, value: String) {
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
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f)
        )
    }
}

private fun formatReceiptRupiah(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 0
    }
    return format.format(value)
}

private fun formatSavedMillis(millis: Long): String {
    val output = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return output.format(Date(millis))
}

private fun formatReceiptDate(raw: String?): String {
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