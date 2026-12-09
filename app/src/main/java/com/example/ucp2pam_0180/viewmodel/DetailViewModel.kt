package com.example.ucp2pam_0180.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0180.data.model.Hewan
import com.example.ucp2pam_0180.repository.HewanRepository
import com.example.ucp2pam_0180.ui.navigation.DestinasiDetail
import com.example.ucp2pam_0180.utils.ErrorHandler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val hewan: Hewan) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    /** id dikirim lewat argumen navigasi: detail/{hewanId} */
    val hewanId: Int = checkNotNull(savedStateHandle[DestinasiDetail.HEWAN_ID])

    var uiState: DetailUiState by mutableStateOf(DetailUiState.Loading)
        private set

    var sessionExpired by mutableStateOf(false)
        private set

    var isDeleting by mutableStateOf(false)
        private set

    /** Terisi pesan sukses setelah data berhasil dihapus */
    var deleteSuccess by mutableStateOf<String?>(null)
        private set

    var deleteError by mutableStateOf<String?>(null)
        private set

    fun loadHewan() {
        viewModelScope.launch {
            uiState = DetailUiState.Loading
            uiState = try {
                DetailUiState.Success(hewanRepository.getById(hewanId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (ErrorHandler.isUnauthorized(e)) sessionExpired = true
                DetailUiState.Error(ErrorHandler.getMessage(e))
            }
        }
    }

    fun deleteHewan() {
        viewModelScope.launch {
            isDeleting = true
            deleteError = null
            try {
                deleteSuccess = hewanRepository.delete(hewanId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (ErrorHandler.isUnauthorized(e)) sessionExpired = true
                deleteError = ErrorHandler.getMessage(e)
            } finally {
                isDeleting = false
            }
        }
    }

    fun clearDeleteError() {
        deleteError = null
    }
}
