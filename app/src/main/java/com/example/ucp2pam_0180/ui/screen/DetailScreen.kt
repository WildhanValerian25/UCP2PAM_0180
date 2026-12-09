package com.example.ucp2pam_0180.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0180.data.model.Hewan
import com.example.ucp2pam_0180.ui.components.ConfirmDialog
import com.example.ucp2pam_0180.ui.components.ErrorView
import com.example.ucp2pam_0180.ui.components.LoadingView
import com.example.ucp2pam_0180.ui.components.StatusBadge
import com.example.ucp2pam_0180.utils.formatRupiah
import com.example.ucp2pam_0180.utils.formatTanggal
import com.example.ucp2pam_0180.utils.hitungUmur
import com.example.ucp2pam_0180.viewmodel.DetailUiState
import com.example.ucp2pam_0180.viewmodel.DetailViewModel
import com.example.ucp2pam_0180.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onDeleted: () -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Muat ulang setiap halaman tampil (misal setelah kembali dari Edit)
    LaunchedEffect(Unit) { viewModel.loadHewan() }

    LaunchedEffect(viewModel.sessionExpired) {
        if (viewModel.sessionExpired) onSessionExpired()
    }

    LaunchedEffect(viewModel.deleteSuccess) {
        viewModel.deleteSuccess?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onDeleted()
        }
    }

    LaunchedEffect(viewModel.deleteError) {
        viewModel.deleteError?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearDeleteError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (viewModel.uiState is DetailUiState.Success) {
                        IconButton(onClick = { onEditClick(viewModel.hewanId) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { showDeleteDialog = true }, enabled = !viewModel.isDeleting) {
                            Icon(Icons.Filled.Delete, contentDescription = "Hapus")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = viewModel.uiState) {
                is DetailUiState.Loading -> LoadingView()
                is DetailUiState.Error -> ErrorView(message = state.message, onRetry = viewModel::loadHewan)
                is DetailUiState.Success -> DetailContent(
                    hewan = state.hewan,
                    onEditClick = { onEditClick(state.hewan.id) },
                    onDeleteClick = { showDeleteDialog = true },
                    isDeleting = viewModel.isDeleting
                )
            }
        }
    }

    if (showDeleteDialog) {
        val nama = (viewModel.uiState as? DetailUiState.Success)?.hewan?.nama.orEmpty()
        ConfirmDialog(
            title = "Hapus Data",
            message = "Yakin ingin menghapus \"$nama\"? Data yang dihapus tidak dapat dikembalikan.",
            confirmText = "Hapus",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteHewan()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun DetailContent(
    hewan: Hewan,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    isDeleting: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isDeleting) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(status = hewan.status)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                BarisDetail(label = "ID", value = "#${hewan.id}")
                HorizontalDivider()
                BarisDetail(label = "Jenis", value = hewan.jenis)
                HorizontalDivider()
                BarisDetail(label = "Tanggal Lahir", value = formatTanggal(hewan.tanggalLahir))
                HorizontalDivider()
                BarisDetail(label = "Umur", value = hitungUmur(hewan.tanggalLahir))
                HorizontalDivider()
                BarisDetail(label = "Status", value = hewan.status.replaceFirstChar { it.uppercase() })
            }
        }

        Button(onClick = onEditClick, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Edit, contentDescription = null)
            Text("  Edit Data")
        }
        OutlinedButton(
            onClick = onDeleteClick,
            enabled = !isDeleting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Text("  Hapus Data", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun BarisDetail(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
