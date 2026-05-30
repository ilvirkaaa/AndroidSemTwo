package com.example.androidsemtwo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.androidsemtwo.presentation.BooksApp
import com.example.androidsemtwo.presentation.BooksViewModel
import com.example.androidsemtwo.ui.theme.AndroidSemTwoTheme

class MainActivity : ComponentActivity() {
    private val viewModel: BooksViewModel by viewModels {
        BooksViewModel.factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidSemTwoTheme {
                BooksApp(viewModel = viewModel)
            }
        }
    }
}
