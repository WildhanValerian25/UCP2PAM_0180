package com.example.ucp2pam_0180.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0180.data.model.HewanRequest
import com.example.ucp2pam_0180.repository.HewanRepository
import com.example.ucp2pam_0180.ui.navigation.DestinasiForm
import com.example.ucp2pam_0180.utils.ErrorHandler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class HewanFormState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "", // format yyyy-MM-dd, boleh kosong
    val harga: String = "",
    val status: String = "tersedia"
)

data class HewanFormErrors(
    val nama: String? = null,
    val jenis: String? = null,
    val harga: String? = null
) {
    val isValid: Boolean get() = nama == null && jenis == null && harga == null
}

/**
 * Dipakai untuk Tambah dan Edit.
 * Jika argumen hewanId = -1 berarti mode Tambah, selain itu mode Edit.
 */
class FormViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val hewanId: Int = savedStateHandle.get<Int>(DestinasiForm.HEWAN_ID) ?: DestinasiForm.TANPA_ID
    val isEdit: Boolean = hewanId != DestinasiForm.TANPA_ID

    var form by mutableStateOf(HewanFormState())
        private set
    var errors by mutableStateOf(HewanFormErrors())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isSaving by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var successMessage by mutableStateOf<String?>(null)
        private set
    var sessionExpired by mutableStateOf(false)
        private set

    init {
        if (isEdit) loadHewan()
    }

    /** Mode Edit: isi form dengan data lama dari server */
    fun loadHewan() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val hewan = hewanRepository.getById(hewanId)
                form = HewanFormState(
                    nama = hewan.nama,
                    jenis = hewan.jenis,
                    tanggalLahir = hewan.tanggalLahir?.take(10).orEmpty(),
                    harga = hewan.harga.toString(),
                    status = hewan.status
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (ErrorHandler.isUnauthorized(e)) sessionExpired = true
                errorMessage = ErrorHandler.getMessage(e)
            } finally {
                isLoading = false
            }
        }
    }

    fun onNamaChange(value: String) {
        form = form.copy(nama = value)
        errors = errors.copy(nama = null)
    }

    fun onJenisChange(value: String) {
        form = form.copy(jenis = value)
        errors = errors.copy(jenis = null)
    }

    fun onTanggalLahirChange(value: String) {
        form = form.copy(tanggalLahir = value)
    }

    /** Hanya menerima angka, maksimal 10 digit */
    fun onHargaChange(value: String) {
        val angka = value.filter { it.isDigit() }.take(10)
        form = form.copy(harga = angka)
        errors = errors.copy(harga = null)
    }

    fun onStatusChange(value: String) {
        form = form.copy(status = value)
    }

    private fun validasi(): Boolean {
        val harga = form.harga.toLongOrNull()
        errors = HewanFormErrors(
            nama = if (form.nama.isBlank()) "Nama hewan wajib diisi" else null,
            jenis = if (form.jenis.isBlank()) "Jenis hewan wajib diisi" else null,
            harga = when {
                form.harga.isBlank() -> "Harga wajib diisi"
                harga == null || harga <= 0 -> "Harga harus lebih dari 0"
                harga > MAX_HARGA -> "Harga terlalu besar"
                else -> null
            }
        )
        return errors.isValid
    }

    fun simpan() {
        if (!validasi()) return
        viewModelScope.launch {
            isSaving = true
            errorMessage = null
            try {
                val request = HewanRequest(
                    nama = form.nama.trim(),
                    jenis = form.jenis.trim(),
                    tanggalLahir = form.tanggalLahir,
                    harga = form.harga.toLong(),
                    status = form.status
                )
                if (isEdit) {
                    hewanRepository.update(hewanId, request)
                    successMessage = "Data hewan berhasil diubah"
                } else {
                    hewanRepository.create(request)
                    successMessage = "Data hewan berhasil ditambahkan"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (ErrorHandler.isUnauthorized(e)) sessionExpired = true
                errorMessage = ErrorHandler.getMessage(e)
            } finally {
                isSaving = false
            }
        }
    }

    companion object {
        /** Batas kolom INTEGER MySQL */
        const val MAX_HARGA = 2_147_483_647L
        val PILIHAN_STATUS = listOf("tersedia", "terjual")
        val SARAN_JENIS = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam", "Bebek")
    }
}
