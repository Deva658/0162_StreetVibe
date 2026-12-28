package com.example.streetvibe.view

import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.LocalEReceipt
import com.example.streetvibe.modeldata.TransactionSummaryData
import com.example.streetvibe.viewmodel.TransactionListViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanRiwayatTransaksi(
    viewModel: TransactionListViewModel,
    onNavigateBack: () -> Unit,
    onTransactionClick: (Int) -> Unit,
    onOpenReceipt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val padMed = dimensionResource(R.dimen.padding_medium)
    val spaceTiny = dimensionResource(R.dimen.spacing_tiny)
    val spaceSmall = dimensionResource(R.dimen.spacing_small)
    val spaceMed = dimensionResource(R.dimen.spacing_medium)

    LaunchedEffect(uiState.snackbarMessageRes) {
        val resId = uiState.snackbarMessageRes ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(context.getString(resId))
        viewModel.clearSnackbar()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_riwayat_transaksi),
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
                    IconButton(onClick = viewModel::refreshAll) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.retry)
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
            PrimaryTabRow(selectedTabIndex = uiState.selectedTab) {
                Tab(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.onTabSelect(0) },
                    text = { Text(stringResource(R.string.tab_pesanan)) }
                )
                Tab(
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.onTabSelect(1) },
                    text = { Text(stringResource(R.string.tab_arsip_receipt)) }
                )
            }

            if (uiState.selectedTab == 0) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchChange,
                    placeholder = { Text(stringResource(R.string.hint_cari_pesanan)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = padMed)
                )

                // Chip Filter Status
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = padMed, vertical = spaceSmall),
                    horizontalArrangement = Arrangement.spacedBy(spaceSmall)
                ) {
                    FilterChip(
                        selected = uiState.selectedStatusFilter == null,
                        onClick = { viewModel.onStatusFilterChange(null) },
                        label = { Text(stringResource(R.string.chip_semua)) }
                    )
                    TransactionListViewModel.STATUS_FILTERS.forEach { status ->
                        FilterChip(
                            selected = uiState.selectedStatusFilter == status,
                            onClick = { viewModel.onStatusFilterChange(status) },
                            label = { Text(status) }
                        )
                    }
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
                            Button(onClick = { viewModel.loadTransactions() }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }

                    uiState.displayedTransactions.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padMed),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.empty_transactions),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(padMed),
                            verticalArrangement = Arrangement.spacedBy(spaceMed),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(uiState.displayedTransactions, key = { it.idTransaksi }) { tx ->
                                Column {
                                    TransactionSummaryCard(
                                        tx = tx,
                                        onClick = { onTransactionClick(tx.idTransaksi) }
                                    )
                                    if (tx.statusTransaksi.equals("Dibatalkan", ignoreCase = true)) {
                                        TextButton(onClick = { viewModel.requestDeleteOrder(tx.idTransaksi) }) {
                                            Text(stringResource(R.string.btn_hapus_pesanan))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Tab Arsip E-Receipt Offline (selalu terbaca meski tanpa internet)
                if (uiState.localReceipts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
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
                                text = stringResource(R.string.empty_receipts),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(padMed),
                        verticalArrangement = Arrangement.spacedBy(spaceMed),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            OutlinedTextField(
                                value = uiState.receiptQuery,
                                onValueChange = viewModel::onReceiptQueryChange,
                                placeholder = { Text(stringResource(R.string.hint_cari_receipt)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        items(uiState.displayedReceipts, key = { it.kodeStruk }) { receipt ->
                            LocalReceiptArchiveCard(
                                receipt = receipt,
                                onOpenClick = { onOpenReceipt(receipt.kodeStruk) },
                                onDeleteClick = { viewModel.requestDeleteReceipt(receipt) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.orderPendingDelete != null) {
        AlertDialog(
            onDismissRequest = { viewModel.requestDeleteOrder(null) },
            title = { Text(stringResource(R.string.btn_hapus_pesanan)) },
            text = { Text(stringResource(R.string.dialog_hapus_pesanan_msg)) },
            confirmButton = {
                Button(onClick = viewModel::confirmDeleteOrder) { Text(stringResource(R.string.btn_ya)) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.requestDeleteOrder(null) }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }

    if (uiState.receiptPendingDelete != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            title = { Text(stringResource(R.string.dialog_hapus_receipt_title)) },
            text = { Text(stringResource(R.string.dialog_hapus_receipt_msg)) },
            confirmButton = {
                Button(onClick = viewModel::confirmDeleteReceipt) {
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
private fun TransactionSummaryCard(
    tx: TransactionSummaryData,
    onClick: () -> Unit
) {
    val padMed = dimensionResource(R.dimen.padding_medium)
    val padSmall = dimensionResource(R.dimen.padding_small)
    val spaceTiny = dimensionResource(R.dimen.spacing_tiny)
    val spaceSmall = dimensionResource(R.dimen.spacing_small)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padMed),
            verticalArrangement = Arrangement.spacedBy(spaceTiny)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tx.kodeStruk ?: "#TX-${tx.idTransaksi}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(spaceSmall))
                TxStatusBadge(status = tx.statusTransaksi)
            }
            Text(
                text = formatTxDate(tx.tanggalTransaksi),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!tx.kurir.isNullOrBlank()) {
                val resiPart = tx.nomorResi?.takeIf { it.isNotBlank() }?.let { " • Resi: $it" }.orEmpty()
                Text(
                    text = "${tx.kurir} • ${tx.metodePembayaran}$resiPart",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(spaceTiny))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_total_harga),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatTxRupiah(tx.totalHarga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun LocalReceiptArchiveCard(
    receipt: LocalEReceipt,
    onOpenClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val padMed = dimensionResource(R.dimen.padding_medium)
    val spaceTiny = dimensionResource(R.dimen.spacing_tiny)
    val spaceSmall = dimensionResource(R.dimen.spacing_small)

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
            verticalArrangement = Arrangement.spacedBy(spaceTiny)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                    )
                    Spacer(modifier = Modifier.width(spaceSmall))
                    Text(
                        text = receipt.kodeStruk,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TxStatusBadge(status = receipt.statusTransaksi)
            }
            Text(
                text = "${receipt.namaBuyer} • ${receipt.items.size} item",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatTxRupiah(receipt.totalHarga),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(spaceTiny))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spaceSmall)
            ) {
                OutlinedButton(
                    onClick = onOpenClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.btn_buka_receipt))
                }
                IconButton(onClick = onDeleteClick) {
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

@Composable
private fun TxStatusBadge(status: String) {
    val lower = status.lowercase()
    val containerColor = when {
        lower == "selesai" -> MaterialTheme.colorScheme.primaryContainer
        lower == "dibatalkan" -> MaterialTheme.colorScheme.errorContainer
        lower == "dikirim" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = when {
        lower == "selesai" -> MaterialTheme.colorScheme.onPrimaryContainer
        lower == "dibatalkan" -> MaterialTheme.colorScheme.onErrorContainer
        lower == "dikirim" -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(dimensionResource(R.dimen.badge_corner))
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_small),
                vertical = dimensionResource(R.dimen.spacing_tiny) / 2
            )
        )
    }
}

private fun formatTxRupiah(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 0
    }
    return format.format(value)
}

private fun formatTxDate(raw: String?): String {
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