package com.example.mygymbroapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mygymbroapp.R
import com.example.mygymbroapp.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import android.content.SharedPreferences



class GymViewModel : ViewModel() {
    enum class Trend {
        UP, DOWN, SAME
    }

    data class AnalysisResult(
        val weightTrend: Trend,
        val repsTrend: Trend,
        val message: String,
        val score: Int,
        val level: String,
        val insight: String
    )

    fun analyzeProgress(data: List<Triple<Long, Float, Int>>): AnalysisResult {

        if (data.size < 2) {
            return AnalysisResult(
                Trend.SAME,
                Trend.SAME,
                "No hay suficientes datos",
                0,
                "Sin datos",
                "Entrena al menos dos veces para obtener análisis inteligente."
            )
        }

        // 🔥 ANÁLISIS MULTI-SESIÓN

        val weights = data.map { it.second }
        val reps = data.map { it.third }

// 📊 PROMEDIOS
        val avgWeight = weights.average()
        val avgReps = reps.average()

// 📈 DIFERENCIA TOTAL
        val weightDiff = weights.last() - weights.first()
        val repsDiff = reps.last() - reps.first()

// 📉 DETECCIÓN DE TENDENCIA REAL
        val weightTrend = when {
            weightDiff > 0 -> Trend.UP
            weightDiff < 0 -> Trend.DOWN
            else -> Trend.SAME
        }

        val repsTrend = when {
            repsDiff > 0 -> Trend.UP
            repsDiff < 0 -> Trend.DOWN
            else -> Trend.SAME
        }

// 🔁 CONSISTENCIA (si sube o baja constantemente)
        // 🔁 CONSISTENCIA REAL (peso + reps)
        val isWeightIncreasing = weights.zipWithNext().all { it.second >= it.first }
        val isWeightDecreasing = weights.zipWithNext().all { it.second <= it.first }

        val isRepsIncreasing = reps.zipWithNext().all { it.second >= it.first }
        val isRepsDecreasing = reps.zipWithNext().all { it.second <= it.first }

// 💀 DETECCIÓN CLAVE
        val isRealProgress = isWeightIncreasing && (isRepsIncreasing || reps.last() >= reps.first())
        val isFatigue = isWeightDecreasing && isRepsDecreasing
        val isOverload = isWeightIncreasing && isRepsDecreasing

// 🧠 MENSAJES INTELIGENTES
        val message = when {

            // ⚠️ PRIORIDAD 1 — SOBRECARGA (CRÍTICO)
            isOverload ->
                "Estás aumentando peso pero perdiendo repeticiones.\n" +
                        "Esto indica una sobrecarga progresiva.\n" +
                        "Reduce ligeramente el peso y estabiliza antes de seguir subiendo."

            // 🚨 PRIORIDAD 2 — FATIGA
            isFatigue ->
                "Tu rendimiento está disminuyendo de forma progresiva.\n" +
                        "Esto indica fatiga acumulada.\n" +
                        "Considera descansar o reducir la intensidad temporalmente."

            // 💀 PRIORIDAD 3 — PROGRESO REAL
            isRealProgress ->
                "Estás progresando de forma consistente en las últimas sesiones.\n" +
                        "Tu fuerza está aumentando de manera sólida.\n" +
                        "Sigue así, este es el mejor tipo de progreso."

            // 🚨 ESTANCAMIENTO
            weightTrend == Trend.SAME && repsTrend == Trend.SAME && data.size >= 3 ->
                "No hay cambios en múltiples sesiones.\n" +
                        "Esto indica estancamiento.\n" +
                        "Es momento de variar carga o repeticiones."

            // 💪 PROGRESO GENERAL
            weightTrend == Trend.UP || repsTrend == Trend.UP ->
                "Hay señales de mejora en tu rendimiento.\n" +
                        "Sigue progresando de forma controlada."

            else ->
                "Tu rendimiento se mantiene estable.\n" +
                        "Intenta aumentar ligeramente la intensidad en tu próxima sesión."
        }

        // 🧠 SCORE DE RENDIMIENTO
        var score = 70

        if (isRealProgress) score += 20
        if (isFatigue) score -= 25
        if (isOverload) score -= 15

        if (weightTrend == Trend.UP) score += 5
        if (repsTrend == Trend.UP) score += 5

// límites
        if (score > 100) score = 100
        if (score < 0) score = 0

// 🏷️ NIVEL
        val level = when {
            score >= 85 -> "Excelente"
            score >= 70 -> "Bueno"
            score >= 55 -> "Regular"
            else -> "Bajo"
        }
        // 🧠 INSIGHTS INTELIGENTES
        val insight = when {

            isOverload ->
                "Estás intentando aumentar peso demasiado rápido.\n" +
                        "Primero consolida repeticiones antes de seguir progresando."

            isFatigue ->
                "Tu rendimiento indica fatiga acumulada.\n" +
                        "Podrías beneficiarte de más descanso o una semana ligera."

            isRealProgress ->
                "Tu progreso es sólido y sostenible.\n" +
                        "Este es el enfoque correcto para ganar fuerza a largo plazo."

            weightTrend == Trend.SAME && repsTrend == Trend.SAME ->
                "Tu cuerpo ya se adaptó a este estímulo.\n" +
                        "Necesitas un nuevo desafío para seguir mejorando."

            else ->
                "Tu rendimiento es estable.\n" +
                        "Puedes ajustar ligeramente la intensidad para mejorar."
        }

        return AnalysisResult(weightTrend, repsTrend, message, score, level, insight)
    }

    val appConfig = AppConfig(
        appName = "GymIQ",
        defaultLogoRes = R.drawable.ic_launcher_foreground,
        defaultPrimaryColorHex = "#000000"
    )
    // 🔥 CATÁLOGO MUSCULAR — Preparado para reemplazar por lectura Firestore a futuro
    var muscleStationCatalog by mutableStateOf<Map<String, List<String>>>(
        mapOf(
            "Pecho" to listOf("Banco Plano","Banco Inclinado","Banco Declinado","Contractora de pecho","Peso corporal"),
            "Cuello" to listOf("Lastre","Peso corporal"),
            "Deltoides" to listOf("Polea Multipower","Mancuerna","Barra","Maquina Smith","Hammer"),
            "Hombro" to listOf("Polea Multipower","Mancuerna","Barra","Maquina Smith","Hammer"),
            "Biceps" to listOf("Mancuerna","Polea Multipower","Banco Predicador","Maquina Predicador"),
            "Triceps" to listOf("Mancuerna","Polea Multipower","Maq.Triceps Frontal","Maq.triceps Sobre la Cabeza"),
            "Antebrazo" to listOf("Barra","Mancuerna"),
            "Abdomen" to listOf("Ab Wheel","Polea Multipower","Maquina Abdominales","Banco Declinado","Balon Suizo","Peso corporal"),
            "Espalda" to listOf("Hammer","Estacion de Dominadas","Maq Dominadas Asistidas","Barra","Banda Elastica","Peso corporal"),
            "Gluteo" to listOf("Hip Thrust","Maq.Patada de gluteo de pie","Maq.Patada de gluteo arrodillado","Banco","Peso Corporal"),
            "Cuadriceps" to listOf("Sentadilla Pendulo","Prensa de 45","Extensor","Smith","Haka","Prensa Pendular","Prensa Unilateral","Prensa Horizontal"),
            "Abductor" to listOf("Maquina"),
            "Aductor" to listOf("Maquina"),
            "Femoral" to listOf("Estacion Femoral de Pie","Estacion Femoral de Sentado","Estacion Femoral de Tumbado","Curl Nordico"),
            "Gemelos" to listOf("Elevacion Gemelos de Pie","Elevacion Gemelos de Sentado")
        )
    )
        private set
    // 🔐 MONETIZACIÓN — ESTADO PREMIUM (FASE 4.3)
    var isPremiumUser by mutableStateOf(false)
        private set

    fun activatePremium() {
        isPremiumUser = true
    }

    fun deactivatePremium() {
        isPremiumUser = false
    }
    var userProfile by mutableStateOf(UserProfile())
        private set

    var gymStories by mutableStateOf<List<GymStory>>(emptyList())
        private set

    var gymNotices by mutableStateOf<List<GymNotice>>(emptyList())
        private set

    var gymStoriesReactions by mutableStateOf<Map<String, Map<String, Int>>>(emptyMap())
        private set

    var gymStoriesUserReactions by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    var gymRanking by mutableStateOf<List<RankingEntry>>(emptyList())
        private set

    var timeline = mutableStateListOf<WeekEvent>()
        private set
    var workoutHistory = mutableStateListOf<CompletedWorkout>()
        private set
    var activeWorkout: ActiveWorkout? by mutableStateOf(null)
        private set
    var selectedDay: Int by mutableStateOf(0)
    private val gson = Gson()
    // 🔥 FIREBASE BASE — FASE 6.3 / PASO 2
    // Solo prepara acceso mínimo y seguro.
    // Todavía NO se usa para login, lectura ni escritura real.
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    // 🔐 AUTH BASE — FASE 6.3
    // Estado mínimo y seguro para autenticación por email/password.
    var isAuthLoading by mutableStateOf(false)
        private set

    var authErrorMessage by mutableStateOf<String?>(null)
        private set

    var authSuccessMessage by mutableStateOf<String?>(null)
        private set

    val currentUserEmail: String?
        get() = firebaseAuth.currentUser?.email

    val isUserLoggedIn: Boolean
        get() = firebaseAuth.currentUser != null

    var userRole by mutableStateOf<String?>(null)
        private set

    var userGymId by mutableStateOf<String?>(null)
        private set
    private val currentAppGymId: String
        get() = _resolveCurrentGymId()

    private fun _resolveCurrentGymId(): String {
        return userProfile.gymId.ifBlank { userGymId.orEmpty() }
    }
    private val defaultAppUserRole = "member"

    private fun normalizeRole(role: String?): String? {
        return role?.trim()?.lowercase()
    }

    private fun normalizeGymId(gymId: String?): String? {
        return gymId?.trim()
    }

    fun isCurrentUserFromThisAppGym(): Boolean {
        return normalizeGymId(userGymId) == currentAppGymId
    }

    fun isCurrentUserMember(): Boolean {
        return normalizeRole(userRole) == defaultAppUserRole
    }
    fun isCurrentUserGymAdmin(): Boolean {
        return normalizeRole(userRole) == "gym_admin"
    }

    fun isCurrentUserSuperAdmin(): Boolean {
        return normalizeRole(userRole) == "super_admin"
    }

    fun canCurrentUserManageGymContent(): Boolean {
        return isCurrentUserGymAdmin() || isCurrentUserSuperAdmin()
    }

    fun canCurrentUserAccessAdminFeatures(): Boolean {
        return isCurrentUserSuperAdmin()
    }
    fun canCurrentUserUseCurrentGymApp(): Boolean {
        val currentUid = firebaseAuth.currentUser?.uid

        if (currentUid.isNullOrBlank()) {
            return true
        }

        return isCurrentUserFromThisAppGym()
    }

    fun getCurrentAccessSummary(): String {
        return "ACCESS ROLE CHECK: " +
                "member=${isCurrentUserMember()} " +
                "gymAdmin=${isCurrentUserGymAdmin()} " +
                "superAdmin=${isCurrentUserSuperAdmin()} " +
                "sameGym=${isCurrentUserFromThisAppGym()} " +
                "canUseApp=${canCurrentUserUseCurrentGymApp()} " +
                "canManageGymContent=${canCurrentUserManageGymContent()} " +
                "canAccessAdminFeatures=${canCurrentUserAccessAdminFeatures()}"
    }
    fun canStartTrainingInCurrentApp(): Boolean {
        val currentUid = firebaseAuth.currentUser?.uid

        if (currentUid.isNullOrBlank()) {
            return true
        }

        val normalizedGymId = normalizeGymId(userGymId)
        val profileGymId = normalizeGymId(userProfile.gymId)

        return normalizedGymId.isNullOrBlank() ||
               normalizedGymId == currentAppGymId ||
               profileGymId == normalizedGymId
    }

    var onboardingGym by mutableStateOf<Map<String, String>?>(null)
        private set

    var isSearchingGym by mutableStateOf(false)
        private set

    var gymSearchError by mutableStateOf<String?>(null)
        private set

    fun searchGymByCode(
        code: String,
        onSuccess: (Map<String, String>) -> Unit,
        onError: (String) -> Unit
    ) {
        val safeCode = code.trim().uppercase()

        if (safeCode.isBlank()) {
            gymSearchError = "Ingresa un código válido."
            onError("Ingresa un código válido.")
            return
        }

        isSearchingGym = true
        gymSearchError = null

        firestore.collection("gyms")
            .whereEqualTo("gymCode", safeCode)
            .get()
            .addOnSuccessListener { documents ->
                isSearchingGym = false
                if (documents.isEmpty) {
                    gymSearchError = "No se encontró ningún gimnasio con ese código."
                    onError("No se encontró ningún gimnasio con ese código.")
                } else {
                    val doc = documents.documents[0]
                    val gymData = mapOf(
                        "gymId" to doc.id,
                        "gymName" to (doc.getString("name") ?: ""),
                        "gymPrimaryColorHex" to (doc.getString("primaryColor") ?: "#D32F2F"),
                        "gymLogoUrl" to (doc.getString("logoUrl") ?: "")
                    )
                    onboardingGym = gymData
                    onSuccess(gymData)
                }
            }
            .addOnFailureListener { e ->
                isSearchingGym = false
                gymSearchError = "Error al buscar el gimnasio."
                onError("Error al buscar el gimnasio.")
            }
    }

    fun clearGymSearch() {
        onboardingGym = null
        gymSearchError = null
    }

    fun getCurrentAppGymName(): String {
        return userProfile.gymName.ifBlank { "" }
    }

    fun getCurrentAppGymPrimaryColorHex(): String {
        return userProfile.gymPrimaryColorHex.ifBlank { "#D32F2F" }
    }
    fun shouldForceCurrentAppGymOnProfileSave(): Boolean {
        val currentUid = firebaseAuth.currentUser?.uid

        if (currentUid.isNullOrBlank()) {
            return false
        }

        val normalizedGymId = normalizeGymId(userGymId)

        return normalizedGymId == currentAppGymId
    }
    private fun shouldForceCurrentAppGymOnProfileRead(): Boolean {
        val currentUid = firebaseAuth.currentUser?.uid

        if (currentUid.isNullOrBlank()) {
            return false
        }

        val normalizedGymId = normalizeGymId(userGymId)

        return normalizedGymId == currentAppGymId
    }

    private fun alignProfileToCurrentAppGym(profile: UserProfile): UserProfile {
        return profile.copy(
            gymId = currentAppGymId,
            gymName = getCurrentAppGymName(),
            gymPrimaryColorHex = getCurrentAppGymPrimaryColorHex()
        )
    }

    init {
        loadCurrentUserAccessData()
    }


    // 🔐 AUTH BASE — FASE 6.3
    // Registro básico con email y contraseña.
    fun registerUser(
        email: String,
        password: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val safeEmail = email.trim()
        val safePassword = password.trim()

        if (safeEmail.isBlank()) {
            val message = "El correo no puede estar vacío."
            authErrorMessage = message
            authSuccessMessage = null
            onError(message)
            return
        }

        if (safePassword.length < 6) {
            val message = "La contraseña debe tener al menos 6 caracteres."
            authErrorMessage = message
            authSuccessMessage = null
            onError(message)
            return
        }

        isAuthLoading = true
        authErrorMessage = null
        authSuccessMessage = null

        firebaseAuth
            .createUserWithEmailAndPassword(safeEmail, safePassword)
            .addOnCompleteListener { task ->
                isAuthLoading = false

                if (task.isSuccessful) {

                    val firebaseUser = firebaseAuth.currentUser

                    if (firebaseUser != null) {

                        val uid = firebaseUser.uid
                        val email = firebaseUser.email ?: ""

                        val profileGymId = userProfile.gymId.ifBlank { currentAppGymId }

                        val userData = hashMapOf(
                            "email" to email,
                            "role" to defaultAppUserRole,
                            "gymId" to profileGymId,
                            "createdAt" to System.currentTimeMillis()
                        )

                        firestore.collection("users")
                            .document(uid)
                            .set(userData, SetOptions.merge())
                            .addOnSuccessListener {
                                println("FIREBASE USER OK: Usuario SaaS creado correctamente")

                                loadUserAccessDataFromFirestore(uid) {
                                    authSuccessMessage = "Usuario registrado correctamente."
                                    authErrorMessage = null
                                    onSuccess()
                                }
                            }
                            .addOnFailureListener { e ->
                                println("FIREBASE USER ERROR: ${e.message}")

                                authErrorMessage = "Registro OK pero fallo guardado en Firestore"
                                authSuccessMessage = null
                                onError(e.message ?: "Error desconocido")
                            }

                    } else {
                        authErrorMessage = "Usuario creado pero sin UID"
                        authSuccessMessage = null
                        onError("Error interno de Firebase")
                    }
                } else {
                    val message = task.exception?.message ?: "No se pudo registrar el usuario."
                    authErrorMessage = message
                    authSuccessMessage = null
                    onError(message)
                }
            }
    }

    // 🔐 AUTH BASE — FASE 6.3
    // Inicio de sesión básico con email y contraseña.
    fun loginUser(
        email: String,
        password: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val safeEmail = email.trim()
        val safePassword = password.trim()

        if (safeEmail.isBlank()) {
            val message = "El correo no puede estar vacío."
            authErrorMessage = message
            authSuccessMessage = null
            onError(message)
            return
        }

        if (safePassword.isBlank()) {
            val message = "La contraseña no puede estar vacía."
            authErrorMessage = message
            authSuccessMessage = null
            onError(message)
            return
        }

        isAuthLoading = true
        authErrorMessage = null
        authSuccessMessage = null

        firebaseAuth
            .signInWithEmailAndPassword(safeEmail, safePassword)
            .addOnCompleteListener { task ->
                isAuthLoading = false

                if (task.isSuccessful) {
                    val uid = firebaseAuth.currentUser?.uid

                    if (uid != null) {
                        loadUserAccessDataFromFirestore(uid) {
                            authSuccessMessage = "Inicio de sesión correcto."
                            authErrorMessage = null
                            onSuccess()
                        }
                    } else {
                        userRole = null
                        userGymId = null
                        authSuccessMessage = "Inicio de sesión correcto."
                        authErrorMessage = null
                        onSuccess()
                    }
                } else {
                    val message = task.exception?.message ?: "No se pudo iniciar sesión."
                    authErrorMessage = message
                    authSuccessMessage = null
                    onError(message)
                }
            }
    }

    var onLogoutRequested: (() -> Unit)? = null

    // 🔐 AUTH BASE — FASE 6.3
    // Cierre de sesión básico y seguro.
    fun logoutUser() {
        firebaseAuth.signOut()
        userRole = null
        userGymId = null
        authErrorMessage = null
        authSuccessMessage = "Sesión cerrada correctamente."
        isAuthLoading = false
        userProfile = UserProfile()
        onLogoutRequested?.invoke()
    }

    fun clearAuthMessages() {
        authErrorMessage = null
        authSuccessMessage = null
    }
    private fun createMissingUserAccessDocument(
        uid: String,
        onComplete: () -> Unit = {}
    ) {
        val email = firebaseAuth.currentUser?.email ?: ""

        val userData = hashMapOf(
            "email" to email,
            "role" to defaultAppUserRole,
            "gymId" to currentAppGymId,
            "createdAt" to System.currentTimeMillis()
        )

        firestore.collection("users")
            .document(uid)
            .set(userData, SetOptions.merge())
            .addOnSuccessListener {
                println("FIREBASE ACCESS CREATE OK: users/$uid creado automáticamente")
                onComplete()
            }
            .addOnFailureListener { e ->
                println("FIREBASE ACCESS CREATE ERROR: ${e.message}")
                onComplete()
            }
    }
    private fun loadUserAccessDataFromFirestore(
        uid: String,
        onComplete: () -> Unit = {}
    ) {
        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    userRole = normalizeRole(document.getString("role"))
                    userGymId = normalizeGymId(document.getString("gymId"))
                    println("FIREBASE ACCESS OK: role=$userRole gymId=$userGymId")
                } else {
                    println("FIREBASE ACCESS WARNING: no existe documento users/$uid")

                    createMissingUserAccessDocument(uid) {
                        firestore.collection("users")
                            .document(uid)
                            .get()
                            .addOnSuccessListener { newDocument ->
                                if (newDocument.exists()) {
                                    userRole = normalizeRole(newDocument.getString("role"))
                                    userGymId = normalizeGymId(newDocument.getString("gymId"))
                                    println("FIREBASE ACCESS RECOVERED OK: role=$userRole gymId=$userGymId")
                                } else {
                                    userRole = null
                                    userGymId = null
                                    println("FIREBASE ACCESS RECOVERED WARNING: users/$uid sigue sin existir")
                                }
                                onComplete()
                            }
                            .addOnFailureListener { e ->
                                userRole = null
                                userGymId = null
                                println("FIREBASE ACCESS RECOVERED ERROR: ${e.message}")
                                onComplete()
                            }
                    }
                    return@addOnSuccessListener
                }
                onComplete()
            }
            .addOnFailureListener { e ->
                userRole = null
                userGymId = null
                println("FIREBASE ACCESS ERROR: ${e.message}")
                onComplete()
            }
    }

    fun loadCurrentUserAccessData(onComplete: () -> Unit = {}) {
        val currentUid = firebaseAuth.currentUser?.uid

        if (currentUid.isNullOrBlank()) {
            userRole = null
            userGymId = null
            onComplete()
            return
        }

        loadUserAccessDataFromFirestore(
            uid = currentUid,
            onComplete = onComplete
        )
    }

    // 🔥 FIREBASE BASE — FASE 6.3 / PASO 5
    // Guarda el perfil actual en Firestore sin reemplazar la persistencia local.
    fun saveUserProfileToFirestore() {

        val documentId = userProfile.idNumber.trim()

        if (documentId.isBlank()) {
            println("FIREBASE PROFILE ERROR: idNumber vacío, no se puede guardar el perfil.")
            return
        }

        val now = System.currentTimeMillis()

        userProfile = userProfile.copy(updatedAt = now)

        val profileData = hashMapOf(
            "idNumber" to userProfile.idNumber,
            "name" to userProfile.name,
            "nickname" to userProfile.nickname,
            "imageUri" to userProfile.imageUri,
            "bodyWeight" to userProfile.bodyWeight,
            "height" to userProfile.height,
            "goal" to userProfile.goal,
            "gender" to userProfile.gender,
            "gymId" to userProfile.gymId,
            "gymName" to userProfile.gymName,
            "gymPrimaryColorHex" to userProfile.gymPrimaryColorHex,
            "gymLogoUrl" to userProfile.gymLogoUrl,
            "updatedAt" to userProfile.updatedAt
        )

        firestore.collection("user_profiles")
            .document(documentId)
            .set(profileData, SetOptions.merge())
            .addOnSuccessListener {
                println("FIREBASE PROFILE OK: Perfil guardado correctamente para $documentId")
            }
            .addOnFailureListener { e ->
                println("FIREBASE PROFILE ERROR: ${e.message}")
            }
    }
    // 🔥 FASE 6.6: SUBIR HISTORIAL DE ENTRENAMIENTO A LA NUBE
    fun uploadTrainingSessionToFirestore(completedWorkout: CompletedWorkout) {
        val uid = firebaseAuth.currentUser?.uid ?: return
        val idNumber = userProfile.idNumber.ifBlank { uid }

        val sessionId = "session_${System.currentTimeMillis()}"

        // Estructura para que el Admin la lea fácil en React
        val trainingData = hashMapOf(
            "userId" to idNumber,
            "gymId" to userGymId,
            "dayIndex" to completedWorkout.dayIndex,
            "timestamp" to completedWorkout.timestamp,
            "score" to completedWorkout.score,
            "exercises" to completedWorkout.exercises.map { ex ->
                hashMapOf(
                    "name" to ex.name,
                    "muscleGroup" to ex.muscleGroup,
                    "station" to ex.station,
                    "sets" to ex.sets.map { s ->
                        hashMapOf("weight" to s.weight, "reps" to s.reps)
                    }
                )
            }
        )

        firestore.collection("user_training_history")
            .document(sessionId)
            .set(trainingData)
            .addOnSuccessListener {
                println("🚀 CLOUD SYNC: Sesión de entrenamiento subida a Firebase")
            }
            .addOnFailureListener { e ->
                println("❌ CLOUD SYNC ERROR: ${e.message}")
            }
    }

    fun exportTimelineToJson(): String {
        return gson.toJson(timeline)
    }
    // 🔥 FIREBASE BASE — FASE 6.3 / PASO 6
    // Lee el perfil desde Firestore sin romper el respaldo local.
    fun loadUserProfileFromFirestore(
        idNumber: String,
        sharedPreferences: SharedPreferences
    ) {
        val documentId = idNumber.trim()

        if (documentId.isBlank()) {
            println("FIREBASE PROFILE READ ERROR: idNumber vacío, no se puede leer el perfil.")
            return
        }

        firestore.collection("user_profiles")
            .document(documentId)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    println("FIREBASE PROFILE READ: No existe perfil remoto para $documentId")
                    return@addOnSuccessListener
                }

                val remoteUpdatedAt = document.getLong("updatedAt") ?: 0L
                val localUpdatedAt = userProfile.updatedAt

                // 🔥 NUEVO: Leer individualExercises desde Firestore
                val individualExercisesRaw = document.get("individualExercises") as? List<Map<String, Any>> ?: emptyList()

                val parsedIndividualExercises = individualExercisesRaw.map { exerciseMap ->

                    val name = exerciseMap["name"] as? String ?: ""

                    // 🔥 Firebase web guarda dayIndex, no day
                    val day = when (val rawDay = exerciseMap["dayIndex"] ?: exerciseMap["day"]) {
                        is Number -> rawDay.toInt()
                        else -> 0
                    }

                    val setsRaw = exerciseMap["sets"] as? List<Map<String, Any>> ?: emptyList()

                    val parsedSets = setsRaw.map { setMap ->
                        IndividualSet(
                            weight = (setMap["weight"] as? Number)?.toFloat() ?: 0f,
                            reps = (setMap["reps"] as? Number)?.toInt() ?: 0
                        )
                    }

                    IndividualExercise(
                        name = name,
                        day = day,
                        sets = parsedSets
                    )
                }

                val gymSecondaryColorHex = document.getString("secondaryColor") ?: ""
                val gymTertiaryColorHex = document.getString("tertiaryColor") ?: ""
                val gymThemeStyle = document.getString("themeStyle") ?: ""

                val rawRemoteProfile = UserProfile(
                    idNumber = document.getString("idNumber") ?: "",
                    name = document.getString("name") ?: "",
                    nickname = document.getString("nickname") ?: "",
                    imageUri = document.getString("imageUri"),
                    bodyWeight = document.getString("bodyWeight") ?: "",
                    height = document.getString("height") ?: "",
                    goal = document.getString("goal") ?: "",
                    gender = document.getString("gender") ?: "",
                    gymId = document.getString("gymId") ?: "",
                    gymName = document.getString("gymName") ?: "",
                    gymPrimaryColorHex = document.getString("gymPrimaryColorHex") ?: "",
                    gymSecondaryColorHex = gymSecondaryColorHex,
                    gymTertiaryColorHex = gymTertiaryColorHex,
                    gymThemeStyle = gymThemeStyle,
                    gymLogoUrl = document.getString("gymLogoUrl") ?: "",
                    assignedRoutineId = document.getString("assignedRoutineId") ?: "",
                    assignedRoutineName = document.getString("assignedRoutineName") ?: "",
                    individualExercises = parsedIndividualExercises,
                    updatedAt = remoteUpdatedAt,
                    rank = document.getString("rank") ?: "",
                    rankPoints = (document.getLong("rankPoints") ?: 0L).toInt(),
                    rankWarning = document.getString("rankWarning") ?: "",
                    membershipEndDate = document.getTimestamp("membershipEndDate")?.toDate()?.time,
                )

                val remoteProfile = if (shouldForceCurrentAppGymOnProfileRead()) {
                    alignProfileToCurrentAppGym(rawRemoteProfile)
                } else {
                    rawRemoteProfile
                }

                val localProfileSeemsEmpty =
                    userProfile.idNumber.isBlank() &&
                            userProfile.name.isBlank() &&
                            userProfile.nickname.isBlank()

                val shouldUseRemote =
                    remoteUpdatedAt > localUpdatedAt ||
                            (remoteUpdatedAt == 0L && localUpdatedAt == 0L && localProfileSeemsEmpty)

                if (shouldUseRemote) {
                    userProfile = remoteProfile

                    sharedPreferences.edit()
                        .putString("idNumber", remoteProfile.idNumber)
                        .putString("name", remoteProfile.name)
                        .putString("nickname", remoteProfile.nickname)
                        .putString("imageUri", remoteProfile.imageUri)
                        .putString("bodyWeight", remoteProfile.bodyWeight)
                        .putString("height", remoteProfile.height)
                        .putString("goal", remoteProfile.goal)
                        .putString("gymId", remoteProfile.gymId)
                        .putString("gymName", remoteProfile.gymName)
                        .putString("gymPrimaryColorHex", remoteProfile.gymPrimaryColorHex)
                        // 🔥 FASE 6.6: Guardar rutina en local
                        .putString("assignedRoutineId", remoteProfile.assignedRoutineId)
                        .putString("assignedRoutineName", remoteProfile.assignedRoutineName)
                        .putLong("updatedAt", remoteProfile.updatedAt)
                        .apply()

                    println("FIREBASE PROFILE READ OK: Perfil remoto aplicado para $documentId")
                } else {
                    println("FIREBASE PROFILE READ OK: Se mantiene perfil local para $documentId")
                }

                // 🔥 FASE 6.6: PARCHE DE SINCRONIZACIÓN
// Si el perfil local no se reemplaza completo por updatedAt,
// igual debemos traer la rutina asignada y los ejercicios individuales.

                var profileWasPatched = false

                if (
                    remoteProfile.assignedRoutineId.isNotBlank() &&
                    remoteProfile.assignedRoutineId != userProfile.assignedRoutineId
                ) {
                    userProfile = userProfile.copy(
                        assignedRoutineId = remoteProfile.assignedRoutineId,
                        assignedRoutineName = remoteProfile.assignedRoutineName
                    )
                    profileWasPatched = true
                }

                if (remoteProfile.individualExercises.isNotEmpty()) {
                    userProfile = userProfile.copy(
                        individualExercises = remoteProfile.individualExercises
                    )
                    profileWasPatched = true
                }

                if (remoteProfile.membershipEndDate != null) {
                    userProfile = userProfile.copy(
                        membershipEndDate = remoteProfile.membershipEndDate
                    )
                    profileWasPatched = true
                }

                if (profileWasPatched) {
                    sharedPreferences.edit()
                        .putString("assignedRoutineId", userProfile.assignedRoutineId)
                        .putString("assignedRoutineName", userProfile.assignedRoutineName)
                        .apply()

                    println("🔄 Perfil sincronizado silenciosamente desde la nube.")
                }

                if (userProfile.assignedRoutineId.isNotBlank()) {
                    fetchAndApplyAssignedRoutine()
                }
            }
            .addOnFailureListener { e ->
                println("FIREBASE PROFILE READ ERROR: ${e.message}")
            }
    }

    fun importTimelineFromJson(json: String) {
        if (json.isBlank()) return

        val type = object : TypeToken<List<WeekEvent>>() {}.type
        val savedTimeline: List<WeekEvent> = gson.fromJson(json, type) ?: emptyList()

        timeline.clear()
        timeline.addAll(savedTimeline)
    }

    fun exportWorkoutHistoryToJson(): String {
        return gson.toJson(workoutHistory)
    }

    fun importWorkoutHistoryFromJson(json: String) {
        if (json.isBlank()) return

        val type = object : TypeToken<List<CompletedWorkout>>() {}.type
        val savedHistory: List<CompletedWorkout> = gson.fromJson(json, type) ?: emptyList()

        workoutHistory.clear()
        workoutHistory.addAll(savedHistory)
    }

    fun injectTestWorkoutHistory() {
        val baseTime = System.currentTimeMillis()
        val oneDayMillis = 86400000L

        val testWorkouts = listOf(
            CompletedWorkout(
                dayIndex = 0,
                timestamp = baseTime - (oneDayMillis * 3),
                score = 70,
                exercises = listOf(
                    com.example.mygymbroapp.model.Exercise(
                        name = "Press de Banca Plano",
                        sets = listOf(
                            com.example.mygymbroapp.model.SetData(60f, 8),
                            com.example.mygymbroapp.model.SetData(60f, 8),
                            com.example.mygymbroapp.model.SetData(60f, 7)
                        )
                    )
                )
            ),
            CompletedWorkout(
                dayIndex = 0,
                timestamp = baseTime - (oneDayMillis * 2),
                score = 75,
                exercises = listOf(
                    com.example.mygymbroapp.model.Exercise(
                        name = "Press de Banca Plano",
                        sets = listOf(
                            com.example.mygymbroapp.model.SetData(62.5f, 8),
                            com.example.mygymbroapp.model.SetData(62.5f, 8),
                            com.example.mygymbroapp.model.SetData(62.5f, 8)
                        )
                    )
                )
            ),
            CompletedWorkout(
                dayIndex = 0,
                timestamp = baseTime - oneDayMillis,
                score = 80,
                exercises = listOf(
                    com.example.mygymbroapp.model.Exercise(
                        name = "Press de Banca Plano",
                        sets = listOf(
                            com.example.mygymbroapp.model.SetData(65f, 8),
                            com.example.mygymbroapp.model.SetData(65f, 8),
                            com.example.mygymbroapp.model.SetData(65f, 9)
                        )
                    )
                )
            ),
            CompletedWorkout(
                dayIndex = 0,
                timestamp = baseTime,
                score = 85,
                exercises = listOf(
                    com.example.mygymbroapp.model.Exercise(
                        name = "Press de Banca Plano",
                        sets = listOf(
                            com.example.mygymbroapp.model.SetData(67.5f, 8),
                            com.example.mygymbroapp.model.SetData(67.5f, 9),
                            com.example.mygymbroapp.model.SetData(67.5f, 9)
                        )
                    )
                )
            )
        )

        workoutHistory.clear()
        workoutHistory.addAll(testWorkouts)
    }

    fun addOrUpdateEvent(
        selectedDay: Int,
        exerciseName: String,
        workoutSets: List<SetData>,
        insertIndex: Int,
        muscleGroup: String = "",
        station: String = ""
    ) {

        if (exerciseName.isBlank()) return

        val filteredSets = workoutSets.filter { it.reps > 0 || it.weight > 0f }
        val newExercise = Exercise(
            name = exerciseName,
            sets = filteredSets,
            muscleGroup = muscleGroup,
            station = station
        )

        val existingEventIndex = timeline.indexOfFirst {
            it.dayIndex == selectedDay
        }

        val existingEvent = if (existingEventIndex != -1) {
            timeline[existingEventIndex]
        } else {
            null
        }

        if (existingEvent != null) {
            val updatedExercises = existingEvent.exercises.toMutableList()

            if (insertIndex >= 0 && insertIndex < updatedExercises.size) {
                updatedExercises[insertIndex] = newExercise
            } else {
                updatedExercises.add(newExercise)
            }

            timeline[existingEventIndex] = existingEvent.copy(
                type = EventType.TRAINING,
                exercises = updatedExercises
            )
        } else {
            val newEvent = WeekEvent(
                dayIndex = selectedDay,
                type = EventType.TRAINING,
                exercises = mutableListOf(newExercise)
            )

            timeline.add(newEvent)
        }
        syncTimelineToFirestore()
    }

    private fun syncTimelineToFirestore() {
        println("SYNC DEBUG: idNumber='${userProfile.idNumber}' uid='${firebaseAuth.currentUser?.uid}' timelineSize=${timeline.size}")
        val documentId = userProfile.idNumber.trim().ifBlank {
            firebaseAuth.currentUser?.uid ?: ""
        }

        if (documentId.isBlank()) {
            println("SYNC EXERCISES: No hay idNumber ni uid disponible.")
            return
        }

        val allExercises = mutableListOf<Map<String, Any>>()

        timeline.forEach { event ->
            event.exercises.forEach { exercise ->
                val setsData = exercise.sets.map { set ->
                    mapOf(
                        "weight" to set.weight,
                        "reps" to set.reps
                    )
                }
                allExercises.add(
                    mapOf(
                        "name" to exercise.name,
                        "dayIndex" to event.dayIndex,
                        "sets" to setsData
                    )
                )
            }
        }

        println("SYNC EXERCISES: Intentando sincronizar ${allExercises.size} ejercicios para $documentId")
        saveGymRoutineToSubcollection()

        // Primero intentamos actualizar, si falla intentamos con set merge
        firestore.collection("user_profiles")
            .document(documentId)
            .update("individualExercises", allExercises)
            .addOnSuccessListener {
                println("✅ SYNC EXERCISES OK: ${allExercises.size} ejercicios sincronizados para $documentId")
            }
            .addOnFailureListener { e ->
                println("❌ SYNC EXERCISES UPDATE FAILED: ${e.message} — intentando con set merge")
                // Si el documento no existe, lo creamos
                firestore.collection("user_profiles")
                    .document(documentId)
                    .set(mapOf("individualExercises" to allExercises), com.google.firebase.firestore.SetOptions.merge())
                    .addOnSuccessListener {
                        println("✅ SYNC EXERCISES SET OK: ${allExercises.size} ejercicios creados para $documentId")
                    }
                    .addOnFailureListener { e2 ->
                        println("❌ SYNC EXERCISES ERROR FINAL: ${e2.message}")
                    }
            }
    }

    fun resetTrainingState() {
        activeWorkout = activeWorkout?.copy(
            currentExerciseIndex = 0,
            currentSetIndex = 0
        )
    }
    fun updateUserProfile(
        idNumber: String,
        name: String,
        nickname: String,
        imageUri: String?,
        bodyWeight: String,
        height: String,
        goal: String,
        gender: String,
        gymId: String,
        gymName: String,
        gymPrimaryColorHex: String,
        gymLogoUrl: String = "",
        assignedRoutineId: String,
        assignedRoutineName: String,
        updatedAt: Long
    ) {
        userProfile = userProfile.copy(
            idNumber = idNumber,
            name = name,
            nickname = nickname,
            imageUri = imageUri,
            bodyWeight = bodyWeight,
            height = height,
            goal = goal,
            gender = gender,
            gymId = gymId,
            gymName = gymName,
            gymPrimaryColorHex = gymPrimaryColorHex,
            gymLogoUrl = gymLogoUrl,
            assignedRoutineId = assignedRoutineId,
            assignedRoutineName = assignedRoutineName,
            updatedAt = updatedAt
        )
    }
    fun loadUserProfile(
        idNumber: String,
        name: String,
        nickname: String,
        imageUri: String?,
        bodyWeight: String,
        height: String,
        goal: String,
        gender: String,
        gymId: String,
        gymName: String,
        gymPrimaryColorHex: String,
        gymLogoUrl: String,
        assignedRoutineId: String,
        assignedRoutineName: String,
        updatedAt: Long
    ) {
        userProfile = UserProfile(
            idNumber = idNumber,
            name = name,
            nickname = nickname,
            imageUri = imageUri,
            bodyWeight = bodyWeight,
            height = height,
            goal = goal,
            gender = gender,
            gymId = gymId,
            gymName = gymName,
            gymPrimaryColorHex = gymPrimaryColorHex,
            gymLogoUrl = gymLogoUrl,
            assignedRoutineId = assignedRoutineId,
            assignedRoutineName = assignedRoutineName,
            updatedAt = updatedAt
        )
    }
    fun startWorkoutFromEvent(dayIndex: Int) {

        val event = timeline.find { it.dayIndex == dayIndex }

        if (event == null || event.exercises.isEmpty()) {
            activeWorkout = null
            return
        }

        activeWorkout = ActiveWorkout(
            exercises = event.exercises,
            currentExerciseIndex = 0,
            currentSetIndex = 0
        )
    }

    fun moveToNextStep(): Boolean {

        val workout = activeWorkout ?: return false

        val currentExercise = workout.exercises.getOrNull(workout.currentExerciseIndex)
            ?: return false

        return if (workout.currentSetIndex < currentExercise.sets.lastIndex) {

            activeWorkout = workout.copy(
                currentSetIndex = workout.currentSetIndex + 1
            )
            true

        } else if (workout.currentExerciseIndex < workout.exercises.lastIndex) {

            activeWorkout = workout.copy(
                currentExerciseIndex = workout.currentExerciseIndex + 1,
                currentSetIndex = 0
            )
            true

        } else {

            // 🔥 GUARDAR ENTRENAMIENTO COMPLETADO
            val workout = activeWorkout

            if (workout != null) {
                // 🔥 CALCULAR SCORE DEL ENTRENAMIENTO
                val comparisonData = getComparisonData(selectedDay)

                val previousData = comparisonData.map {
                    Triple(it.date, it.maxWeight, it.maxReps)
                }

// 🔥 AGREGAR ENTRENAMIENTO ACTUAL
                var currentMaxWeight = 0f
                var currentMaxReps = 0

                workout.exercises.forEach { exercise ->

                    exercise.sets.forEach { set ->

                        if (set.weight > currentMaxWeight) {
                            currentMaxWeight = set.weight
                        }

                        if (set.reps > currentMaxReps) {
                            currentMaxReps = set.reps
                        }
                    }
                }

                val currentData = Triple(
                    System.currentTimeMillis(),
                    currentMaxWeight,
                    currentMaxReps
                )

                val dataForAnalysis = previousData + currentData

                val analysisResult = analyzeProgress(dataForAnalysis)

// 🔥 GUARDAR CON SCORE
                workoutHistory.add(
                    CompletedWorkout(
                        dayIndex = selectedDay,
                        exercises = workout.exercises.map { exercise ->
                            exercise.copy(
                                sets = exercise.sets.map { set ->
                                    set.copy()
                                }
                            )
                        },
                        score = analysisResult.score
                    )
                )
                uploadTrainingSessionToFirestore(workoutHistory.last())

                println("HISTORIAL SIZE: ${workoutHistory.size}")
                println(getComparisonData(selectedDay))

// 🔥 NUEVO (AQUÍ EXACTO)
                println("SCORE HISTORY: ${getScoreHistory(selectedDay)}")
            }

            false
        }
    }
    // 🔥 INICIAR DESDE EJERCICIO SELECCIONADO (FASE 3)
    fun startFromExercise(index: Int, newList: List<Exercise>) {

        val workout = activeWorkout ?: return

        activeWorkout = workout.copy(
            exercises = newList,
            currentExerciseIndex = index,
            currentSetIndex = 0
        )
    }
    fun updateCurrentSetReps(delta: Int) {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex
        val setIndex = workout.currentSetIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return
        val currentSet = currentExercise.sets.getOrNull(setIndex) ?: return

        val newReps = (currentSet.reps + delta).coerceAtLeast(1)

        val updatedSets = currentExercise.sets.toMutableList()
        updatedSets[setIndex] = currentSet.copy(reps = newReps)

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(exercises = updatedExercises)
    }

    fun updateCurrentSetWeight(delta: Float) {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex
        val setIndex = workout.currentSetIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return
        val currentSet = currentExercise.sets.getOrNull(setIndex) ?: return

        val newWeight = (currentSet.weight + delta).coerceAtLeast(0f)

        val updatedSets = currentExercise.sets.toMutableList()
        updatedSets[setIndex] = currentSet.copy(weight = newWeight)

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(exercises = updatedExercises)
    }

    fun updateSetRepsAt(setIndex: Int, delta: Int) {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return
        val targetSet = currentExercise.sets.getOrNull(setIndex) ?: return

        val newReps = (targetSet.reps + delta).coerceAtLeast(1)

        val updatedSets = currentExercise.sets.toMutableList()
        updatedSets[setIndex] = targetSet.copy(reps = newReps)

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(exercises = updatedExercises)
    }

    fun updateSetWeightAt(setIndex: Int, delta: Float) {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return
        val targetSet = currentExercise.sets.getOrNull(setIndex) ?: return

        val newWeight = (targetSet.weight + delta).coerceAtLeast(0f)

        val updatedSets = currentExercise.sets.toMutableList()
        updatedSets[setIndex] = targetSet.copy(weight = newWeight)

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(exercises = updatedExercises)
    }

    fun addSetToCurrentExercise() {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return

        if (currentExercise.sets.isEmpty()) return

        val lastSet = currentExercise.sets.last()

        // 🔥 CLONAR ÚLTIMO SET
        val newSet = lastSet.copy()

        val updatedSets = currentExercise.sets.toMutableList()
        updatedSets.add(newSet)

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(
            exercises = updatedExercises
        )
    }
    fun removeSetAt(setIndex: Int) {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return

        // 🚨 PROTECCIÓN: no dejar ejercicio sin sets
        if (currentExercise.sets.size <= 1) return

        val updatedSets = currentExercise.sets.toMutableList()

        if (setIndex !in updatedSets.indices) return

        // 🗑️ ELIMINAR SET
        updatedSets.removeAt(setIndex)

        // 🔧 AJUSTAR currentSetIndex
        var newSetIndex = workout.currentSetIndex

        if (setIndex < newSetIndex) {
            newSetIndex -= 1
        } else if (setIndex == newSetIndex) {
            newSetIndex = newSetIndex.coerceAtMost(updatedSets.lastIndex)
        }

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(
            exercises = updatedExercises,
            currentSetIndex = newSetIndex
        )
    }

    fun getComparisonData(day: Int): List<ComparisonPoint> {

        return workoutHistory
            .filter { it.dayIndex == day }
            .sortedBy { it.timestamp }
            .takeLast(4)
            .map { workout ->

                var maxWeight = 0f
                var maxReps = 0

                workout.exercises.forEach { exercise ->

                    exercise.sets.forEach { set ->

                        if (set.weight > maxWeight) {
                            maxWeight = set.weight
                        }

                        if (set.reps > maxReps) {
                            maxReps = set.reps
                        }
                    }
                }

                ComparisonPoint(
                    date = workout.timestamp,
                    maxWeight = maxWeight,
                    maxReps = maxReps
                )
            }
    }

    // 🔥 HISTORIAL DE SCORE (LIMPIO)
    fun getScoreHistory(day: Int): List<Pair<Long, Int>> {

        return workoutHistory
            .filter { it.dayIndex == day }
            .sortedBy { it.timestamp }
            .map { workout ->
                Pair(workout.timestamp, workout.score)
            }
    }
    // 🔥 PROMEDIOS SEMANALES (REAL)
    fun getWeeklyAverages(day: Int): List<Pair<Int, Int>> {

        val scores = workoutHistory
            .filter { it.dayIndex == day }
            .sortedBy { it.timestamp }
            .map { it.score }

        // 🔥 Ignorar el primer entrenamiento
        if (scores.size < 4) return emptyList()

        val validScores = scores.drop(1)

        val weeklyAverages = mutableListOf<Pair<Int, Int>>()

        var weekIndex = 1

        for (i in validScores.indices step 3) {

            val chunk = validScores.drop(i).take(3)

            if (chunk.size == 3) {
                val avg = chunk.sum() / chunk.size
                weeklyAverages.add(Pair(weekIndex, avg))
                weekIndex++
            }
        }

        return weeklyAverages
    }


    // 🔥 RESUMEN SEMANAL (FUERA, NO ANIDADO)
    fun getWeeklySummary(day: Int): String {



        val scores = workoutHistory
            .filter { it.dayIndex == day }
            .sortedBy { it.timestamp }
            .map { it.score }

        if (scores.size < 2) {
            return "Aún no hay suficientes datos para un resumen semanal."
        }

        val first = scores.first()
        val last = scores.last()
        val diff = last - first

        return when {
            diff > 15 ->
                "Tu rendimiento ha mejorado significativamente esta semana. Sigue así."

            diff > 5 ->
                "Hay una mejora progresiva en tu rendimiento. Buen trabajo."

            diff < -10 ->
                "Tu rendimiento ha disminuido esta semana. Considera descansar o ajustar carga."

            else ->
                "Tu rendimiento se mantiene estable. Puedes aumentar ligeramente la intensidad."
        }
    }

    // 🔥 FASE 6.6: SINCRONIZACIÓN INTELIGENTE (Solo toca lo "Oficial", respeta lo manual)
    fun fetchAndApplyAssignedRoutine() {
        val routineId = userProfile.assignedRoutineId

        // Si no hay rutina asignada por el admin, no hacemos nada para no borrar lo manual
        if (routineId.isBlank()) return

        firestore.collection("routines").document(routineId).get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    // Si el admin borró la rutina en la web, solo la quitamos de la app
                    // si NO es una rutina que el usuario creó manualmente.
                    // Para esta versión, simplemente dejamos de mostrar la del Admin.
                    return@addOnSuccessListener
                }

                try {
                    val dayIndexLong = document.getLong("dayIndex") ?: 0L
                    val dayIndex = dayIndexLong.toInt()
                    val exercisesList = document.get("exercises") as? List<Map<String, Any>> ?: emptyList()

                    val parsedExercises = exercisesList.mapNotNull { exMap ->
                        val exName = exMap["name"] as? String ?: return@mapNotNull null
                        val setsList = exMap["sets"] as? List<Map<String, Any>> ?: emptyList()
                        val parsedSets = setsList.map { setMap ->
                            val weight = (setMap["weight"] as? Number)?.toFloat() ?: 0f
                            val reps = (setMap["reps"] as? Number)?.toInt() ?: 0
                            SetData(weight = weight, reps = reps)
                        }
                        Exercise(name = exName, sets = parsedSets)
                    }

                    // 🎯 ACCIÓN QUIRÚRGICA:
                    // Buscamos si ya existe algo en ese día.
                    // Si el día de la web es el 1, solo tocamos el día 1.
                    // Tu "Día 2 manual" se queda totalmente a salvo porque no coincide el index.

                    val existingIndex = timeline.indexOfFirst { it.dayIndex == dayIndex }

                    if (existingIndex != -1) {
                        // Reemplazamos SOLO ese día específico
                        timeline[existingIndex] = timeline[existingIndex].copy(
                            exercises = parsedExercises.toMutableList()
                        )
                    } else {
                        // Si el día estaba vacío, lo creamos
                        timeline.add(
                            WeekEvent(
                                dayIndex = dayIndex,
                                type = EventType.TRAINING,
                                exercises = parsedExercises.toMutableList()
                            )
                        )
                    }
                    println("✅ SYNC: Día ${dayIndex + 1} actualizado. Tus otros días manuales están a salvo.")

                } catch (e: Exception) {
                    println("❌ SYNC ERROR: ${e.message}")
                }
            }
    }

    fun saveGymRoutineToSubcollection() {
        val idNumber = userProfile.idNumber.trim()
        val gymId = userProfile.gymId.trim()

        if (idNumber.isBlank() || gymId.isBlank()) {
            println("GYM ROUTINE SAVE: idNumber o gymId vacío, no se guarda.")
            return
        }

        val allExercises = mutableListOf<Map<String, Any>>()

        timeline.forEach { event ->
            event.exercises.forEach { exercise ->
                val setsData = exercise.sets.map { set ->
                    mapOf("weight" to set.weight, "reps" to set.reps)
                }
                allExercises.add(
                    mapOf(
                        "name" to exercise.name,
                        "dayIndex" to event.dayIndex,
                        "sets" to setsData
                    )
                )
            }
        }

        val routineData = hashMapOf(
            "gymId" to gymId,
            "individualExercises" to allExercises,
            "updatedAt" to System.currentTimeMillis()
        )

        firestore.collection("user_profiles")
            .document(idNumber)
            .collection("gym_routines")
            .document(gymId)
            .set(routineData, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                println("✅ GYM ROUTINE SAVE OK: rutina guardada para $idNumber en gym $gymId")
            }
            .addOnFailureListener { e ->
                println("❌ GYM ROUTINE SAVE ERROR: ${e.message}")
            }
    }

    fun loadGymRoutineFromSubcollection(
        idNumber: String,
        gymId: String,
        onComplete: () -> Unit = {}
    ) {
        if (idNumber.isBlank() || gymId.isBlank()) {
            println("GYM ROUTINE LOAD: idNumber o gymId vacío, no se carga.")
            onComplete()
            return
        }

        firestore.collection("user_profiles")
            .document(idNumber)
            .collection("gym_routines")
            .document(gymId)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    println("GYM ROUTINE LOAD: No existe rutina para $idNumber en gym $gymId")
                    onComplete()
                    return@addOnSuccessListener
                }

                val exercisesRaw = document.get("individualExercises") as? List<Map<String, Any>> ?: emptyList()

                val parsedExercises = exercisesRaw.map { exMap ->
                    val name = exMap["name"] as? String ?: ""
                    val dayIndex = when (val raw = exMap["dayIndex"]) {
                        is Number -> raw.toInt()
                        else -> 0
                    }
                    val setsRaw = exMap["sets"] as? List<Map<String, Any>> ?: emptyList()
                    val parsedSets = setsRaw.map { setMap ->
                        IndividualSet(
                            weight = (setMap["weight"] as? Number)?.toFloat() ?: 0f,
                            reps = (setMap["reps"] as? Number)?.toInt() ?: 0
                        )
                    }
                    IndividualExercise(name = name, day = dayIndex, sets = parsedSets)
                }

                userProfile = userProfile.copy(individualExercises = parsedExercises)
                println("✅ GYM ROUTINE LOAD OK: ${parsedExercises.size} ejercicios cargados para $idNumber en gym $gymId")
                onComplete()
            }
            .addOnFailureListener { e ->
                println("❌ GYM ROUTINE LOAD ERROR: ${e.message}")
                onComplete()
            }
    }

    fun loadGymThemeFromFirestore(gymId: String) {
        if (gymId.isBlank()) return

        firestore.collection("gyms")
            .document(gymId)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) return@addOnSuccessListener

                val secondaryColor = document.getString("secondaryColor") ?: ""
                val tertiaryColor = document.getString("tertiaryColor") ?: ""
                val themeStyle = document.getString("themeStyle") ?: ""

                if (secondaryColor.isNotBlank() || tertiaryColor.isNotBlank() || themeStyle.isNotBlank()) {
                    userProfile = userProfile.copy(
                        gymSecondaryColorHex = secondaryColor,
                        gymTertiaryColorHex = tertiaryColor,
                        gymThemeStyle = themeStyle
                    )
                    println("✅ GYM THEME LOADED: secondary=$secondaryColor tertiary=$tertiaryColor style=$themeStyle")
                }
            }
            .addOnFailureListener { e ->
                println("❌ GYM THEME LOAD ERROR: ${e.message}")
            }
    }

    fun loadCommunityData() {
        val gymId = currentAppGymId
        loadGymStories(gymId)
        loadGymNotices(gymId)
        loadGymRanking(gymId)
    }

    private fun loadGymNotices(gymId: String) {
        gymNotices = emptyList()

        firestore.collection("gym_notices")
            .whereEqualTo("gymId", gymId)
            .get()
            .addOnSuccessListener { documents ->
                val notices = documents.map { doc ->
                    val createdAt = try {
                        doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    } catch (e: Exception) { 0L }
                    GymNotice(
                        id = doc.id,
                        gymId = doc.getString("gymId") ?: "",
                        text = doc.getString("text") ?: "",
                        createdAt = createdAt
                    )
                }.sortedByDescending { it.createdAt }
                gymNotices = notices
            }
            .addOnFailureListener { e ->
                println("GYM NOTICES ERROR: ${e.message}")
                gymNotices = emptyList()
            }
    }

    private fun loadGymStories(gymId: String) {
        val now = com.google.firebase.Timestamp.now()
        gymStories = emptyList()
        gymStoriesReactions = emptyMap()
        gymStoriesUserReactions = emptyMap()

        firestore.collection("gym_stories")
            .whereEqualTo("gymId", gymId)
            .get()
            .addOnSuccessListener { documents ->
                val stories = documents.map { doc ->
                    GymStory(
                        id = doc.id,
                        gymId = doc.getString("gymId") ?: "",
                        imageUrl = doc.getString("imageUrl") ?: "",
                        message = doc.getString("message") ?: "",
                        expiresAt = doc.getTimestamp("expiresAt")?.toDate()?.time ?: 0L
                    )
                }
                gymStories = stories
                stories.forEach { loadStoryReactions(it.id) }
            }
            .addOnFailureListener { e ->
                println("COMMUNITY STORIES ERROR: ${e.message}")
                gymStories = emptyList()
            }
    }

    private fun loadStoryReactions(storyId: String) {
        val currentUid = firebaseAuth.currentUser?.uid

        firestore.collection("gym_stories")
            .document(storyId)
            .collection("likes")
            .get()
            .addOnSuccessListener { documents ->
                val reactions = mutableMapOf<String, Int>()
                var foundUserReaction: String? = null

                documents.forEach { doc ->
                    val emoji = doc.getString("emoji") ?: return@forEach
                    reactions[emoji] = (reactions[emoji] ?: 0) + 1
                    if (currentUid != null && doc.id == currentUid) {
                        foundUserReaction = emoji
                    }
                }

                gymStoriesReactions = gymStoriesReactions + (storyId to reactions.toMap())
                if (foundUserReaction != null) {
                    gymStoriesUserReactions = gymStoriesUserReactions + (storyId to foundUserReaction!!)
                }
            }
            .addOnFailureListener { e ->
                println("STORY REACTIONS ERROR: ${e.message}")
            }
    }

    fun addStoryReaction(storyId: String, emoji: String) {
        val uid = firebaseAuth.currentUser?.uid ?: return

        firestore.collection("gym_stories")
            .document(storyId)
            .collection("likes")
            .document(uid)
            .set(hashMapOf("emoji" to emoji))
            .addOnSuccessListener {
                gymStoriesUserReactions = gymStoriesUserReactions + (storyId to emoji)
                loadStoryReactions(storyId)
            }
            .addOnFailureListener { e ->
                println("ADD REACTION ERROR: ${e.message}")
            }
    }

    private fun loadGymRanking(gymId: String) {
        gymRanking = emptyList()

        firestore.collection("user_profiles")
            .whereEqualTo("gymId", gymId)
            .get()
            .addOnSuccessListener { documents ->
                val entries = documents.mapNotNull { doc ->
                    val nickname = doc.getString("nickname") ?: ""
                    if (nickname.isBlank()) return@mapNotNull null
                    RankingEntry(
                        idNumber = doc.getString("idNumber") ?: doc.id,
                        nickname = nickname,
                        rank = doc.getString("rank") ?: "",
                        rankPoints = (doc.getLong("rankPoints") ?: 0L).toInt()
                    )
                }.sortedByDescending { it.rankPoints }
                gymRanking = entries
            }
            .addOnFailureListener { e ->
                println("RANKING ERROR: ${e.message}")
                gymRanking = emptyList()
            }
    }

}