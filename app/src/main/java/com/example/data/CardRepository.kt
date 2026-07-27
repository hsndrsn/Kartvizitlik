package com.example.data

import android.graphics.Bitmap
import android.util.Base64
import com.example.data.local.CardDao
import com.example.data.local.CardEntity
import com.example.data.remote.CardExtractionResponse
import com.example.data.remote.Content
import com.example.data.remote.GenerateContentRequest
import com.example.data.remote.GenerationConfig
import com.example.data.remote.InlineData
import com.example.data.remote.Part
import com.example.data.remote.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale

class CardRepository(
    private val cardDao: CardDao,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance(),
    private val apiKey: String
) {
    val allCards: Flow<List<CardEntity>> = cardDao.getAllCards()

    fun searchCards(query: String): Flow<List<CardEntity>> {
        val normalizedQuery = query.lowercase(Locale.forLanguageTag("tr-TR"))
            .replace("ı", "i")
            .replace("ö", "o")
            .replace("ü", "u")
            .replace("ş", "s")
            .replace("ğ", "g")
            .replace("ç", "c")
        return cardDao.searchCards(normalizedQuery)
    }
    
    fun getCardById(id: String) = cardDao.getCardById(id)

    suspend fun saveCard(card: CardEntity) {
        val uid = auth.currentUser?.uid
        val localCard = card.copy(senkronDurumu = CardEntity.SYNC_STATUS_SYNCED)
        
        try {
            cardDao.insertCard(localCard)
            
            if (uid != null) {
                // Sonra Firestore'a gönder
                val docRef = firestore.collection("users").document(uid).collection("kartvizitler").document(card.id)
                docRef.set(localCard).await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Hata durumunda bile yerelde başarılı görünecek
        }
    }

    suspend fun uploadImageAndGetUrl(id: String, bitmap: Bitmap): String? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
            val data = baos.toByteArray()
            
            val storageRef = storage.reference.child("users/$uid/kartvizitler/$id.jpg")
            val uploadTask = storageRef.putBytes(data).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            downloadUrl
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun markAsDeleted(id: String) {
        val uid = auth.currentUser?.uid
        cardDao.markAsDeleted(id)
        
        if (uid != null) {
            try {
                firestore.collection("users").document(uid).collection("kartvizitler").document(id)
                    .update("silindi", true).await()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    suspend fun clearLocalData() {
        cardDao.clearAll()
    }

    suspend fun syncFromFirestore() {
        val uid = auth.currentUser?.uid ?: return
        try {
            val snapshot = firestore.collection("users").document(uid).collection("kartvizitler").get().await()
            for (document in snapshot.documents) {
                try {
                    val card = document.toObject(CardEntity::class.java)
                    if (card != null && !card.silindi) {
                        cardDao.insertCard(card)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    suspend fun extractCardInfo(bitmap: Bitmap): CardExtractionResponse? = withContext(Dispatchers.IO) {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            throw Exception("Gemini API Anahtarı eksik. Lütfen AI Studio Secrets panelinden GEMINI_API_KEY ekleyin.")
        }
        
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        val base64Image = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

        val prompt = "Bu bir kartvizit görselidir. Görseldeki bilgileri çıkar ve yalnızca aşağıdaki şemaya uygun geçerli bir JSON nesnesi döndür. Başka hiçbir metin ekleme. Bulamadığın alanları boş string olarak bırak. Türkçe karakterleri koru. { \"adSoyad\": \"\", \"unvan\": \"\", \"firma\": \"\", \"departman\": \"\", \"telefon\": \"\", \"cepTelefonu\": \"\", \"eposta\": \"\", \"webSitesi\": \"\", \"adres\": \"\" }"

        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image))
                    )
                )
            ),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json"
            )
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            
            if (responseText != null) {
                val cleanText = responseText.replace("```json", "").replace("```", "").trim()
                val moshi = Moshi.Builder().build()
                val adapter = moshi.adapter(CardExtractionResponse::class.java)
                return@withContext adapter.fromJson(cleanText)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            if (e is retrofit2.HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                throw Exception("API Hatası: ${e.code()} - $errorBody")
            }
            throw Exception("Veri çıkarılırken hata oluştu: ${e.message}")
        }
        return@withContext null
    }

    fun generateSearchText(
        adSoyad: String, unvan: String, firma: String, departman: String,
        telefon: String, eposta: String, web: String, adres: String, notlar: String, etiketler: String
    ): String {
        val raw = "$adSoyad $unvan $firma $departman $telefon $eposta $web $adres $notlar $etiketler"
        return raw.lowercase(Locale.forLanguageTag("tr-TR"))
            .replace("ı", "i")
            .replace("ö", "o")
            .replace("ü", "u")
            .replace("ş", "s")
            .replace("ğ", "g")
            .replace("ç", "c")
    }
}
