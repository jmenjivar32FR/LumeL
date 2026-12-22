package com.lumel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lumel.app.ui.books.BooksScreen
import com.lumel.app.ui.books.BooksViewModel
import com.lumel.app.ui.books.BooksViewModelFactory
import com.lumel.app.ui.theme.LuMeLTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val repository =
            (application as LumeLApplication).container.bookRepository

        setContent {
            LuMeLTheme {

                val booksViewModel: BooksViewModel = viewModel(
                    factory = BooksViewModelFactory(repository)
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        BooksScreen(booksViewModel)
                    }
                }
            }
        }
    }
}