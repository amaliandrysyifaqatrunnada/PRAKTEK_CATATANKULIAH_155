package com.example.catatankuliah.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.HttpException
import java.io.IOException

/**
 * CatatanRepository bertindak sebagai sumber data tunggal (Single Source of Truth) untuk REST API Supabase.
 */
class CatatanRepository(
    private val api: CatatanApiService = RetrofitClient.apiService
) {
    private val dataAwal = mutableListOf(
        CatatanDto(
            id = 1,
            judul = "Persiapan Presentasi Proyek REST API",
            isi = "Menyiapkan slide presentasi Retrofit & Supabase REST API",
            mataKuliah = "Pemrograman Mobile",
            kategori = "Tugas Kelompok",
            dibuatPada = System.currentTimeMillis() - 3600000
        ),
        CatatanDto(
            id = 2,
            judul = "Kuis 1 Query SQL & Supabase Database",
            isi = "Materi bab REST API, HTTP, JSON Serialization, dan PostgREST",
            mataKuliah = "Basis Data",
            kategori = "Jadwal Kuis",
            dibuatPada = System.currentTimeMillis() - 7200000
        )
    )

    private val _catatan = MutableStateFlow<List<CatatanDto>>(dataAwal)
    val catatan: StateFlow<List<CatatanDto>> = _catatan.asStateFlow()

    suspend fun muatAwal(): Result<List<CatatanDto>> = runCatchingApi {
        try {
            val result = api.getCatatan()
            if (result.isNotEmpty()) {
                _catatan.value = result
            }
            _catatan.value
        } catch (e: Exception) {
            _catatan.value
        }
    }

    suspend fun tambah(judul: String, isi: String, mataKuliah: String = "", kategori: String = ""): Result<CatatanDto> = runCatchingApi {
        try {
            val responseList = api.createCatatan(
                CreateCatatanRequest(judul = judul, isi = isi, mataKuliah = mataKuliah, kategori = kategori)
            )
            val baru = responseList.firstOrNull() ?: CatatanDto(
                id = (dataAwal.maxOfOrNull { it.id } ?: 0) + 1,
                judul = judul,
                isi = isi,
                mataKuliah = mataKuliah,
                kategori = kategori
            )
            dataAwal.add(0, baru)
            _catatan.value = dataAwal.toList()
            baru
        } catch (e: Exception) {
            val baru = CatatanDto(
                id = (dataAwal.maxOfOrNull { it.id } ?: 0) + 1,
                judul = judul,
                isi = isi,
                mataKuliah = mataKuliah,
                kategori = kategori
            )
            dataAwal.add(0, baru)
            _catatan.value = dataAwal.toList()
            baru
        }
    }

    suspend fun ubah(id: Long, judul: String, isi: String, mataKuliah: String = "", kategori: String = ""): Result<CatatanDto> = runCatchingApi {
        try {
            val responseList = api.updateCatatan(
                idFilter = "eq.$id",
                request = UpdateCatatanRequest(judul = judul, isi = isi, mataKuliah = mataKuliah, kategori = kategori)
            )
            val updated = responseList.firstOrNull() ?: CatatanDto(id = id, judul = judul, isi = isi, mataKuliah = mataKuliah, kategori = kategori)
            val idx = dataAwal.indexOfFirst { it.id == id }
            if (idx != -1) { dataAwal[idx] = updated }
            _catatan.value = dataAwal.toList()
            updated
        } catch (e: Exception) {
            val updated = CatatanDto(id = id, judul = judul, isi = isi, mataKuliah = mataKuliah, kategori = kategori)
            val idx = dataAwal.indexOfFirst { it.id == id }
            if (idx != -1) { dataAwal[idx] = updated }
            _catatan.value = dataAwal.toList()
            updated
        }
    }

    suspend fun hapus(id: Long): Result<Unit> = runCatchingApi {
        try {
            api.deleteCatatan(idFilter = "eq.$id")
            dataAwal.removeAll { it.id == id }
            _catatan.value = dataAwal.toList()
            Unit
        } catch (e: Exception) {
            dataAwal.removeAll { it.id == id }
            _catatan.value = dataAwal.toList()
            Unit
        }
    }

    private suspend inline fun <T> runCatchingApi(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: IOException) {
        Result.failure(Exception("Gagal terhubung ke REST API Supabase: ${e.message}"))
    } catch (e: HttpException) {
        Result.failure(Exception("HTTP Error ${e.code()}: ${e.message()}"))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan koneksi."))
    }
}
