package com.example.catatankuliah.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatankuliah.data.CatatanDto
import com.example.catatankuliah.data.CatatanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatatanViewModel : ViewModel() {
    private val repository = CatatanRepository()

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.catatan.collect { daftar ->
                _uiState.update {
                    it.copy(daftar = daftar, sedangMemuat = false)
                }
            }
        }
        muatData()
    }

    fun muatData() {
        _uiState.update { it.copy(sedangMemuat = true, networkState = NetworkState.Loading) }
        viewModelScope.launch {
            repository.muatAwal()
                .onSuccess {
                    _uiState.update { state -> state.copy(sedangMemuat = false, networkState = NetworkState.Success("Data REST API Supabase dimuat.")) }
                }
                .onFailure { err ->
                    _uiState.update { state -> state.copy(sedangMemuat = false, networkState = NetworkState.Error(err.message ?: "Gagal memuat REST API.")) }
                }
        }
    }

    fun onEvent(event: CatatanEvent) {
        when (event) {
            is CatatanEvent.JudulBerubah ->
                _uiState.update { it.copy(judulInput = event.nilai, pesan = null) }
            is CatatanEvent.IsiBerubah ->
                _uiState.update { it.copy(isiInput = event.nilai, pesan = null) }
            is CatatanEvent.MataKuliahBerubah ->
                _uiState.update { it.copy(mataKuliahInput = event.nilai, pesan = null) }
            is CatatanEvent.KategoriBerubah ->
                _uiState.update { it.copy(kategoriInput = event.nilai, pesan = null) }
            CatatanEvent.Simpan -> simpan()
            is CatatanEvent.Hapus -> hapus(event.id)
            is CatatanEvent.MulaiUbah -> _uiState.update {
                it.copy(
                    catatanYangDiedit = event.catatan,
                    judulInput = event.catatan.judul,
                    isiInput = event.catatan.isi,
                    mataKuliahInput = event.catatan.mataKuliah,
                    kategoriInput = event.catatan.kategori,
                    pesan = null
                )
            }
            CatatanEvent.BatalUbah -> bersihkanForm()
            CatatanEvent.RefreshData -> muatData()
        }
    }

    private fun simpan() {
        val sekarang = _uiState.value
        if (sekarang.judulInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Judul tidak boleh kosong") }
            return
        }
        val judul = sekarang.judulInput.trim()
        val isi = sekarang.isiInput.trim()
        val mataKuliah = sekarang.mataKuliahInput.trim()
        val kategori = sekarang.kategoriInput.trim()
        val yangDiedit = sekarang.catatanYangDiedit

        _uiState.update { it.copy(networkState = NetworkState.Loading) }

        viewModelScope.launch {
            if (yangDiedit == null) {
                repository.tambah(judul, isi, mataKuliah, kategori)
                    .onSuccess {
                        _uiState.update {
                            it.copy(
                                judulInput = "",
                                isiInput = "",
                                mataKuliahInput = "",
                                kategoriInput = "",
                                pesan = "Catatan tersimpan ke Supabase REST API",
                                networkState = NetworkState.Success("Data berhasil ditambah")
                            )
                        }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(pesan = err.message, networkState = NetworkState.Error(err.message ?: "Gagal menyimpan")) }
                    }
            } else {
                repository.ubah(yangDiedit.id, judul, isi, mataKuliah, kategori)
                    .onSuccess {
                        _uiState.update {
                            it.copy(
                                judulInput = "",
                                isiInput = "",
                                mataKuliahInput = "",
                                kategoriInput = "",
                                catatanYangDiedit = null,
                                pesan = "Catatan diperbarui di Supabase",
                                networkState = NetworkState.Success("Data berhasil diubah")
                            )
                        }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(pesan = err.message, networkState = NetworkState.Error(err.message ?: "Gagal mengubah")) }
                    }
            }
        }
    }

    private fun hapus(id: Long) {
        viewModelScope.launch {
            repository.hapus(id)
            _uiState.update { state ->
                val sedangMengeditIni = state.catatanYangDiedit?.id == id
                if (sedangMengeditIni) {
                    state.copy(
                        catatanYangDiedit = null,
                        judulInput = "",
                        isiInput = "",
                        mataKuliahInput = "",
                        kategoriInput = "",
                        pesan = "Catatan dihapus dari Supabase",
                        networkState = NetworkState.Success("Data berhasil dihapus")
                    )
                } else {
                    state.copy(pesan = "Catatan dihapus dari Supabase", networkState = NetworkState.Success("Data berhasil dihapus"))
                }
            }
        }
    }

    private fun bersihkanForm() {
        _uiState.update {
            it.copy(
                judulInput = "",
                isiInput = "",
                mataKuliahInput = "",
                kategoriInput = "",
                catatanYangDiedit = null,
                pesan = null
            )
        }
    }
}
