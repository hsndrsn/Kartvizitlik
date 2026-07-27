package com.example.data.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CardExtractionResponse(
    val adSoyad: String? = "",
    val unvan: String? = "",
    val firma: String? = "",
    val departman: String? = "",
    val telefon: String? = "",
    val cepTelefonu: String? = "",
    val eposta: String? = "",
    val webSitesi: String? = "",
    val adres: String? = ""
)
