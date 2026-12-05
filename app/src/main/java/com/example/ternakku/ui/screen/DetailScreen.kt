package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.R
import com.example.ternakku.ui.components.DeleteConfirmationDialog
import com.example.ternakku.ui.components.ErrorBanner
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.theme.ErrorRed
import com.example.ternakku.ui.theme.GreenPrimary
import com.example.ternakku.ui.theme.SurfaceBg
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    hewanId: Int,
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onLogoutToLogin: () -> Unit
) {
    val hewanState by hewanViewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        hewanViewModel.clearMessages()
        hewanViewModel.loadHewanById(hewanId)
    }

    LaunchedEffect(hewanState.operationCompleted, isDeleting) {
        if (hewanState.operationCompleted && isDeleting) {
            isDeleting = false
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

    val hewan = hewanState.selectedHewan

    if (showDeleteDialog && hewan != null) {
        DeleteConfirmationDialog(
            namaHewan = hewan.namaHewan,
            onConfirm = {
                showDeleteDialog = false
                isDeleting = true
                hewanViewModel.deleteHewan(hewan.id)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        containerColor = SurfaceBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.detail_hewan_title),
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_medium))
        ) {
            when {
                hewanState.isLoading -> {
                    CircularProgressIndicator(
                        color = GreenPrimary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                hewanState.errorMessage != null && hewan == null -> {
                    ErrorBanner(
                        message = hewanState.errorMessage!!,
                        onRetry = { hewanViewModel.loadHewanById(hewanId) }
                    )
                }

                hewan != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
                    ) {
                        if (hewanState.errorMessage != null) {
                            ErrorBanner(message = hewanState.errorMessage!!)
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = dimensionResource(R.dimen.card_elevation)
                            ),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = hewan.namaHewan,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusBadge(status = hewan.status)
                                }

                                Text(
                                    text = formatRupiah(hewan.harga),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GreenPrimary
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_small))
                                )

                                DetailInfoRow(
                                    label = stringResource(R.string.label_jenis_hewan),
                                    value = hewan.jenisHewan
                                )
                                DetailInfoRow(
                                    label = stringResource(R.string.label_tanggal_lahir),
                                    value = hewan.tanggalLahir?.take(10)?.ifBlank { "-" } ?: "-"
                                )
                                DetailInfoRow(
                                    label = stringResource(R.string.label_status),
                                    value = hewan.status
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                        ) {
                            Button(
                                onClick = { onNavigateToEdit(hewan.id) },
                                enabled = !hewanState.isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                                shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(dimensionResource(R.dimen.button_height))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.btn_edit),
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                enabled = !hewanState.isSubmitting,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(dimensionResource(R.dimen.button_height))
                            ) {
                                if (hewanState.isSubmitting) {
                                    CircularProgressIndicator(
                                        color = ErrorRed,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = ErrorRed,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.btn_delete),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    label: String,
    value: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}