package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class HewanDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama_hewan") val namaHewan: String = "",
    @SerializedName("jenis_hewan") val jenisHewan: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("harga") val harga: Long = 0L,
    @SerializedName("status") val status: String = "Tersedia"
)

data class HewanRequest(
    @SerializedName("nama_hewan") val namaHewan: String,
    @SerializedName("jenis_hewan") val jenisHewan: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("harga") val harga: Long,
    @SerializedName("status") val status: String
)

data class HewanListResponse(
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<HewanDto> = emptyList()
)

data class HewanDetailResponse(
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: HewanDto? = null
)

data class MessageResponse(
    @SerializedName("message") val message: String? = null
)

data class ErrorResponse(
    @SerializedName("message") val message: String? = null,
    @SerializedName("error") val error: String? = null
)