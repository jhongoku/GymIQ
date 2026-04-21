package com.example.mygymbroapp.ui.screens
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mygymbroapp.GymViewModel
import android.graphics.Color.parseColor

private fun parseGymColorOrDefault(colorHex: String): Color {
    return try {
        if (colorHex.isBlank()) {
            Color(0xFF1976D2) // fallback seguro actual
        } else {
            Color(parseColor(colorHex))
        }
    } catch (e: Exception) {
        Color(0xFF1976D2)
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: GymViewModel,
    onSave: () -> Unit
) {

    val profile = viewModel.userProfile
    val gymColor = parseGymColorOrDefault(profile.gymPrimaryColorHex)

    var idNumber by remember { mutableStateOf(profile.idNumber) }
    var name by remember { mutableStateOf(profile.name) }
    var nickname by remember { mutableStateOf(profile.nickname) }
    var selectedImageUri by remember { mutableStateOf(profile.imageUri) }
    var bodyWeight by remember { mutableStateOf(profile.bodyWeight) }
    var height by remember { mutableStateOf(profile.height) }
    var goal by remember { mutableStateOf(profile.goal) }
    var authEmail by remember {
        mutableStateOf(
            viewModel.currentUserEmail ?: ""
        )
    }
    var authPassword by remember { mutableStateOf("") }
    LaunchedEffect(viewModel.currentUserEmail) {
        if (!viewModel.currentUserEmail.isNullOrBlank()) {
            authEmail = viewModel.currentUserEmail ?: ""
        }
    }

    val goalOptions = listOf(
        "Hipertrofia",
        "Fuerza",
        "Resistencia",
        "Recomposición corporal"
    )
    var goalExpanded by remember { mutableStateOf(false) }

    val isIdNumberValid = idNumber.isNotBlank()
    val isNicknameValid = nickname.isNotBlank()

    val idNumberError = if (!isIdNumberValid) "Ingresa tu cédula" else ""
    val nicknameError = if (!isNicknameValid) "Ingresa tu nombre formal" else ""

    val isFormValid = isIdNumberValid && isNicknameValid

    var showSuccessMessage by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                e.printStackTrace()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            selectedImageUri = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gymColor)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Perfil de usuario",
            color = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        val profileBitmap = remember(selectedImageUri) {
            selectedImageUri?.let { uriString ->
                try {
                    val uri = Uri.parse(uriString)
                    context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                    }
                } catch (e: SecurityException) {
                    null
                } catch (e: Exception) {
                    null
                }
            }
        }

        if (profileBitmap != null) {
            Image(
                bitmap = profileBitmap,
                contentDescription = "Foto de perfil",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (nickname.isNotBlank()) {
                        nickname.take(1).uppercase()
                    } else {
                        "?"
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                imagePickerLauncher.launch(arrayOf("image/*"))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Seleccionar foto")
        }

        Spacer(modifier = Modifier.height(24.dp))

        TextField(
            value = idNumber,
            onValueChange = { idNumber = it },
            label = { Text("Cédula") },
            modifier = Modifier.fillMaxWidth()
        )

        if (idNumber.isBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = idNumberError,
                color = Color.Red,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = nickname,
            onValueChange = { nickname = it },
            label = { Text("Nombre Formal") },
            modifier = Modifier.fillMaxWidth()
        )

        if (nickname.isBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = nicknameError,
                color = Color.Red,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = bodyWeight,
            onValueChange = { bodyWeight = it },
            label = { Text("Peso corporal (kg)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = height,
            onValueChange = { height = it },
            label = { Text("Altura (cm)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = goalExpanded,
            onExpandedChange = { goalExpanded = !goalExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = goal,
                onValueChange = {},
                readOnly = true,
                label = { Text("Objetivo", color = Color.Black) },
                placeholder = { Text("Selecciona un objetivo") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = goalExpanded)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Black,
                    focusedLabelColor = Color.DarkGray,
                    unfocusedLabelColor = Color.DarkGray,
                    cursorColor = Color.Black
                ),
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            DropdownMenu(
                expanded = goalExpanded,
                onDismissRequest = { goalExpanded = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                goalOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            goal = option
                            goalExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        val recommendationText = when (goal) {
            "Hipertrofia" -> "💪 Prioriza volumen progresivo y buena recuperación"
            "Fuerza" -> "🏋️ Enfócate en cargas altas y técnica correcta"
            "Resistencia" -> "🔥 Trabaja más repeticiones y descansos controlados"
            "Recomposición corporal" -> "⚖️ Combina fuerza, constancia y control nutricional"
            else -> null
        }

        if (recommendationText != null) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Recomendación:",
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = recommendationText,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Prueba Firebase Auth",
            color = Color.White
        )

        Spacer(modifier = Modifier.height(12.dp))

        TextField(
            value = authEmail,
            onValueChange = { authEmail = it },
            label = { Text("Correo para login") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = authPassword,
            onValueChange = { authPassword = it },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (viewModel.isUserLoggedIn) {
                "Sesión actual: ${viewModel.currentUserEmail ?: "sin correo"}"
            } else {
                "Sesión actual: sin iniciar"
            },
            color = Color.White
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (viewModel.isAuthLoading) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
        }

        viewModel.authErrorMessage?.let { error ->
            Text(
                text = error,
                color = Color.Yellow,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        viewModel.authSuccessMessage?.let { success ->
            Text(
                text = success,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                viewModel.registerUser(
                    email = authEmail,
                    password = authPassword
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Registrar usuario de prueba")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.loginUser(
                    email = authEmail,
                    password = authPassword
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Iniciar sesión")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.logoutUser()
                authPassword = ""
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.DarkGray,
                contentColor = Color.White
            )
        ) {
            Text("Cerrar sesión")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.clearAuthMessages()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Gray,
                contentColor = Color.White
            )
        ) {
            Text("Limpiar mensajes de auth")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (isFormValid) {
                    viewModel.updateUserProfile(
                        idNumber = idNumber,
                        name = name,
                        nickname = nickname,
                        imageUri = selectedImageUri,
                        bodyWeight = bodyWeight,
                        height = height,
                        goal = goal,
                        gymId = profile.gymId,
                        gymName = profile.gymName,
                        gymPrimaryColorHex = profile.gymPrimaryColorHex,
                        // 🔥 FASE 6.6: Mantener la rutina intacta al editar el perfil
                        assignedRoutineId = profile.assignedRoutineId,
                        assignedRoutineName = profile.assignedRoutineName,
                        updatedAt = System.currentTimeMillis()
                    )

                    showSuccessMessage = true

                    coroutineScope.launch {
                        delay(1200)
                        onSave()
                        showSuccessMessage = false
                    }
                }
            },
            enabled = isFormValid,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Guardar perfil")
        }

        if (showSuccessMessage) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Perfil guardado correctamente",
                color = Color.White
            )
        }
    }
}