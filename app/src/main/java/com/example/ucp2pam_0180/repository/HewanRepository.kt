package com.example.ucp2pam_0180.repository

import com.example.ucp2pam_0180.data.model.Hewan
import com.example.ucp2pam_0180.data.model.HewanRequest
import com.example.ucp2pam_0180.data.remote.ApiService

interface HewanRepository {
    suspend fun getAll(query: String? = null): List<Hewan>
    suspend fun getById(id: Int): Hewan
    suspend fun create(request: HewanRequest): Hewan
    suspend fun update(id: Int, request: HewanRequest): Hewan
    suspend fun delete(id: Int): String
}

class NetworkHewanRepository(private val apiService: ApiService) : HewanRepository {

    override suspend fun getAll(query: String?): List<Hewan> =
        apiService.getHewan(query?.trim()?.takeIf { it.isNotEmpty() }).data.orEmpty()

    override suspend fun getById(id: Int): Hewan =
        apiService.getHewanById(id).data ?: throw IllegalStateException("Data hewan tidak ditemukan")

    override suspend fun create(request: HewanRequest): Hewan =
        apiService.createHewan(request).data ?: throw IllegalStateException("Gagal menambahkan data")

    override suspend fun update(id: Int, request: HewanRequest): Hewan =
        apiService.updateHewan(id, request).data ?: throw IllegalStateException("Gagal mengubah data")

    override suspend fun delete(id: Int): String =
        apiService.deleteHewan(id).message ?: "Data hewan berhasil dihapus"
}
