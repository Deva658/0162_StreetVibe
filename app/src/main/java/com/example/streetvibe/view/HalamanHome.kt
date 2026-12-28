package com.example.streetvibe.view

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.ui.theme.AcidLime
import com.example.streetvibe.ui.theme.EmeraldBg
import com.example.streetvibe.ui.theme.EmeraldText
import com.example.streetvibe.ui.theme.GraphiteElevated
import com.example.streetvibe.ui.theme.GraphiteSurface
import com.example.streetvibe.ui.theme.HairlineBorder
import com.example.streetvibe.ui.theme.MutedGray
import com.example.streetvibe.ui.theme.ObsidianBg
import com.example.streetvibe.ui.theme.OnAcidLime
import com.example.streetvibe.ui.theme.PureWhite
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
        containerColor = ObsidianBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header StreetVibe Archive
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = padMed, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .offset(y = (-4).dp)
                                .clip(CircleShape)
                                .background(AcidLime)
                        )
                    }
                    Text(
                        text = stringResource(R.string.home_subtitle_archive),
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray,
                        letterSpacing = 1.5.sp,
                        fontSize = 10.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onNavigateToSeller != null && uiState.user?.role == "seller") {
                        CircleHeaderIcon(
                            icon = Icons.Default.Storefront,
                            contentDescription = stringResource(R.string.title_etalase_seller),
                            onClick = onNavigateToSeller,
                            tint = AcidLime
                        )
                    }
                    if (onNavigateToTransactions != null) {
                        CircleHeaderIcon(
                            icon = Icons.Default.ReceiptLong,
                            contentDescription = stringResource(R.string.title_riwayat_transaksi),
                            onClick = onNavigateToTransactions
                        )
                    }
                    if (onNavigateToProfile != null) {
                        CircleHeaderIcon(
                            icon = Icons.Default.Person,
                            contentDescription = stringResource(R.string.title_profil),
                            onClick = onNavigateToProfile
                        )
                    }
                    CircleHeaderIcon(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.cd_logout),
                        onClick = viewModel::requestLogout
                    )
                }
            }

            // Baris Search + Tombol Filter Acid-Lime
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = padMed),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.hint_search_produk),
                            color = MutedGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MutedGray
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = viewModel::onClearSearch) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                    tint = MutedGray
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = GraphiteSurface,
                        unfocusedContainerColor = GraphiteSurface,
                        focusedBorderColor = AcidLime,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = AcidLime
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { viewModel.onSearchSubmit() }),
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    onClick = viewModel::openFilterSheet,
                    shape = RoundedCornerShape(14.dp),
                    color = AcidLime,
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val count = uiState.appliedFilter.activeCount
                        if (count > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = ObsidianBg,
                                        contentColor = AcidLime
                                    ) {
                                        Text(count.toString())
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = stringResource(R.string.btn_filter),
                                    tint = OnAcidLime
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = stringResource(R.string.btn_filter),
                                tint = OnAcidLime
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Chip Kategori Kapsul
            LazyRow(
                contentPadding = PaddingValues(horizontal = padMed),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CategoryPillChip(
                        label = stringResource(R.string.chip_semua),
                        selected = uiState.selectedCategoryId == null,
                        onClick = { viewModel.onSelectCategory(null) }
                    )
                }
                items(uiState.categories, key = { it.idKategori }) { category ->
                    CategoryPillChip(
                        label = category.namaKategori,
                        selected = uiState.selectedCategoryId == category.idKategori,
                        onClick = { viewModel.onSelectCategory(category.idKategori) }
                    )
                }
            }

            // Ringkasan Filter Aktif
            if (uiState.appliedFilter.activeCount > 0) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = padMed, vertical = 6.dp),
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

            Spacer(modifier = Modifier.height(6.dp))

            // Area Konten Produk
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AcidLime)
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
                        Button(
                            onClick = viewModel::loadProducts,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AcidLime,
                                contentColor = OnAcidLime
                            )
                        ) {
                            Text(stringResource(R.string.btn_coba_lagi), fontWeight = FontWeight.Bold)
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
                            color = MutedGray
                        )
                        if (
                            uiState.appliedFilter.activeCount > 0 ||
                            uiState.searchQuery.isNotBlank() ||
                            uiState.selectedCategoryId != null
                        ) {
                            Spacer(modifier = Modifier.height(spaceSmall))
                            TextButton(onClick = viewModel::resetFilters) {
                                Text(stringResource(R.string.btn_reset), color = AcidLime)
                            }
                        }
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(
                            start = padMed,
                            end = padMed,
                            top = 10.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Judul Section
                        item(span = { GridItemSpan(2) }) {
                            Text(
                                text = stringResource(R.string.home_section_latest),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                            )
                        }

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
            sheetState = sheetState,
            containerColor = GraphiteSurface,
            contentColor = PureWhite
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
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(spaceMed))

                Text(
                    text = stringResource(R.string.label_kondisi),
                    style = MaterialTheme.typography.labelLarge,
                    color = MutedGray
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
                            label = { Text(opsi) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcidLime,
                                selectedLabelColor = OnAcidLime,
                                containerColor = GraphiteElevated,
                                labelColor = PureWhite
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spaceMed))

                Text(
                    text = stringResource(R.string.label_ukuran),
                    style = MaterialTheme.typography.labelLarge,
                    color = MutedGray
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
                            label = { Text(size) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcidLime,
                                selectedLabelColor = OnAcidLime,
                                containerColor = GraphiteElevated,
                                labelColor = PureWhite
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(spaceSmall))
                OutlinedTextField(
                    value = uiState.draftFilter.ukuran ?: "",
                    onValueChange = { viewModel.onDraftUkuranChange(it.ifBlank { null }) },
                    placeholder = { Text(stringResource(R.string.hint_ukuran_custom)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(spaceMed))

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
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = uiState.draftFilter.maxHarga,
                        onValueChange = viewModel::onDraftMaxHargaChange,
                        label = { Text(stringResource(R.string.label_harga_max)) },
                        isError = uiState.filterErrorRes != null,
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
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
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.btn_reset), color = PureWhite)
                    }
                    Button(
                        onClick = viewModel::applyFilter,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AcidLime,
                            contentColor = OnAcidLime
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.btn_terapkan), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Pop-up Konfirmasi Logout
    if (uiState.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissLogoutDialog,
            containerColor = GraphiteSurface,
            titleContentColor = PureWhite,
            textContentColor = MutedGray,
            title = { Text(stringResource(R.string.dialog_logout_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.dialog_logout_msg)) },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmLogout(onLogoutSuccess) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AcidLime,
                        contentColor = OnAcidLime
                    )
                ) {
                    Text(stringResource(R.string.btn_ya), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissLogoutDialog) {
                    Text(stringResource(R.string.btn_batal), color = MutedGray)
                }
            }
        )
    }
}

@Composable
private fun CircleHeaderIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = PureWhite
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = GraphiteSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun CategoryPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) AcidLime else Color.Transparent,
        border = if (selected) null else BorderStroke(1.dp, HairlineBorder)
    ) {
        Text(
            text = label,
            color = if (selected) OnAcidLime else PureWhite,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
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
    val isPrimeCondition = product.kondisi.equals("Like New", ignoreCase = true) ||
            product.kondisi.equals("Very Good", ignoreCase = true)
    val badgeBg = if (isPrimeCondition) EmeraldBg.copy(alpha = 0.92f) else GraphiteElevated.copy(alpha = 0.92f)
    val badgeText = if (isPrimeCondition) EmeraldText else MutedGray

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GraphiteSurface),
        border = BorderStroke(1.dp, HairlineBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GraphiteElevated)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = MutedGray,
                        modifier = Modifier.size(36.dp)
                    )
                }

                if (imageUrl != null) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = product.namaProduk,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Badge Kondisi di pojok kiri atas foto
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                ) {
                    Text(
                        text = product.kondisi,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeText,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)) {
                val kategoriLabel = product.namaKategori
                if (!kategoriLabel.isNullOrBlank()) {
                    Text(
                        text = kategoriLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = AcidLime,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = product.namaProduk,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${product.brand} • ${product.ukuran}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatRupiah(product.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureWhite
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