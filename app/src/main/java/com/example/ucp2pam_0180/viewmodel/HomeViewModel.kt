package com.example.ucp2pam_0180.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0180.data.model.Hewan
import com.example.ucp2pam_0180.repository.HewanRepository
import com.example.ucp2pam_0180.utils.ErrorHandler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val hewan: List<Hewan>) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

class HomeViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    var uiState: HomeUiState by mutableStateOf(HomeUiState.Loading)
        private set

    /** true saat memuat ulang, data lama tetap ditampilkan */
    var isRefreshing by mutableStateOf(false)
        private set

    /** true jika server membalas 401/403 (token tidak valid / kadaluarsa) */
    var sessionExpired by mutableStateOf(false)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var loadJob: Job? = null

    fun loadHewan() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { fetchHewan() }
    }

    /** Search dijalankan 400 ms setelah user berhenti mengetik (debounce) */
    fun onSearchChange(query: String) {
        searchQuery = query
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(400)
            fetchHewan()
        }
    }

    private suspend fun fetchHewan() {
        if (uiState is HomeUiState.Success) isRefreshing = true else uiState = HomeUiState.Loading
        try {
            uiState = HomeUiState.Success(hewanRepository.getAll(searchQuery))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (ErrorHandler.isUnauthorized(e)) sessionExpired = true
            uiState = HomeUiState.Error(ErrorHandler.getMessage(e))
        } finally {
            isRefreshing = false
        }
    }
}
