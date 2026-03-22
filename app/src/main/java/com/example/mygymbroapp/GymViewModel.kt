package com.example.mygymbroapp

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.mygymbroapp.model.DayPlan

class GymViewModel : ViewModel() {

    // 🧩 Timeline principal
    var timeline = mutableStateListOf<DayPlan>()
        private set

}