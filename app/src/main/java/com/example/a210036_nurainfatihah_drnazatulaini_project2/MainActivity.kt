package com.example.a210036_nurainfatihah_drnazatulaini_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a210036_nurainfatihah_drnazatulaini_project2.TheaPantryApp
import com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel.PantryViewModel
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.PantryDatabase
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.PantryRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = androidx.compose.ui.platform.LocalContext.current
            val database = PantryDatabase.getDatabase(context)
            val repository = PantryRepository(database)

            val pantryViewModel: PantryViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return PantryViewModel(repository) as T
                    }
                }
            )
            TheaPantryApp()
        }
    }
}