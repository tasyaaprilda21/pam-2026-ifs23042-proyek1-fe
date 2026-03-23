package org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.wisata

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import org.delcom.pam_2026_ifs23042_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23042_proyek1_fe.helper.getKategoriList
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.BottomNavComponent
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.StatusCard
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.TopAppBarComponent
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.WisataCard
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.viewmodels.WisataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WisataListScreen(
    navController: NavController,
    viewModel: WisataViewModel = hiltViewModel()
) {
    val uiState by viewModel.listUiState.collectAsState()
    var search by remember { mutableStateOf("") }
    var selectedKategori by remember { mutableStateOf("Semua") }
    val listState = rememberLazyListState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

    LaunchedEffect(lifecycleState) {
        if (lifecycleState == androidx.lifecycle.Lifecycle.State.RESUMED) {
            viewModel.getAllWisata(search = search, kategori = selectedKategori, refresh = true)
        }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null &&
                    lastVisibleItem.index >= listState.layoutInfo.totalItemsCount - 3
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && !uiState.isLoading && uiState.hasMore) {
            viewModel.getAllWisata(
                search = search,
                kategori = selectedKategori
            )
        }
    }

    Scaffold(
        topBar = { TopAppBarComponent(title = "Daftar Wisata") },
        bottomBar = { BottomNavComponent(navController = navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(RouteHelper.WisataAdd.route) }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Wisata")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = {
                    search = it
                    viewModel.getAllWisata(search = it, kategori = selectedKategori, refresh = true)
                },
                placeholder = { Text("Cari wisata...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(getKategoriList()) { kategori ->
                    FilterChip(
                        selected = selectedKategori == kategori,
                        onClick = {
                            selectedKategori = kategori
                            viewModel.getAllWisata(
                                search = search,
                                kategori = kategori,
                                refresh = true
                            )
                        },
                        label = { Text(kategori) }
                    )
                }
            }

            if (uiState.wisataList.isEmpty() && !uiState.isLoading) {
                StatusCard(message = "Belum ada data wisata")
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.wisataList) { wisata ->
                        WisataCard(
                            wisata = wisata,
                            onClick = {
                                navController.navigate(
                                    RouteHelper.WisataDetail.createRoute(wisata.id)
                                )
                            }
                        )
                    }

                    if (uiState.isLoading) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}