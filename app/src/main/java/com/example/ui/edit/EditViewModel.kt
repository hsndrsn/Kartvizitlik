package com.example.ui.edit

import android.app.Application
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

class EditViewModel(application: Application, private val cardId: String) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = CardRepository(
        cardDao = db.cardDao(),
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()
    
    private var originalCard: CardEntity? = null

    init {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val card = db.cardDao().getCardByIdNow(cardId)
            if (card != null) {
                originalCard = card
                _uiState.value = EditUiState(
                    isLoading = false,
                    adSoyad = card.adSoyad,
                    unvan = card.unvan,
                    firma = card.firma,
                    departman = card.departman,
                    telefon = card.telefon,
                    cepTelefonu = card.cepTelefonu,
                    eposta = card.eposta,
                    webSitesi = card.webSitesi,
                    adres = card.adres,
                    notlar = card.notlar,
                    etiketler = card.etiketler,
                    gorselUrl = card.gorselUrl
                )
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Kart bulunamadı")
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
            _uiState.value = _uiState.value.copy(isSaving = true)
            val state = _uiState.value
            
            val updatedCard = originalCard?.copy(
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
                guncellemeTarihi = System.currentTimeMillis(),
                aramaMetni = repository.generateSearchText(
                    state.adSoyad, state.unvan, state.firma, state.departman,
                    state.telefon, state.eposta, state.webSitesi, state.adres, state.notlar, state.etiketler
                )
            )

            if (updatedCard != null) {
                repository.saveCard(updatedCard)
            }
            
            _uiState.value = _uiState.value.copy(isSaving = false)
            onSuccess()
        }
    }
}

data class EditUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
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
    val etiketler: String = "",
    val gorselUrl: String = ""
)
