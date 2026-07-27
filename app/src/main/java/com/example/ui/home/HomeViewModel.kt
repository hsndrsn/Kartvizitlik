package com.example.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.CardRepository
import com.example.data.local.AppDatabase
import com.example.data.local.CardEntity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = CardRepository(
        cardDao = db.cardDao(),
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val cards: StateFlow<List<CardEntity>> = combine(_searchQuery, repository.allCards) { query, allCards ->
        val trimmedQuery = query.trim()
        if (trimmedQuery.isBlank()) {
            allCards
        } else {
            val normalizedQuery = trimmedQuery.lowercase(java.util.Locale.forLanguageTag("tr-TR"))
                .replace("ı", "i")
                .replace("ö", "o")
                .replace("ü", "u")
                .replace("ş", "s")
                .replace("ğ", "g")
                .replace("ç", "c")
            allCards.filter { it.aramaMetni.contains(normalizedQuery) || it.adSoyad.contains(trimmedQuery, ignoreCase = true) || it.firma.contains(trimmedQuery, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    init {
        viewModelScope.launch {
            repository.syncFromFirestore()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.clearLocalData()
            FirebaseAuth.getInstance().signOut()
            onComplete()
        }
    }
}
