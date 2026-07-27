package com.example.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.CardRepository
import com.example.data.local.AppDatabase
import com.example.data.local.CardEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailViewModel(application: Application, cardId: String) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = CardRepository(
        cardDao = db.cardDao(),
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    val card: StateFlow<CardEntity?> = repository.getCardById(cardId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun deleteCard(cardId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.markAsDeleted(cardId)
            onSuccess()
        }
    }
}
