package com.example.databaseapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.databaseapp.data.Catatan
import com.example.databaseapp.ui.theme.Pertemuan6Theme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Layar utama hanya membaca state dan mengirim event ke [CatatanViewModel].
 */
@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CatatanContent(state = state, onEvent = viewModel::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    var tampilkanComposer by rememberSaveable { mutableStateOf(false) }
    var tampilkanPengaturan by rememberSaveable { mutableStateOf(false) }
    var catatanAkanDihapus by remember { mutableStateOf<Catatan?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val fabExpanded by remember {
        derivedStateOf { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 40 }
    }

    val composerTerbuka = tampilkanComposer || state.sedangMengedit
    val judulKosongError = state.pesan?.contains("kosong", ignoreCase = true) == true

    LaunchedEffect(state.pesan) {
        val pesan = state.pesan ?: return@LaunchedEffect
        if (pesan.contains("kosong", ignoreCase = true)) return@LaunchedEffect

        when (pesan) {
            "Catatan disimpan", "Catatan diperbarui" -> tampilkanComposer = false
            "Nama disimpan" -> tampilkanPengaturan = false
        }
        snackbarHostState.showSnackbar(pesan)
        onEvent(CatatanEvent.PesanDitampilkan)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Column {
                        Text(
                            text = "Log & Destroy",
                            style = MaterialTheme.typography.titleLarge
                        )
                        val infoStatus = when (val net = state.networkState) {
                            is CatatanNetworkState.Loading -> "Memuat dari server..."
                            is CatatanNetworkState.Error -> "Tidak terhubung"
                            is CatatanNetworkState.Success -> "${net.daftar.size} catatan"
                        }
                        val subtitle = buildString {
                            if (state.namaTersimpan.isNotBlank()) {
                                append(state.namaTersimpan)
                                append(" · ")
                            }
                            append(infoStatus)
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onEvent(CatatanEvent.MuatUlang) }) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Muat ulang catatan",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onEvent(CatatanEvent.TampilkanIsiBerubah(!state.tampilkanIsi)) }
                    ) {
                        Icon(
                            imageVector = if (state.tampilkanIsi) {
                                Icons.Outlined.Visibility
                            } else {
                                Icons.Outlined.VisibilityOff
                            },
                            contentDescription = if (state.tampilkanIsi) {
                                "Sembunyikan isi catatan"
                            } else {
                                "Tampilkan isi catatan"
                            },
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { tampilkanPengaturan = true }) {
                        val inisial = state.namaTersimpan.trim().firstOrNull()?.uppercaseChar()
                        if (inisial != null) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = inisial.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = "Profil dan pengaturan",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { tampilkanComposer = true },
                expanded = fabExpanded,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null
                    )
                },
                text = { Text("Catatan baru") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val netState = state.networkState) {
                is CatatanNetworkState.Loading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(strokeWidth = 3.dp)
                        Text(
                            text = "Memuat catatan...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is CatatanNetworkState.Error -> {
                    ErrorCatatanState(
                        pesan = netState.pesan,
                        onRetry = { onEvent(CatatanEvent.MuatUlang) },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 32.dp)
                    )
                }

                is CatatanNetworkState.Success -> {
                    if (netState.daftar.isEmpty()) {
                        EmptyCatatanState(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 32.dp)
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(
                                items = netState.daftar,
                                key = { it.id }
                            ) { catatan ->
                                KartuCatatan(
                                    catatan = catatan,
                                    tampilkanIsi = state.tampilkanIsi,
                                    onEdit = { onEvent(CatatanEvent.MulaiUbah(catatan)) },
                                    onDelete = { catatanAkanDihapus = catatan }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (composerTerbuka) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                if (!state.sedangMenyimpan) {
                    tampilkanComposer = false
                    onEvent(CatatanEvent.BatalUbah)
                }
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            ComposerCatatanContent(
                judulInput = state.judulInput,
                isiInput = state.isiInput,
                sedangMengedit = state.sedangMengedit,
                sedangMenyimpan = state.sedangMenyimpan,
                isJudulError = judulKosongError,
                onEvent = onEvent,
                onBatal = {
                    tampilkanComposer = false
                    onEvent(CatatanEvent.BatalUbah)
                }
            )
        }
    }

    if (tampilkanPengaturan) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { tampilkanPengaturan = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            PengaturanSheetContent(
                namaTersimpan = state.namaTersimpan,
                namaInput = state.namaInput,
                tampilkanIsi = state.tampilkanIsi,
                onEvent = onEvent
            )
        }
    }

    catatanAkanDihapus?.let { target ->
        AlertDialog(
            onDismissRequest = { catatanAkanDihapus = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Hapus catatan?") },
            text = {
                Text(
                    text = "\"${target.judul}\" akan dihapus permanen dari server.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(CatatanEvent.Hapus(target.id))
                        catatanAkanDihapus = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { catatanAkanDihapus = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ErrorCatatanState(
    pesan: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.errorContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Gagal memuat catatan",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Coba Lagi")
        }
    }
}

@Composable
private fun KartuCatatan(
    catatan: Catatan,
    tampilkanIsi: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = catatan.judul,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 6.dp, end = 4.dp)
                )
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Ubah catatan",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus catatan",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = tampilkanIsi && catatan.isi.isNotBlank(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    text = catatan.isi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp, end = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = formatWaktu(catatan.dibuatPada),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun EmptyCatatanState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Belum ada catatan",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Ketuk tombol di kanan bawah untuk mulai menulis.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ComposerCatatanContent(
    judulInput: String,
    isiInput: String,
    sedangMengedit: Boolean,
    sedangMenyimpan: Boolean,
    isJudulError: Boolean,
    onEvent: (CatatanEvent) -> Unit,
    onBatal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (sedangMengedit) "Ubah catatan" else "Catatan baru",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        OutlinedTextField(
            value = judulInput,
            onValueChange = { onEvent(CatatanEvent.JudulBerubah(it)) },
            label = { Text("Judul") },
            placeholder = { Text("Misal: Ringkasan REST API") },
            isError = isJudulError,
            enabled = !sedangMenyimpan,
            supportingText = if (isJudulError) {
                { Text("Judul tidak boleh kosong") }
            } else {
                null
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = isiInput,
            onValueChange = { onEvent(CatatanEvent.IsiBerubah(it)) },
            label = { Text("Isi catatan") },
            placeholder = { Text("Tulis poin penting atau ringkasan...") },
            enabled = !sedangMenyimpan,
            minLines = 4,
            maxLines = 8,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBatal,
                enabled = !sedangMenyimpan,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Batal")
            }
            Button(
                onClick = { onEvent(CatatanEvent.Simpan) },
                enabled = !sedangMenyimpan,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    when {
                        sedangMenyimpan -> "Menyimpan..."
                        sedangMengedit -> "Perbarui"
                        else -> "Simpan"
                    }
                )
            }
        }
    }
}

@Composable
private fun PengaturanSheetContent(
    namaTersimpan: String,
    namaInput: String,
    tampilkanIsi: Boolean,
    onEvent: (CatatanEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Profil & Tampilan",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Nama aktif: ${namaTersimpan.ifBlank { "Belum diatur" }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = namaInput,
                onValueChange = { onEvent(CatatanEvent.NamaBerubah(it)) },
                label = { Text("Nama pengguna") },
                placeholder = { Text(namaTersimpan.ifBlank { "Masukkan nama Anda" }) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onEvent(CatatanEvent.SimpanNama) }
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onEvent(CatatanEvent.SimpanNama) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan nama")
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tampilkan isi catatan",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Pratinjau isi tampil di daftar utama",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = tampilkanIsi,
                onCheckedChange = { onEvent(CatatanEvent.TampilkanIsiBerubah(it)) }
            )
        }
    }
}

private fun formatWaktu(epochMillis: Long): String {
    val pemformat = SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.forLanguageTag("id-ID"))
    return pemformat.format(Date(epochMillis))
}

@Preview(showBackground = true, name = "Success - Light")
@Composable
fun CatatanContentPreview() {
    Pertemuan6Theme(darkTheme = false) {
        CatatanContent(
            state = CatatanUiState(
                networkState = CatatanNetworkState.Success(
                    listOf(
                        Catatan(
                            id = 1,
                            judul = "Integrasi REST API & Supabase",
                            isi = "Retrofit + kotlinx.serialization terhubung ke ElysiaJS + Drizzle ORM.",
                            dibuatPada = System.currentTimeMillis()
                        ),
                        Catatan(
                            id = 2,
                            judul = "Uji Network State Pertemuan 12",
                            isi = "Cek state Loading, Success, dan Error saat Airplane Mode aktif.",
                            dibuatPada = System.currentTimeMillis() - 3_600_000L
                        )
                    )
                ),
                namaTersimpan = "Darma"
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Success - Dark")
@Composable
fun CatatanDarkPreview() {
    Pertemuan6Theme(darkTheme = true) {
        CatatanContent(
            state = CatatanUiState(
                networkState = CatatanNetworkState.Success(
                    listOf(
                        Catatan(
                            id = 1,
                            judul = "Integrasi REST API & Supabase",
                            isi = "Retrofit + kotlinx.serialization terhubung ke ElysiaJS + Drizzle ORM.",
                            dibuatPada = System.currentTimeMillis()
                        )
                    )
                ),
                namaTersimpan = "Darma"
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
fun CatatanLoadingPreview() {
    Pertemuan6Theme {
        CatatanContent(
            state = CatatanUiState(
                networkState = CatatanNetworkState.Loading,
                namaTersimpan = "Darma"
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Error")
@Composable
fun CatatanErrorPreview() {
    Pertemuan6Theme {
        CatatanContent(
            state = CatatanUiState(
                networkState = CatatanNetworkState.Error(
                    "Tidak ada koneksi internet atau server tidak terjangkau. Periksa jaringan lalu coba lagi."
                ),
                namaTersimpan = "Darma"
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Kosong")
@Composable
fun CatatanEmptyPreview() {
    Pertemuan6Theme {
        CatatanContent(
            state = CatatanUiState(
                networkState = CatatanNetworkState.Success(emptyList()),
                namaTersimpan = "Darma"
            ),
            onEvent = {}
        )
    }
}
