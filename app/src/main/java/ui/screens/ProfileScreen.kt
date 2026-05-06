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
import androidx.activity.compose.BackHandler
import com.example.mygymbroapp.ui.screens.GymThemeBackground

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
    var gender by remember { mutableStateOf(profile.gender) }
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
    var isCedulaVerified by remember { mutableStateOf(profile.idNumber.isNotBlank()) }
    var isVerifyingCedula by remember { mutableStateOf(false) }
    var cedulaVerificationError by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var hasUnsavedChanges by remember { mutableStateOf(false) }
    var autoSaveMessage by remember { mutableStateOf<String?>(null) }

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

    fun autoSaveProfile() {
        if (!isCedulaVerified) return
        if (!hasUnsavedChanges) return
        if (idNumber.isBlank() || nickname.isBlank()) return

        viewModel.updateUserProfile(
            idNumber = idNumber,
            name = name,
            nickname = nickname,
            imageUri = selectedImageUri,
            bodyWeight = bodyWeight,
            height = height,
            goal = goal,
            gender = gender,
            gymId = profile.gymId,
            gymName = profile.gymName,
            gymPrimaryColorHex = profile.gymPrimaryColorHex,
            assignedRoutineId = profile.assignedRoutineId,
            assignedRoutineName = profile.assignedRoutineName,
            updatedAt = System.currentTimeMillis()
        )

        viewModel.saveUserProfileToFirestore()
        hasUnsavedChanges = false
        autoSaveMessage = "✅ Perfil guardado automáticamente"

        coroutineScope.launch {
            delay(3000)
            autoSaveMessage = null
        }
    }

    fun verifyCedula() {
        val cedula = idNumber.trim()
        if (cedula.isBlank()) {
            cedulaVerificationError = "⚠️ Ingresa tu cédula para continuar."
            return
        }

        isVerifyingCedula = true
        cedulaVerificationError = null

        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        val currentGymId = profile.gymId.ifBlank { viewModel.userProfile.gymId }

        db.collection("user_profiles")
            .document(cedula)
            .get()
            .addOnSuccessListener { document ->
                isVerifyingCedula = false

                if (!document.exists()) {
                    cedulaVerificationError = "Tu cédula aún no está registrada. Habla con tu gimnasio para que te activen el acceso."
                    isCedulaVerified = false
                    return@addOnSuccessListener
                }

                val docGymId = document.getString("gymId") ?: ""
                val membershipStatus = document.getString("membershipStatus") ?: ""
                val membershipEndDate = document.getTimestamp("membershipEndDate")?.toDate()
                val now = java.util.Date()

                val isMembershipActive = membershipStatus == "active" &&
                    membershipEndDate != null &&
                    membershipEndDate.after(now)

                if (docGymId != currentGymId) {
                    cedulaVerificationError = "Tu cédula aún no está registrada. Habla con tu gimnasio para que te activen el acceso."
                    isCedulaVerified = false
                    return@addOnSuccessListener
                }

                if (!isMembershipActive) {
                    cedulaVerificationError = "⚠️ Tu membresía no está activa. Contacta al administrador para renovarla."
                    isCedulaVerified = false
                    return@addOnSuccessListener
                }

                isCedulaVerified = true
                cedulaVerificationError = null
                hasUnsavedChanges = true
                coroutineScope.launch {
                    delay(500)
                    autoSaveProfile()
                }
            }
            .addOnFailureListener {
                isVerifyingCedula = false
                cedulaVerificationError = "⚠️ No se pudo verificar tu cédula. Intenta de nuevo."
                isCedulaVerified = false
            }
    }

    LaunchedEffect(name, nickname, bodyWeight, height, goal) {
        if (!isCedulaVerified) return@LaunchedEffect
        if (!hasUnsavedChanges) return@LaunchedEffect
        val job = launch {
            delay(3000)
            if (isCedulaVerified && hasUnsavedChanges) {
                autoSaveProfile()
            }
        }
        job.invokeOnCompletion { }
    }

    BackHandler(enabled = hasUnsavedChanges) {
        autoSaveProfile()
        onSave()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GymThemeBackground(
            primaryColor = viewModel.userProfile.gymPrimaryColorHex,
            secondaryColor = viewModel.userProfile.gymSecondaryColorHex,
            tertiaryColor = viewModel.userProfile.gymTertiaryColorHex,
            themeStyle = viewModel.userProfile.gymThemeStyle
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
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
            onValueChange = {
                idNumber = it
                isCedulaVerified = false
                cedulaVerificationError = null
            },
            label = { Text("Cédula") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isCedulaVerified
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (!isCedulaVerified) {
            Button(
                onClick = { verifyCedula() },
                enabled = idNumber.isNotBlank() && !isVerifyingCedula,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text(if (isVerifyingCedula) "Verificando..." else "Verificar cédula")
            }

            cedulaVerificationError?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    color = Color.Yellow,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Text(
                text = "✅ Cédula verificada",
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = name,
            onValueChange = {
                name = it
                hasUnsavedChanges = true
            },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            enabled = isCedulaVerified
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = nickname,
            onValueChange = {
                nickname = it
                hasUnsavedChanges = true
            },
            label = { Text("Nombre Formal") },
            modifier = Modifier.fillMaxWidth(),
            enabled = isCedulaVerified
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
            onValueChange = {
                bodyWeight = it
                hasUnsavedChanges = true
            },
            label = { Text("Peso corporal (kg)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = isCedulaVerified
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = height,
            onValueChange = {
                height = it
                hasUnsavedChanges = true
            },
            label = { Text("Altura (cm)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = isCedulaVerified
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
                enabled = isCedulaVerified,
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
                            hasUnsavedChanges = true
                            goalExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Género",
            color = Color.White,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    gender = "Hombre"
                    hasUnsavedChanges = true
                },
                modifier = Modifier.weight(1f),
                enabled = isCedulaVerified,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (gender == "Hombre") Color.Black else Color(0xFF9E9E9E),
                    contentColor = Color.White
                )
            ) {
                Text("Hombre")
            }

            Button(
                onClick = {
                    gender = "Mujer"
                    hasUnsavedChanges = true
                },
                modifier = Modifier.weight(1f),
                enabled = isCedulaVerified,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (gender == "Mujer") Color.Black else Color(0xFF9E9E9E),
                    contentColor = Color.White
                )
            ) {
                Text("Mujer")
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

        Spacer(modifier = Modifier.height(24.dp))

        if (!viewModel.isUserLoggedIn) {
            Text(
                text = "Cuenta",
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            TextField(
                value = authEmail,
                onValueChange = { authEmail = it },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                enabled = isCedulaVerified
            )

            Spacer(modifier = Modifier.height(12.dp))

            TextField(
                value = authPassword,
                onValueChange = { authPassword = it },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                enabled = isCedulaVerified
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (viewModel.isAuthLoading) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
            }

            viewModel.authErrorMessage?.let { error ->
                Text(text = error, color = Color.Yellow, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
            }

            viewModel.authSuccessMessage?.let { success ->
                Text(text = success, color = Color.White, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    viewModel.registerUser(email = authEmail, password = authPassword)
                },
                enabled = isCedulaVerified,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text("Crear cuenta")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    viewModel.loginUser(email = authEmail, password = authPassword)
                },
                enabled = isCedulaVerified,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text("Iniciar sesión")
            }

        } else {
            if (viewModel.isUserLoggedIn) {
                Text(
                    text = "Sesión activa: ${viewModel.currentUserEmail ?: ""}",
                    color = Color.White
                )
            } else {
                Text(
                    text = "Sesión cerrada correctamente.",
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    viewModel.logoutUser()
                    authPassword = ""
                    authEmail = ""
                    idNumber = ""
                    name = ""
                    nickname = ""
                    selectedImageUri = null
                    bodyWeight = ""
                    height = ""
                    goal = ""
                    isCedulaVerified = false
                    cedulaVerificationError = null
                },
                enabled = isCedulaVerified,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.DarkGray,
                    contentColor = Color.White
                )
            ) {
                Text("Cerrar sesión")
            }
        }

        autoSaveMessage?.let { message ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (isFormValid && isCedulaVerified) {
                    viewModel.updateUserProfile(
                        idNumber = idNumber,
                        name = name,
                        nickname = nickname,
                        imageUri = selectedImageUri,
                        bodyWeight = bodyWeight,
                        height = height,
                        goal = goal,
                        gender = gender,
                        gymId = profile.gymId,
                        gymName = profile.gymName,
                        gymPrimaryColorHex = profile.gymPrimaryColorHex,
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
            enabled = isFormValid && isCedulaVerified,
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
}