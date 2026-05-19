package com.example.gunabagi_app.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonaturDashboardScreen(
    onNavigateToCatalog: () -> Unit,
    onNavigateToDirectory: () -> Unit,
    onNavigateToArticles: () -> Unit,
    onNavigateToTestimonials: () -> Unit,
    onNavigateToIncomingRequests: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GunaBagi — Donatur") },
                actions = {
                    IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Logout") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Menu Donatur", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            DashboardCard(icon = Icons.Default.Inventory2, title = "Katalog Barang", desc = "Kelola barang donasimu", onClick = onNavigateToCatalog)
            DashboardCard(icon = Icons.Default.Home, title = "Direktori & Kebutuhan Panti", desc = "Lihat panti dan kebutuhannya", onClick = onNavigateToDirectory)
            DashboardCard(icon = Icons.Default.Article, title = "Pusat Informasi", desc = "Baca & tulis artikel edukasi", onClick = onNavigateToArticles)
            DashboardCard(icon = Icons.Default.RateReview, title = "Testimoni", desc = "Bagikan cerita & pengalaman", onClick = onNavigateToTestimonials)
            DashboardCard(icon = Icons.Default.Inbox, title = "Permintaan Masuk", desc = "Lihat & tanggapi permintaan dari panti", onClick = onNavigateToIncomingRequests)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantiDashboardScreen(
    onNavigateToRequests: () -> Unit,
    onNavigateToArticles: () -> Unit,
    onNavigateToTestimonials: () -> Unit,
    onNavigateToBrowseCatalog: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GunaBagi — Panti Asuhan") },
                actions = {
                    IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Logout") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Menu Panti Asuhan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            DashboardCard(icon = Icons.Default.ListAlt, title = "Kebutuhan Panti", desc = "Publikasikan barang yang dibutuhkan", onClick = onNavigateToRequests)
            DashboardCard(icon = Icons.Default.Search, title = "Jelajahi Barang", desc = "Cari barang donasi & ajukan permintaan", onClick = onNavigateToBrowseCatalog)
            DashboardCard(icon = Icons.Default.Article, title = "Pusat Informasi", desc = "Baca & tulis artikel edukasi", onClick = onNavigateToArticles)
            DashboardCard(icon = Icons.Default.RateReview, title = "Testimoni", desc = "Bagikan cerita & pengalaman", onClick = onNavigateToTestimonials)
        }
    }
}

@Composable
private fun DashboardCard(
    icon: ImageVector,
    title: String,
    desc: String,
    onClick: () -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
