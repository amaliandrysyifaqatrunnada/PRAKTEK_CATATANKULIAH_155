package com.example.catatankuliah.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.catatankuliah.data.CatatanDto
import com.example.catatankuliah.ui.theme.CatatanKuliahTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚡ ", fontSize = 20.sp)
                        Text(
                            text = "Catatan Pustaka & REST API",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.onEvent(CatatanEvent.RefreshData) }) {
                        Text("🔄 Refresh", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        CatatanContent(
            state = state,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Status Jaringan / Rest API Banner
        NetworkStateBanner(state = state)

        // Form Input Catatan Baru / Edit
        FormFloatingInput(state = state, onEvent = onEvent)

        // Pesan Status / Validasi Error
        state.pesan?.let { pesan ->
            val gagal = pesan.contains("kosong", ignoreCase = true) || pesan.contains("gagal", ignoreCase = true)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (gagal) Color(0xFFFFE4E6) else Color(0xFFE0F2FE))
                    .padding(12.dp)
            ) {
                Text(
                    text = pesan,
                    color = if (gagal) Color(0xFFB91C1C) else Color(0xFF0369A1),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        HorizontalDivider(color = Color(0xFFCBD5E1))

        // Header Daftar Catatan & Counter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🌐 Data Supabase REST API",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (state.sedangMemuat) "Loading..." else "${state.daftar.size} Data",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        DaftarCatatanModern(state = state, onEvent = onEvent)
    }
}

@Composable
private fun NetworkStateBanner(state: CatatanUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                    .padding(8.dp)
            ) {
                Text("📡", fontSize = 16.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Status HTTP / REST API (Supabase)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = when (val net = state.networkState) {
                        is NetworkState.Idle -> "Siap terhubung ke Supabase / PHP Backend"
                        is NetworkState.Loading -> "Mengirim permintaan HTTP ke server..."
                        is NetworkState.Success -> net.pesan
                        is NetworkState.Error -> net.pesan
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
            Text(
                text = if (state.sedangMengedit) "✏️ Edit Catatan (PUT)" else "🌐 Tambah Data REST API (POST)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = state.judulInput,
                onValueChange = { onEvent(CatatanEvent.JudulBerubah(it)) },
                label = { Text("Judul Catatan / Pustaka") },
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
                label = { Text("Isi / Rincian Catatan") },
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
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (state.sedangMengedit) "Perbarui (PUT)" else "+ Kirim HTTP POST",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                if (state.sedangMengedit) {
                    TextButton(
                        onClick = { onEvent(CatatanEvent.BatalUbah) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Batal")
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
        state.sedangMemuat -> CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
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
                    text = "Belum ada data dari REST API.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
        }
        else -> state.daftar.forEach { catatan ->
            CardNoteModern(
                catatan = catatan,
                onEvent = onEvent
            )
        }
    }
}

@Composable
private fun CardNoteModern(
    catatan: CatatanDto,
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
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            .padding(6.dp)
                    ) {
                        Text("📑", fontSize = 12.sp)
                    }
                    Text(
                        text = catatan.judul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row {
                    TextButton(onClick = { onEvent(CatatanEvent.MulaiUbah(catatan)) }) {
                        Text("Ubah", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "📖 ${catatan.mataKuliah}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (catatan.kategori.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "🏷️ ${catatan.kategori}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            if (catatan.isi.isNotBlank()) {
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
                daftar = listOf(
                    CatatanDto(
                        id = 1,
                        judul = "Praktikum REST API Pertemuan 12",
                        isi = "Integrasi Retrofit 2 + Kotlinx Serialization + Supabase",
                        mataKuliah = "Pemrograman Mobile",
                        kategori = "Tugas Pertemuan 12"
                    )
                )
            ),
            onEvent = {}
        )
    }
}
