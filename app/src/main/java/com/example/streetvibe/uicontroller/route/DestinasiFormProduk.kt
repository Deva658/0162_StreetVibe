package com.example.streetvibe.uicontroller.route

import com.example.streetvibe.R

object DestinasiFormProduk : DestinasiNavigasi {
    override val route: String = "form_produk"
    override val titleRes: Int = R.string.title_tambah_produk
    const val itemIdArg: String = "idProduk"
    val routeWithArgs: String = "$route/{$itemIdArg}"
}