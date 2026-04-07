package com.example.mygymbroapp.model

data class StrengthExercise(
    val name: String,
    val category: String
)
object StrengthExerciseCatalog {

    val allExercises = listOf(
        StrengthExercise("Sentadilla libre", "Pierna"),
        StrengthExercise("Prensa de pierna", "Pierna"),
        StrengthExercise("Peso muerto rumano", "Pierna"),
        StrengthExercise("Extensión de cuádriceps", "Pierna"),
        StrengthExercise("Extensión de cuádriceps unilateral", "Pierna"),
        StrengthExercise("Curl femoral", "Pierna"),
        StrengthExercise("Hip thrust", "Pierna"),
        StrengthExercise("Sentadilla péndulo", "Pierna"),
        StrengthExercise("Sentadilla búlgara", "Pierna"),
        StrengthExercise("Zancadas", "Pierna"),
        StrengthExercise("Peso muerto rumano unilateral", "Pierna"),

        StrengthExercise("Press de banca plano", "Pecho"),
        StrengthExercise("Press inclinado con mancuernas", "Pecho"),
        StrengthExercise("Press en máquina", "Pecho"),
        StrengthExercise("Aperturas con mancuernas", "Pecho"),
        StrengthExercise("Fondos en paralelas", "Pecho"),

        StrengthExercise("Dominadas con lastre", "Espalda"),
        StrengthExercise("Jalón al pecho", "Espalda"),
        StrengthExercise("Remo con barra", "Espalda"),
        StrengthExercise("Remo con mancuerna", "Espalda"),
        StrengthExercise("Remo con mancuerna a un brazo", "Espalda"),
        StrengthExercise("Remo en máquina", "Espalda"),

        StrengthExercise("Press militar", "Hombro"),
        StrengthExercise("Press militar con mancuernas", "Hombro"),
        StrengthExercise("Press de hombro a un brazo", "Hombro"),
        StrengthExercise("Elevaciones laterales", "Hombro"),
        StrengthExercise("Pájaros", "Hombro"),

        StrengthExercise("Curl de bíceps con barra", "Bíceps"),
        StrengthExercise("Curl de bíceps con mancuernas", "Bíceps"),
        StrengthExercise("Curl martillo", "Bíceps"),
        StrengthExercise("Curl de bíceps unilateral", "Bíceps"),

        StrengthExercise("Press francés", "Tríceps"),
        StrengthExercise("Extensión de tríceps en polea", "Tríceps"),
        StrengthExercise("Extensión de tríceps unilateral", "Tríceps"),
        StrengthExercise("Fondos para tríceps", "Tríceps"),

        StrengthExercise("Encogimientos abdominales", "Core"),
        StrengthExercise("Plancha", "Core")
    )
}