package com.example.ucp2pam_0180.ui.screen

import android.widget.Toast
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0180.ui.components.LoadingView
import com.example.ucp2pam_0180.utils.dateToMillis
import com.example.ucp2pam_0180.utils.formatTanggal
import com.example.ucp2pam_0180.utils.millisToDate
import com.example.ucp2pam_0180.viewmodel.FormViewModel
import com.example.ucp2pam_0180.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    onNavigateBack: () -> Unit,
    onSaved: () -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: FormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val form = viewModel.form
    val errors = viewModel.errors
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.successMessage) {
        viewModel.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onSaved()
        }
    }

    LaunchedEffect(viewModel.sessionExpired) {
        if (viewModel.sessionExpired) onSessionExpired()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (viewModel.isLoading) {
            LoadingView(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = form.nama,
                onValueChange = viewModel::onNamaChange,
                label = { Text("Nama Hewan *") },
                isError = errors.nama != null,
                supportingText = errors.nama?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.jenis,
                onValueChange = viewModel::onJenisChange,
                label = { Text("Jenis Hewan *") },
                isError = errors.jenis != null,
                supportingText = errors.jenis?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            // Pilihan cepat jenis hewan
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FormViewModel.SARAN_JENIS) { jenis ->
                    SuggestionChip(
                        onClick = { viewModel.onJenisChange(jenis) },
                        label = { Text(jenis) }
                    )
                }
            }

            // Field tanggal hanya bisa diisi lewat DatePicker
            val tanggalInteraction = remember { MutableInteractionSource() }
            val isPressed by tanggalInteraction.collectIsPressedAsState()
            LaunchedEffect(isPressed) {
                if (isPressed) showDatePicker = true
            }
            OutlinedTextField(
                value = if (form.tanggalLahir.isBlank()) "" else formatTanggal(form.tanggalLahir),
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal Lahir (opsional)") },
                placeholder = { Text("Pilih tanggal") },
                leadingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                trailingIcon = {
                    if (form.tanggalLahir.isNotBlank()) {
                        IconButton(onClick = { viewModel.onTanggalLahirChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Hapus tanggal")
                        }
                    }
                },
                interactionSource = tanggalInteraction,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.harga,
                onValueChange = viewModel::onHargaChange,
                label = { Text("Harga *") },
                prefix = { Text("Rp ") },
                isError = errors.harga != null,
                supportingText = errors.harga?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FormViewModel.PILIHAN_STATUS.forEach { status ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.selectable(
                            selected = form.status == status,
                            onClick = { viewModel.onStatusChange(status) },
                            role = Role.RadioButton
                        )
                    ) {
                        RadioButton(selected = form.status == status, onClick = null)
                        Text(
                            text = status.replaceFirstChar { it.uppercase() },
                            modifier = Modifier.padding(start = 4.dp, end = 8.dp)
                        )
                    }
                }
            }

            viewModel.errorMessage?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = viewModel::simpan,
                enabled = !viewModel.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (viewModel.isSaving) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                } else {
                    Text(if (viewModel.isEdit) "Simpan Perubahan" else "Simpan")
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateToMillis(form.tanggalLahir),
            selectableDates = object : SelectableDates {
                // Tanggal lahir tidak boleh di masa depan
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        viewModel.onTanggalLahirChange(millisToDate(it))
                    }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
