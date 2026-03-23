package org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import org.delcom.pam_2026_ifs23042_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23042_proyek1_fe.prefs.AuthTokenPref
import org.delcom.pam_2026_ifs23042_proyek1_fe.prefs.ThemePref
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.BottomNavComponent
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.CustomSnackbar
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.LoadingUI
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.components.TopAppBarComponent
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.viewmodels.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    themePref: ThemePref,
    userViewModel: UserViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val userUiState by userViewModel.uiState.collectAsState()
    val authUiState by authViewModel.uiState.collectAsState()
    val authTokenPref = AuthTokenPref(context)
    val authToken by authTokenPref.authToken.collectAsState(initial = "")
    val snackbarHostState = remember { SnackbarHostState() }
    val isDarkMode by themePref.isDarkMode.collectAsState(initial = false)
    val scope = rememberCoroutineScope()

    var showEditProfileSheet by remember { mutableStateOf(false) }
    var showChangePasswordSheet by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    val editProfileSheetState = rememberModalBottomSheetState()
    val changePasswordSheetState = rememberModalBottomSheetState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { userViewModel.updatePhoto(context, it) }
    }

    LaunchedEffect(Unit) {
        userViewModel.getMe()
    }

    LaunchedEffect(userUiState.user) {
        userUiState.user?.let {
            name = it.name
            email = it.email
        }
    }

    LaunchedEffect(key1 = userUiState.isSuccess) {
        if (userUiState.isSuccess) {
            snackbarHostState.showSnackbar("Berhasil diperbarui!")
            userViewModel.resetState()
            userViewModel.getMe()
            showEditProfileSheet = false
            showChangePasswordSheet = false
        }
    }

    LaunchedEffect(userUiState.errorMessage) {
        if (userUiState.errorMessage.isNotEmpty()) {
            snackbarHostState.showSnackbar(userUiState.errorMessage)
            userViewModel.resetState()
        }
    }

    LaunchedEffect(authUiState.isSuccess) {
        if (authUiState.isSuccess) {
            navController.navigate(RouteHelper.Login.route) {
                popUpTo(0) { inclusive = true }
            }
            authViewModel.resetState()
        }
    }

    Scaffold(
        topBar = { TopAppBarComponent(title = "Profil") },
        bottomBar = { BottomNavComponent(navController = navController) },
        snackbarHost = { CustomSnackbar(snackbarHostState) }
    ) { paddingValues ->
        if (userUiState.isLoading && userUiState.user == null) {
            LoadingUI()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Foto Profil
                Box(contentAlignment = Alignment.BottomEnd) {
                    if (userUiState.user?.urlPhoto?.isNotEmpty() == true) {
                        AsyncImage(
                            model = userUiState.user!!.urlPhoto,
                            contentDescription = "Foto Profil",
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(60.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { photoPickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = "Ganti Foto",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = userUiState.user?.name ?: "",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = userUiState.user?.email ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(32.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                // Toggle Dark Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isDarkMode) "Mode Gelap" else "Mode Terang",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { isDark ->
                            scope.launch {
                                themePref.setDarkMode(isDark)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { showEditProfileSheet = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Edit Profil")
                }
                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { showChangePasswordSheet = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ganti Kata Sandi")
                }
                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { authViewModel.logout(authToken) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    enabled = !authUiState.isLoading
                ) {
                    if (authUiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            color = MaterialTheme.colorScheme.onError
                        )
                    } else {
                        Text("Keluar")
                    }
                }
            }
        }
    }

    if (showEditProfileSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEditProfileSheet = false },
            sheetState = editProfileSheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Edit Profil",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Button(
                    onClick = { userViewModel.updateProfile(name, email) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !userUiState.isLoading
                ) {
                    if (userUiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Simpan")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showChangePasswordSheet) {
        ModalBottomSheet(
            onDismissRequest = { showChangePasswordSheet = false },
            sheetState = changePasswordSheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ganti Kata Sandi",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = { oldPassword = it },
                    label = { Text("Kata Sandi Lama") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Kata Sandi Baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Button(
                    onClick = { userViewModel.changePassword(oldPassword, newPassword) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !userUiState.isLoading
                ) {
                    if (userUiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Simpan")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}