package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.R
import com.example.ternakku.ui.components.ErrorBanner
import com.example.ternakku.ui.theme.GreenLight
import com.example.ternakku.ui.theme.GreenPrimary
import com.example.ternakku.ui.theme.SurfaceBg
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    hewanId: Int?,
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onLogoutToLogin: () -> Unit
) {
    val isEditMode = hewanId != null
    val hewanState by hewanViewModel.uiState.collectAsStateWithLifecycle()

    var namaHewan by rememberSaveable { mutableStateOf("") }
    var jenisHewan by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var harga by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("Tersedia") }
    var isInitialized by rememberSaveable(hewanId) { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        hewanViewModel.clearMessages()
        if (hewanId != null) {
            hewanViewModel.loadHewanById(hewanId)
        }
    }

    LaunchedEffect(hewanState.selectedHewan, hewanId) {
        val current = hewanState.selectedHewan
        if (isEditMode && !isInitialized && current != null && current.id == hewanId) {
            namaHewan = current.namaHewan
            jenisHewan = current.jenisHewan
            tanggalLahir = current.tanggalLahir?.take(10) ?: ""
            harga = current.harga.toString()
            status = current.status.ifBlank { "Tersedia" }
            isInitialized = true
        }
    }

    LaunchedEffect(hewanState.operationCompleted) {
        if (hewanState.operationCompleted) {
            hewanViewModel.resetOperationState()
            onNavigateBack()
        }
    }

    LaunchedEffect(hewanState.isUnauthorized) {
        if (hewanState.isUnauthorized) {
            hewanViewModel.resetUnauthorizedState()
            authViewModel.logout()
            onLogoutToLogin()
        }
    }

    val statusOptions = listOf(
        stringResource(R.string.filter_available),
        stringResource(R.string.filter_sold)
    )

    Scaffold(
        containerColor = SurfaceBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (isEditMode) R.string.edit_hewan_title else R.string.add_hewan_title
                        ),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_medium))
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            if (hewanState.errorMessage != null) {
                ErrorBanner(message = hewanState.errorMessage!!)
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_xs)))
            }

            OutlinedTextField(
                value = namaHewan,
                onValueChange = {
                    namaHewan = it
                    if (hewanState.errorMessage != null) hewanViewModel.clearMessages()
                },
                label = { Text(stringResource(R.string.label_nama_hewan)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenisHewan,
                onValueChange = {
                    jenisHewan = it
                    if (hewanState.errorMessage != null) hewanViewModel.clearMessages()
                },
                label = { Text(stringResource(R.string.label_jenis_hewan)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = {
                    tanggalLahir = it
                    if (hewanState.errorMessage != null) hewanViewModel.clearMessages()
                },
                label = { Text(stringResource(R.string.label_tanggal_lahir)) },
                placeholder = { Text("Contoh: 2024-01-15") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = harga,
                onValueChange = { input ->
                    harga = input.filter { it.isDigit() }
                    if (hewanState.errorMessage != null) hewanViewModel.clearMessages()
                },
                label = { Text(stringResource(R.string.label_harga)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_xs)))

            Text(
                text = stringResource(R.string.label_status),
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                modifier = Modifier.fillMaxWidth()
            ) {
                statusOptions.forEach { option ->
                    val selected = status.equals(option, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { status = option },
                        label = { Text(option) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenLight,
                            selectedLabelColor = GreenPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))

            Button(
                onClick = {
                    if (isEditMode && hewanId != null) {
                        hewanViewModel.updateHewan(
                            id = hewanId,
                            namaHewan = namaHewan,
                            jenisHewan = jenisHewan,
                            tanggalLahir = tanggalLahir,
                            hargaText = harga,
                            status = status
                        )
                    } else {
                        hewanViewModel.createHewan(
                            namaHewan = namaHewan,
                            jenisHewan = jenisHewan,
                            tanggalLahir = tanggalLahir,
                            hargaText = harga,
                            status = status
                        )
                    }
                },
                enabled = !hewanState.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height))
            ) {
                if (hewanState.isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = stringResource(if (isEditMode) R.string.btn_update else R.string.btn_save),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}