package com.example.gunabagi_app.ui.directory

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectoryScreen(
    viewModel: DirectoryViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.loadOrphanages() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Direktori & Kebutuhan Panti") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali") }
                }
            )
        }
    ) { padding ->
        when (val s = state) {
            is DirectoryState.Loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is DirectoryState.Error -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is DirectoryState.Success -> {
                if (s.list.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.SearchOff, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                            Spacer(Modifier.height(8.dp))
                            Text("Belum ada panti asuhan terdaftar")
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(s.list) { orphanage ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Icon(Icons.Default.Home, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(orphanage.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                            Text(orphanage.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    if (orphanage.phoneNumber != null) {
                                        Spacer(Modifier.height(4.dp))
                                        Text("📞 ${orphanage.phoneNumber}", style = MaterialTheme.typography.bodySmall)
                                    }

                                    // Tampilkan kebutuhan panti ini
                                    if (orphanage.requests.isNotEmpty()) {
                                        Spacer(Modifier.height(12.dp))
                                        HorizontalDivider()
                                        Spacer(Modifier.height(8.dp))
                                        Text("🛒 Kebutuhan:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.height(4.dp))
                                        orphanage.requests.forEach { req ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                shape = MaterialTheme.shapes.small,
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("• ${req.itemName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                                    Text("x${req.quantity}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                                    val urgColor = when (req.urgencyLevel.lowercase()) {
                                                        "tinggi" -> MaterialTheme.colorScheme.error
                                                        "sedang" -> MaterialTheme.colorScheme.tertiary
                                                        else -> MaterialTheme.colorScheme.primary
                                                    }
                                                    Surface(color = urgColor.copy(alpha = 0.15f), shape = MaterialTheme.shapes.extraSmall) {
                                                        Text(" ${req.urgencyLevel} ", style = MaterialTheme.typography.labelSmall, color = urgColor, modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp))
                                                    }
                                                    Spacer(Modifier.width(8.dp))
                                                    FilledTonalButton(
                                                        onClick = {
                                                            viewModel.donateRequest(req.id)
                                                            Toast.makeText(context, "Donasi dikirim! Permintaan akan dihapus", Toast.LENGTH_SHORT).show()
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                    ) {
                                                        Icon(Icons.Default.Favorite, null, Modifier.size(14.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("Kirim Donasi", style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(Modifier.height(8.dp))
                                        Text("(Belum ada kebutuhan yang dipublikasikan)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> {}
        }
    }
}
