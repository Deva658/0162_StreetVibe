package com.example.streetvibe.uicontroller.route

import com.example.streetvibe.R

object DestinasiDetailTransaksi : DestinasiNavigasi {
    override val route: String = "detail_transaksi"
    override val titleRes: Int = R.string.title_detail_transaksi
    const val itemIdArg: String = "idTransaksi"
    val routeWithArgs: String = "$route/{$itemIdArg}"
}