package com.example.catatankuliah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatankuliah.data.Catatan
import com.example.catatankuliah.ui.theme.CatatanKuliahTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * CatatanScreen - Layout baru bertema Modern Red Minimalist Hub dengan Accordion Settings.
 */
@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CatatanContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    var bukaPengaturan by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF1F2))
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. TOP FLOATING APP BAR & USER AVATAR
        TopHubHeader(state = state, onTogglePengaturan = { bukaPengaturan = !bukaPengaturan })

        // 2. ACCORDION PENGATURAN (DATASTORE PREFERENCE TOGGLE BOX)
        if (bukaPengaturan) {
            BoxPengaturanDataStore(state = state, onEvent = onEvent)
        }

        // 3. FORM INPUT CATATAN / EDIT (FORM MINIMALIS BERBENTUK FLOATING BOX)
        FormFloatingInput(state = state, onEvent = onEvent)

        // Status Pesan Error / Notifikasi
        state.pesan?.let { pesan ->
            val gagal = pesan.contains("kosong", ignoreCase = true)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (gagal) Color(0xFFFFE4E6) else Color(0xFFFFEDD5))
                    .padding(12.dp)
            ) {
                Text(
                    text = pesan,
                    color = if (gagal) Color(0xFFB91C1C) else Color(0xFFC2410C),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        HorizontalDivider(color = Color(0xFFFECDD3))

        // 4. HEADER DAFTAR CATATAN & STAT BADGE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📚 Catatan Tersimpan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = Color(0xFF881337)
            )
            Text(
                text = if (state.sedangMemuat) "Memuat..." else "${state.daftar.size} Catatan di Room",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9F1239)
            )
        }

        DaftarCatatanModern(state = state, onEvent = onEvent)
    }
}

@Composable
private fun TopHubHeader(
    state: CatatanUiState,
    onTogglePengaturan: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            val nama = state.namaTersimpan.ifBlank { "Mahasiswa" }
            Text(
                text = "Catatan $nama",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF881337)
            )
            Text(
                text = "Sistem Manajemen Tugas & Jurnal Akademik",
                fontSize = 12.sp,
                color = Color(0xFF9F1239).copy(alpha = 0.8f)
            )
        }

        // Tombol Toggle Pengaturan DataStore
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFFBE123C))
                .clickable { onTogglePengaturan() }
                .padding(10.dp)
        ) {
            Text("⚙️", fontSize = 16.sp)
        }
    }
}

@Composable
private fun BoxPengaturanDataStore(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "⚙️ Pengaturan DataStore",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFBE123C)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.namaInput,
                    onValueChange = { onEvent(CatatanEvent.NamaBerubah(it)) },
                    label = { Text("Ubah Nama Mahasiswa") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                Button(
                    onClick = { onEvent(CatatanEvent.SimpanNama) },
                    modifier = Modifier.align(Alignment.CenterVertically),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBE123C))
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tampilkan rincian isi catatan",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF881337)
                )
                Switch(
                    checked = state.tampilkanIsi,
                    onCheckedChange = { onEvent(CatatanEvent.TampilkanIsiBerubah(it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFFBE123C)
                    )
                )
            }
        }
    }
}

@Composable
private fun FormFloatingInput(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.sedangMengedit) "✏️ Perbarui Catatan" else "📝 Buat Catatan Baru",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFBE123C)
                )
            }

            OutlinedTextField(
                value = state.judulInput,
                onValueChange = { onEvent(CatatanEvent.JudulBerubah(it)) },
                label = { Text("Judul Agenda / Topik") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.mataKuliahInput,
                    onValueChange = { onEvent(CatatanEvent.MataKuliahBerubah(it)) },
                    label = { Text("Mata Kuliah") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = state.kategoriInput,
                    onValueChange = { onEvent(CatatanEvent.KategoriBerubah(it)) },
                    label = { Text("Kategori") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }

            OutlinedTextField(
                value = state.isiInput,
                onValueChange = { onEvent(CatatanEvent.IsiBerubah(it)) },
                label = { Text("Rincian / Catatan Target") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(10.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onEvent(CatatanEvent.Simpan) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFBE123C)
                    )
                ) {
                    Text(
                        text = if (state.sedangMengedit) "Perbarui Data" else "+ Tambah Ke Room Database",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                if (state.sedangMengedit) {
                    TextButton(
                        onClick = { onEvent(CatatanEvent.BatalUbah) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Batal", color = Color(0xFFBE123C))
                    }
                }
            }
        }
    }
}

@Composable
private fun DaftarCatatanModern(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    when {
        state.sedangMemuat -> CircularProgressIndicator(color = Color(0xFFBE123C))
        state.daftar.isEmpty() -> Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada catatan tersimpan di Room Database.",
                    color = Color(0xFF9F1239),
                    fontSize = 13.sp
                )
            }
        }
        else -> state.daftar.forEach { catatan ->
            CardNoteModern(
                catatan = catatan,
                tampilkanIsi = state.tampilkanIsi,
                onEvent = onEvent
            )
        }
    }
}

@Composable
private fun CardNoteModern(
    catatan: Catatan,
    tampilkanIsi: Boolean,
    onEvent: (CatatanEvent) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFFFE4E6))
                            .padding(6.dp)
                    ) {
                        Text("📕", fontSize = 12.sp)
                    }
                    Text(
                        text = catatan.judul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF881337)
                    )
                }

                Row {
                    TextButton(onClick = { onEvent(CatatanEvent.MulaiUbah(catatan)) }) {
                        Text("Ubah", color = Color(0xFFBE123C), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    TextButton(onClick = { onEvent(CatatanEvent.Hapus(catatan.id)) }) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            if (catatan.mataKuliah.isNotBlank() || catatan.kategori.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    if (catatan.mataKuliah.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFE4E6))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "📖 ${catatan.mataKuliah}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9F1239)
                            )
                        }
                    }
                    if (catatan.kategori.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFEDD5))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "🏷️ ${catatan.kategori}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC2410C)
                            )
                        }
                    }
                }
            }

            if (tampilkanIsi && catatan.isi.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = catatan.isi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (catatan.dibuatPada > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = formatWaktu(catatan.dibuatPada),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

private fun formatWaktu(epochMillis: Long): String {
    val pemformat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return pemformat.format(Date(epochMillis))
}

@Preview(showBackground = true)
@Composable
private fun CatatanContentPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                namaTersimpan = "Mahasiswa",
                daftar = listOf(
                    Catatan(
                        id = 1,
                        judul = "Praktikum Jetpack Compose",
                        isi = "Membuat UDF MVI Architecture dengan StateFlow",
                        mataKuliah = "Pemrograman Mobile",
                        kategori = "Tugas Praktikum"
                    )
                )
            ),
            onEvent = {}
        )
    }
}
