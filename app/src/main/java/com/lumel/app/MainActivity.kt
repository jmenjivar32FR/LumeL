package com.lumel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lumel.app.ui.books.BooksScreen
import com.lumel.app.ui.books.BooksViewModel
import com.lumel.app.ui.books.BooksViewModelFactory
import com.lumel.app.ui.reading.ReadingViewModel
import com.lumel.app.ui.reading.ReadingViewModelFactory
import com.lumel.app.ui.theme.LuMeLTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val container =
            (application as LumeLApplication).container

        setContent {
            LuMeLTheme {

                val booksViewModel: BooksViewModel = viewModel(
                    factory = BooksViewModelFactory(
                        container.bookRepository
                    )
                )

                val readingViewModel: ReadingViewModel = viewModel(
                    factory = ReadingViewModelFactory(
                        container.bookRepository,
                        container.readingSessionRepository,
                        container.readingSettingsRepository
                    )
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    BooksScreen(
                        viewModel = booksViewModel,
                        readingViewModel = readingViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
