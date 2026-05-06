package com.example.mygymbroapp.model

// 🔥 NUEVO: Modelo para cada serie individual
data class IndividualSet(
    val weight: Float = 0f,
    val reps: Int = 0
)

// 🔥 NUEVO: Modelo para cada ejercicio individual
data class IndividualExercise(
    val name: String = "",
    val day: Int = 1,
    val sets: List<IndividualSet> = emptyList()
)

// 🔥 MODELO PRINCIPAL ACTUALIZADO
data class UserProfile(
    val idNumber: String = "",
    val name: String = "",
    val nickname: String = "",
    val imageUri: String? = null,
    val bodyWeight: String = "",
    val height: String = "",
    val goal: String = "",
    val gender: String = "",
    val gymId: String = "",
    val gymName: String = "",
    val gymPrimaryColorHex: String = "",
    val gymSecondaryColorHex: String = "",
    val gymTertiaryColorHex: String = "",
    val gymThemeStyle: String = "",
    val gymLogoUrl: String = "",

    // 🔥 FASE 6.6
    val assignedRoutineId: String = "",
    val assignedRoutineName: String = "",

    // 🔥 NUEVO: Rutinas individuales desde Firebase
    val individualExercises: List<IndividualExercise> = emptyList(),

    val updatedAt: Long = 0L,

    val rank: String = "",
    val rankPoints: Int = 0,
    val rankWarning: String = "",
    val membershipEndDate: Long? = null
)