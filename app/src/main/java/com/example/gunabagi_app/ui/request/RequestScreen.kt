package com.example.gunabagi_app.ui.request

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
import com.example.gunabagi_app.data.Request

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestScreen(
    viewModel: RequestViewModel,
    pantiId: String,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedRequest by remember { mutableStateOf<Request?>(null) }
    var itemNameInput by remember { mutableStateOf("") }
    var qtyInput by remember { mutableStateOf("") }
    var urgencyInput by remember { mutableStateOf("Sedang") }
    val urgencyOptions = listOf("Rendah", "Sedang", "Tinggi")

    LaunchedEffect(pantiId) {
        viewModel.loadRequests(pantiId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kebutuhan Panti Asuhan") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali") }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, "Tambah Kebutuhan")
                    }
                }
            )
        }
    ) { padding ->
        when (val s = state) {
            is RequestState.Loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is RequestState.Error -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is RequestState.Success -> {
                if (s.requests.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ListAlt, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                            Spacer(Modifier.height(8.dp))
                            Text("Belum ada kebutuhan yang dipublikasikan")
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(s.requests) { req ->
                            val urgencyColor = when (req.urgencyLevel.lowercase()) {
                                "tinggi" -> MaterialTheme.colorScheme.error
                                "sedang" -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.primary
                            }
                            Card(onClick = { selectedRequest = req }, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(req.itemName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text("Qty: ${req.quantity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Surface(color = urgencyColor.copy(alpha = 0.15f), shape = MaterialTheme.shapes.small) {
                                                Text(" ${req.urgencyLevel} ", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = urgencyColor)
                                            }
                                        }
                                    }
                                    IconButton(onClick = {
                                        viewModel.deleteRequest(req.id, pantiId)
                                        Toast.makeText(context, "Kebutuhan dihapus", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.Delete, "Hapus", tint = MaterialTheme.colorScheme.error)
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

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Tambah Kebutuhan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = itemNameInput,
                        onValueChange = { itemNameInput = it },
                        label = { Text("Nama Barang") }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = { qtyInput = it },
                        label = { Text("Jumlah") }, modifier = Modifier.fillMaxWidth()
                    )
                    // Urgency dropdown
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = urgencyInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tingkat Urgensi") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            urgencyOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        urgencyInput = option
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val qty = qtyInput.toIntOrNull() ?: 0
                    if (itemNameInput.isNotBlank() && qty > 0) {
                        viewModel.addRequest(pantiId, itemNameInput, qty, urgencyInput)
                        itemNameInput = ""; qtyInput = ""; urgencyInput = "Sedang"
                        showAddDialog = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Batal") }
            }
        )
    }

    // Detail Kebutuhan
    if (selectedRequest != null) {
        val req = selectedRequest!!
        AlertDialog(
            onDismissRequest = { selectedRequest = null },
            title = { Text(req.itemName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Jumlah: ${req.quantity}", style = MaterialTheme.typography.bodyLarge)
                    val urgColor = when (req.urgencyLevel.lowercase()) {
                        "tinggi" -> MaterialTheme.colorScheme.error
                        "sedang" -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Urgensi: ", style = MaterialTheme.typography.bodyMedium)
                        Surface(color = urgColor.copy(alpha = 0.15f), shape = MaterialTheme.shapes.small) {
                            Text(" ${req.urgencyLevel} ", color = urgColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                    }
                    if (req.createdAt != null) {
                        HorizontalDivider()
                        Text("Dibuat: ${req.createdAt.take(10)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedRequest = null }) { Text("Tutup") }
            }
        )
    }
}
