package org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.wisata

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import org.delcom.pam_2026_ifs23042_proyek1_fe.helper.AlertHelper
import org.delcom.pam_2026_ifs23042_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23042_proyek1_fe.helper.formatRating
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.CustomSnackbar
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.LoadingUI
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.TopAppBarComponent
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.viewmodels.ReviewViewModel
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.viewmodels.WisataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WisataDetailScreen(
    navController: NavController,
    wisataId: String,
    wisataViewModel: WisataViewModel = hiltViewModel(),
    reviewViewModel: ReviewViewModel = hiltViewModel()
) {
    val wisataUiState by wisataViewModel.detailUiState.collectAsState()
    val reviewUiState by reviewViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showReviewSheet by remember { mutableStateOf(false) }
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewKomentar by remember { mutableStateOf("") }
    val reviewSheetState = rememberModalBottomSheetState()

    LaunchedEffect(Unit) {
        wisataViewModel.getWisataById(wisataId)
        reviewViewModel.getReviews(wisataId)
    }

    LaunchedEffect(wisataUiState.isSuccess) {
        if (wisataUiState.isSuccess) {
            navController.popBackStack()
            wisataViewModel.resetDetailState()
        }
    }

    LaunchedEffect(wisataUiState.errorMessage) {
        if (wisataUiState.errorMessage.isNotEmpty()) {
            snackbarHostState.showSnackbar(wisataUiState.errorMessage)
            wisataViewModel.resetDetailState()
        }
    }

    if (showDeleteDialog) {
        AlertHelper(
            title = "Hapus Wisata",
            message = "Apakah kamu yakin ingin menghapus wisata ini?",
            onConfirm = {
                wisataViewModel.deleteWisata(wisataId)
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBarComponent(
                title = wisataUiState.wisata?.nama ?: "Detail Wisata",
                showBackButton = true,
                onBackClick = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = {
                        navController.navigate(RouteHelper.WisataEdit.createRoute(wisataId))
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        },
        snackbarHost = { CustomSnackbar(snackbarHostState) }
    ) { paddingValues ->
        if (wisataUiState.isLoading) {
            LoadingUI()
        } else {
            wisataUiState.wisata?.let { wisata ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Foto
                    if (wisata.urlFoto.isNotEmpty()) {
                        AsyncImage(
                            model = wisata.urlFoto,
                            contentDescription = wisata.nama,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        // Nama & Kategori
                        Text(
                            text = wisata.nama,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = wisata.kategori,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Lokasi
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Place,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = wisata.lokasi,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        // Rating
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${formatRating(reviewUiState.rataRating)} (${reviewUiState.reviews.size} review)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        // Deskripsi
                        Text(
                            text = "Deskripsi",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = wisata.deskripsi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        // Reviews
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Review (${reviewUiState.reviews.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Button(onClick = { showReviewSheet = true }) {
                                Text("Tulis Review")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        if (reviewUiState.reviews.isEmpty()) {
                            Text(
                                text = "Belum ada review",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            reviewUiState.reviews.forEach { review ->
                                ReviewItem(review = review)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheet Review
    if (showReviewSheet) {
        ModalBottomSheet(
            onDismissRequest = { showReviewSheet = false },
            sheetState = reviewSheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Tulis Review",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text("Rating: $reviewRating")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { reviewRating = star }) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = if (star <= reviewRating)
                                    MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = reviewKomentar,
                    onValueChange = { reviewKomentar = it },
                    label = { Text("Komentar") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showReviewSheet = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Batal")
                    }
                    Button(
                        onClick = {
                            reviewViewModel.createReview(wisataId, reviewRating, reviewKomentar)
                            showReviewSheet = false
                            reviewKomentar = ""
                            reviewRating = 5
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Kirim")
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun ReviewItem(review: org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseReview) {
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(review.rating) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = review.komentar,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}