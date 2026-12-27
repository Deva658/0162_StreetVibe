package com.example.streetvibe.uicontroller.route

import com.example.streetvibe.R

object DestinasiCheckout : DestinasiNavigasi {
    override val route: String = "checkout"
    override val titleRes: Int = R.string.title_checkout
    const val itemIdArg: String = "idProduk"
    val routeWithArgs: String = "$route/{$itemIdArg}"
}