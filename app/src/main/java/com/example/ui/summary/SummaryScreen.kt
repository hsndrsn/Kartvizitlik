package com.example.ui.summary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CardEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import androidx.compose.ui.platform.LocalContext

class SummaryViewModel(application: android.app.Application) : androidx.lifecycle.AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    val cards: StateFlow<List<CardEntity>> = db.cardDao().getAllCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: SummaryViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SummaryViewModel(context.applicationContext as android.app.Application) as T
            }
        }
    )
    val cards by viewModel.cards.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Özetler") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SummaryCard(title = "Toplam Kartvizit", value = cards.size.toString())

            val topCompanies = cards.map { it.firma.trim() }.filter { it.isNotBlank() }
                .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(5)
            
            val topPositions = cards.map { it.unvan.trim() }.filter { it.isNotBlank() }
                .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(5)

            // Extract city conceptually (last part of address after comma, or just show top addresses if none)
            // A simple approach: split address by comma or newline, take last part.
            val topCities = cards.map { card ->
                val parts = card.adres.split(",", "/", "\n", "-").map { it.trim() }.filter { it.isNotBlank() }
                if (parts.size >= 2) {
                    val city = parts.last()
                    val district = parts[parts.size - 2]
                    // Clean up words and combine
                    val cityClean = city.split(" ").last()
                    val districtClean = district.split(" ").last()
                    "$cityClean / $districtClean"
                } else {
                    parts.lastOrNull()?.split(" ")?.lastOrNull() ?: ""
                }
            }.filter { it.isNotBlank() }
                .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(5)

            if (topCompanies.isNotEmpty()) {
                SummaryListCard("En Çok Eklenen Şirketler", topCompanies)
            }
            if (topPositions.isNotEmpty()) {
                SummaryListCard("En Çok Eklenen Pozisyonlar", topPositions)
            }
            if (topCities.isNotEmpty()) {
                SummaryListCard("En Çok Eklenen Şehirler/Bölgeler", topCities)
            }
        }
    }
}

@Composable
fun SummaryCard(title: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun SummaryListCard(title: String, items: List<Map.Entry<String, Int>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            items.forEach { (name, count) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(text = count.toString(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
