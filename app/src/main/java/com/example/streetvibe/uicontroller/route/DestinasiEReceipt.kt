package com.example.streetvibe.uicontroller.route

import com.example.streetvibe.R

object DestinasiEReceipt : DestinasiNavigasi {
    override val route: String = "e_receipt"
    override val titleRes: Int = R.string.title_e_receipt
    const val kodeStrukArg: String = "kodeStruk"
    val routeWithArgs: String = "$route/{$kodeStrukArg}"
}