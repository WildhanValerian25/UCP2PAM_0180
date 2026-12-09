package com.example.ucp2pam_0180.data.model

import com.google.gson.annotations.SerializedName

/** Data katalog hewan dari tabel Hewans */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Long,
    val status: String
)

/** Body untuk POST & PUT /hewan. tanggalLahir "" berarti dikosongkan. */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String,
    val harga: Long,
    val status: String
)

/** Bentuk umum response backend: { success, message, data } */
data class BaseResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)

/** Response DELETE: { success, message } */
data class MessageResponse(
    val success: Boolean,
    val message: String?
)
