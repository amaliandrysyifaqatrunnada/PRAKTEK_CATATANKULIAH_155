package com.example.catatankuliah.ui

import com.example.catatankuliah.data.CatatanDto

sealed interface CatatanEvent {
    data class JudulBerubah(val nilai: String) : CatatanEvent
    data class IsiBerubah(val nilai: String) : CatatanEvent
    data class MataKuliahBerubah(val nilai: String) : CatatanEvent
    data class KategoriBerubah(val nilai: String) : CatatanEvent
    data object Simpan : CatatanEvent
    data class Hapus(val id: Long) : CatatanEvent
    data class MulaiUbah(val catatan: CatatanDto) : CatatanEvent
    data object BatalUbah : CatatanEvent
    data object RefreshData : CatatanEvent
}
