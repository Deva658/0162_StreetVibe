package com.example.streetvibe.uicontroller.route

import com.example.streetvibe.R

object DestinasiDetailProduk : DestinasiNavigasi {
    override val route = "detail_produk"
    override val titleRes = R.string.title_detail_produk
    const val itemIdArg = "idProduk"
    val routeWithArgs = "$route/{$itemIdArg}"
}