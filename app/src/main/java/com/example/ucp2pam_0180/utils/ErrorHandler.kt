package com.example.ucp2pam_0180.utils

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Mengubah exception dari Retrofit menjadi pesan yang mudah dibaca user.
 * Backend mengirim error dalam 2 bentuk:
 *  - { "message": "..." }
 *  - { "errors": [ { "msg": "..." } ] }  (dari express-validator)
 */
object ErrorHandler {

    /** 401 = token tidak ada, 403 = token tidak valid / kadaluarsa */
    fun isUnauthorized(e: Throwable): Boolean =
        e is HttpException && (e.code() == 401 || e.code() == 403)

    fun getMessage(e: Throwable): String = when (e) {
        is HttpException -> parseHttpError(e)
        is SocketTimeoutException -> "Server tidak merespons, coba lagi"
        is IOException -> "Tidak dapat terhubung ke server. Pastikan backend sudah berjalan"
        else -> e.message ?: "Terjadi kesalahan, coba lagi"
    }

    private fun parseHttpError(e: HttpException): String {
        val body = try {
            e.response()?.errorBody()?.string()
        } catch (ex: Exception) {
            null
        }
        if (body.isNullOrBlank()) return defaultMessage(e.code())

        return try {
            val json = JSONObject(body)
            when {
                json.has("errors") -> {
                    val errors = json.getJSONArray("errors")
                    (0 until errors.length())
                        .map { errors.getJSONObject(it).optString("msg") }
                        .filter { it.isNotBlank() }
                        .distinct()
                        .joinToString("\n")
                        .ifBlank { defaultMessage(e.code()) }
                }
                json.has("message") -> json.getString("message")
                else -> defaultMessage(e.code())
            }
        } catch (ex: Exception) {
            defaultMessage(e.code())
        }
    }

    private fun defaultMessage(code: Int): String = when (code) {
        400 -> "Data yang dikirim tidak valid"
        401, 403 -> "Sesi berakhir, silakan login ulang"
        404 -> "Data tidak ditemukan"
        500 -> "Terjadi kesalahan pada server"
        else -> "Terjadi kesalahan (kode $code)"
    }
}
