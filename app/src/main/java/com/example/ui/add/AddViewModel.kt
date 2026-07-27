package com.example.ui.add

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.CardRepository
import com.example.data.local.AppDatabase
import com.example.data.local.CardEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddViewModel(application: Application) : AndroidViewModel(application) {
    private fun formatName(name: String): String {
        val trimmed = name.trim()
        val trLocale = java.util.Locale.forLanguageTag("tr-TR")
        
        return trimmed.split(" ").filter { it.isNotBlank() }.joinToString(" ") { word ->
            word.lowercase(trLocale).replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(trLocale) else it.toString()
            }
        }
    }

    private val db = AppDatabase.getDatabase(application)
    private val repository = CardRepository(
        cardDao = db.cardDao(),
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    private val _uiState = MutableStateFlow(AddUiState())
    val uiState: StateFlow<AddUiState> = _uiState.asStateFlow()

    fun showForm() {
        _uiState.value = _uiState.value.copy(isDataExtracted = true)
    }

    fun extractInfoFromImage(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, extractedImage = bitmap)
            try {
                val response = repository.extractCardInfo(bitmap)
                if (response != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        adSoyad = formatName(response.adSoyad ?: ""),
                        unvan = response.unvan ?: "",
                        firma = response.firma ?: "",
                        departman = response.departman ?: "",
                        telefon = response.telefon ?: "",
                        cepTelefonu = response.cepTelefonu ?: "",
                        eposta = response.eposta ?: "",
                        webSitesi = response.webSitesi ?: "",
                        adres = response.adres ?: "",
                        isDataExtracted = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Bilgiler okunamadı, lütfen elle girin.",
                        isDataExtracted = true // Show form anyway
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Bir hata oluştu",
                    isDataExtracted = true
                )
            }
        }
    }

    fun updateField(field: String, value: String) {
        val currentState = _uiState.value
        _uiState.value = when (field) {
            "adSoyad" -> currentState.copy(adSoyad = value)
            "unvan" -> currentState.copy(unvan = value)
            "firma" -> currentState.copy(firma = value)
            "departman" -> currentState.copy(departman = value)
            "telefon" -> currentState.copy(telefon = value)
            "cepTelefonu" -> currentState.copy(cepTelefonu = value)
            "eposta" -> currentState.copy(eposta = value)
            "webSitesi" -> currentState.copy(webSitesi = value)
            "adres" -> currentState.copy(adres = value)
            "notlar" -> currentState.copy(notlar = value)
            "etiketler" -> currentState.copy(etiketler = value)
            else -> currentState
        }
    }

    fun saveCard(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val state = _uiState.value
            
            val newCard = CardEntity(
                adSoyad = state.adSoyad,
                unvan = state.unvan,
                firma = state.firma,
                departman = state.departman,
                telefon = state.telefon,
                cepTelefonu = state.cepTelefonu,
                eposta = state.eposta,
                webSitesi = state.webSitesi,
                adres = state.adres,
                notlar = state.notlar,
                etiketler = state.etiketler,
                aramaMetni = repository.generateSearchText(
                    state.adSoyad, state.unvan, state.firma, state.departman,
                    state.telefon, state.eposta, state.webSitesi, state.adres, state.notlar, state.etiketler
                )
            )

            // Görseli yükle
            var uploadedUrl = ""
            if (state.extractedImage != null) {
                try {
                    val file = java.io.File(getApplication<Application>().filesDir, "card_${newCard.id}.jpg")
                    val out = java.io.FileOutputStream(file)
                    state.extractedImage.compress(Bitmap.CompressFormat.JPEG, 90, out)
                    out.flush()
                    out.close()
                    uploadedUrl = "file://" + file.absolutePath
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            repository.saveCard(newCard.copy(gorselUrl = uploadedUrl))
            _uiState.value = _uiState.value.copy(isLoading = false)
            onSuccess()
        }
    }
}

data class AddUiState(
    val isLoading: Boolean = false,
    val isDataExtracted: Boolean = false,
    val errorMessage: String? = null,
    val extractedImage: Bitmap? = null,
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
    val etiketler: String = ""
)
