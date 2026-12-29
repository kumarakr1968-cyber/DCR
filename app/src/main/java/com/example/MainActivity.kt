package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.DayNoteRepository
import com.example.ui.CalendarApp
import com.example.ui.CalendarViewModel
import com.example.ui.theme.NaalKurippugalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = DayNoteRepository(database.dayNoteDao())
        val viewModel = ViewModelProvider(
            this,
            CalendarViewModel.Factory(repository),
        )[CalendarViewModel::class.java]

        setContent {
            NaalKurippugalTheme {
                CalendarApp(viewModel = viewModel)
            }
        }
    }
}
