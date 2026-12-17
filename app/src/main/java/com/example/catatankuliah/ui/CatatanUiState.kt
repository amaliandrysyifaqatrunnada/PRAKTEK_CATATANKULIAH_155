package com.example.catatankuliah.ui

import com.example.catatankuliah.data.CatatanDto

sealed interface NetworkState {
    data object Idle : NetworkState
    data object Loading : NetworkState
    data class Success(val pesan: String) : NetworkState
    data class Error(val pesan: String) : NetworkState
}

data class CatatanUiState(
    val daftar: List<CatatanDto> = emptyList(),
    val judulInput: String = "",
    val isiInput: String = "",
    val mataKuliahInput: String = "",
    val kategoriInput: String = "",
    val sedangMemuat: Boolean = false,
    val pesan: String? = null,
    val catatanYangDiedit: CatatanDto? = null,
    val networkState: NetworkState = NetworkState.Idle
) {
    val sedangMengedit: Boolean get() = catatanYangDiedit != null
}
