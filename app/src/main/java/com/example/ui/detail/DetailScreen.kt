package com.example.ui.detail

import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import com.example.data.local.CardEntity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onSearch: (String) -> Unit = {},
    cardId: String,
    onBack: () -> Unit,
    onEditClick: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: DetailViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DetailViewModel(context.applicationContext as android.app.Application, cardId) as T
            }
        }
    )

    val card by viewModel.card.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPhoneDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detaylar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    card?.let { cardData ->
                        IconButton(onClick = { shareCard(context, cardData) }) {
                            Icon(Icons.Default.Share, contentDescription = "Paylaş")
                        }
                    }
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Düzenle")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Sil")
                    }
                }
            )
        }
    ) { padding ->
        card?.let { cardData ->
            androidx.compose.foundation.text.selection.SelectionContainer {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(padding)
                        .padding(16.dp)
                ) {
                    if (cardData.gorselUrl.isNotBlank()) {
                    AsyncImage(
                        model = cardData.gorselUrl,
                        contentDescription = "Kartvizit",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text(text = cardData.adSoyad.ifBlank { "İsimsiz" }, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.clickable { if (cardData.adSoyad.isNotBlank()) onSearch(cardData.adSoyad) })
                if (cardData.unvan.isNotBlank()) {
                    Text(text = cardData.unvan, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { onSearch(cardData.unvan) })
                }
                if (cardData.firma.isNotBlank()) {
                    Text(text = cardData.firma, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { onSearch(cardData.firma) })
                }
                Spacer(modifier = Modifier.height(24.dp))

                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (cardData.cepTelefonu.isNotBlank() && cardData.telefon.isNotBlank()) {
                                showPhoneDialog = true
                            } else {
                                val phone = cardData.cepTelefonu.ifBlank { cardData.telefon }
                                if (phone.isNotBlank()) {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                    context.startActivity(intent)
                                }
                            }
                        },
                        enabled = cardData.telefon.isNotBlank() || cardData.cepTelefonu.isNotBlank()
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = "Ara", tint = if (cardData.telefon.isNotBlank() || cardData.cepTelefonu.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        if (cardData.cepTelefonu.isNotBlank()) Text("Cep: ${cardData.cepTelefonu}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.clickable { onSearch(cardData.cepTelefonu) })
                        if (cardData.telefon.isNotBlank()) Text("İş: ${cardData.telefon}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.clickable { onSearch(cardData.telefon) })
                        if (cardData.cepTelefonu.isBlank() && cardData.telefon.isBlank()) Text("Telefon Belirtilmemiş", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (cardData.eposta.isNotBlank()) {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${cardData.eposta}"))
                                context.startActivity(intent)
                            }
                        },
                        enabled = cardData.eposta.isNotBlank()
                    ) {
                        Icon(Icons.Default.Email, contentDescription = "E-posta", tint = if (cardData.eposta.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(cardData.eposta.ifBlank { "E-posta Belirtilmemiş" }, style = MaterialTheme.typography.bodyLarge, color = if (cardData.eposta.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { if (cardData.eposta.isNotBlank()) onSearch(cardData.eposta) })
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (cardData.adres.isNotBlank()) {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(cardData.adres)}"))
                                context.startActivity(intent)
                            }
                        },
                        enabled = cardData.adres.isNotBlank()
                    ) {
                        Icon(Icons.Default.Map, contentDescription = "Harita", tint = if (cardData.adres.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(cardData.adres.ifBlank { "Adres Belirtilmemiş" }, style = MaterialTheme.typography.bodyLarge, color = if (cardData.adres.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { if (cardData.adres.isNotBlank()) onSearch(cardData.adres) })
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    IconButton(onClick = { }, enabled = false) {
                        Icon(Icons.Default.Work, contentDescription = "Departman", tint = if (cardData.departman.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(cardData.departman.ifBlank { "Departman Belirtilmemiş" }, style = MaterialTheme.typography.bodyLarge, color = if (cardData.departman.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { if (cardData.departman.isNotBlank()) onSearch(cardData.departman) })
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (cardData.webSitesi.isNotBlank()) {
                                var url = cardData.webSitesi
                                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                                    url = "http://$url"
                                }
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }
                        },
                        enabled = cardData.webSitesi.isNotBlank()
                    ) {
                        Icon(Icons.Default.Language, contentDescription = "Web", tint = if (cardData.webSitesi.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(cardData.webSitesi.ifBlank { "Web Sitesi Belirtilmemiş" }, style = MaterialTheme.typography.bodyLarge, color = if (cardData.webSitesi.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { if (cardData.webSitesi.isNotBlank()) onSearch(cardData.webSitesi) })
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    IconButton(onClick = { }, enabled = false) {
                        Icon(Icons.Default.Notes, contentDescription = "Notlar", tint = if (cardData.notlar.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(cardData.notlar.ifBlank { "Not Belirtilmemiş" }, style = MaterialTheme.typography.bodyLarge, color = if (cardData.notlar.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { if (cardData.notlar.isNotBlank()) onSearch(cardData.notlar) })
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    IconButton(onClick = { }, enabled = false) {
                        Icon(Icons.Default.Label, contentDescription = "Etiketler", tint = if (cardData.etiketler.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(cardData.etiketler.ifBlank { "Etiket Belirtilmemiş" }, style = MaterialTheme.typography.bodyLarge, color = if (cardData.etiketler.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { if (cardData.etiketler.isNotBlank()) onSearch(cardData.etiketler) })
                }
            }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Silme Onayı") },
            text = { Text("Bu kartviziti silmek istediğinize emin misiniz?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteCard(cardId, onSuccess = onBack)
                    }
                ) {
                    Text("Sil")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("İptal")
                }
            }
        )
    }

    if (showPhoneDialog) {
        card?.let { cardData ->
            AlertDialog(
                onDismissRequest = { showPhoneDialog = false },
                title = { Text("Arama Yap") },
                text = { Text("Hangi numarayı aramak istiyorsunuz?") },
                confirmButton = {
                    Column {
                        TextButton(
                            onClick = {
                                showPhoneDialog = false
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${cardData.cepTelefonu}"))
                                context.startActivity(intent)
                            }
                        ) {
                            Text("Cep: ${cardData.cepTelefonu}")
                        }
                        TextButton(
                            onClick = {
                                showPhoneDialog = false
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${cardData.telefon}"))
                                context.startActivity(intent)
                            }
                        ) {
                            Text("İş: ${cardData.telefon}")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPhoneDialog = false }) {
                        Text("İptal")
                    }
                }
            )
        }
    }
}

fun shareCard(context: android.content.Context, card: CardEntity) {
    val shareIntent = Intent(Intent.ACTION_SEND)
    shareIntent.type = "text/plain"
    
    val text = buildString {
        if (card.adSoyad.isNotBlank()) append("Ad Soyad: ${card.adSoyad}\n")
        if (card.unvan.isNotBlank()) append("Ünvan: ${card.unvan}\n")
        if (card.firma.isNotBlank()) append("Firma: ${card.firma}\n")
        if (card.departman.isNotBlank()) append("Departman: ${card.departman}\n")
        if (card.telefon.isNotBlank()) append("Telefon: ${card.telefon}\n")
        if (card.cepTelefonu.isNotBlank()) append("Cep Telefonu: ${card.cepTelefonu}\n")
        if (card.eposta.isNotBlank()) append("E-posta: ${card.eposta}\n")
        if (card.webSitesi.isNotBlank()) append("Web: ${card.webSitesi}\n")
        if (card.adres.isNotBlank()) append("Adres: ${card.adres}\n")
    }
    
    shareIntent.putExtra(Intent.EXTRA_TEXT, text)
    
    if (card.gorselUrl.startsWith("file://")) {
        val path = card.gorselUrl.substring("file://".length)
        val file = File(path)
        if (file.exists()) {
            val uri = FileProvider.getUriForFile(
                context,
                context.packageName + ".fileprovider",
                file
            )
            shareIntent.type = "image/jpeg"
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri)
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
    
    context.startActivity(Intent.createChooser(shareIntent, "Kartvizit Paylaş"))
}
