package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val adSoyad: String = "",
    val unvan: String = "",
    val firma: String = "",
    val departman: String = "",
    val telefon: String = "",
    val cepTelefonu: String = "",
    val eposta: String = "",
    val webSitesi: String = "",
    val adres: String = "",
    val notlar: String = "",
    val etiketler: String = "", // Comma-separated or JSON list
    val gorselUrl: String = "",
    val aramaMetni: String = "",
    val olusturmaTarihi: Long = System.currentTimeMillis(),
    val guncellemeTarihi: Long = System.currentTimeMillis(),
    val senkronDurumu: Int = SYNC_STATUS_PENDING,
    val silindi: Boolean = false
) {
    companion object {
        const val SYNC_STATUS_PENDING = 0
        const val SYNC_STATUS_SYNCED = 1
        const val SYNC_STATUS_ERROR = 2
    }
}
