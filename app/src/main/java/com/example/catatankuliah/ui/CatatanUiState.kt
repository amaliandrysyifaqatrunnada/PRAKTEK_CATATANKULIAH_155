package com.example.catatankuliah.ui

import com.example.catatankuliah.data.Catatan

/**
 * Data class yang menyimpan seluruh keadaan (State) UI untuk layar catatan.
 */
data class CatatanUiState(
    val daftar: List<Catatan> = emptyList(),
    val judulInput: String = "",
    val isiInput: String = "",
    val mataKuliahInput: String = "",
    val kategoriInput: String = "",
    val sedangMemuat: Boolean = true,
    val pesan: String? = null,
    val catatanYangDiedit: Catatan? = null,
    val namaInput: String = "",
    val namaTersimpan: String = "",
    val tampilkanIsi: Boolean = true
) {
    val sedangMengedit: Boolean get() = catatanYangDiedit != null
}
