package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.core.audio.MantraAudioManager
import com.example.data.local.SanctuaryDatabase
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ChakraCenterRepository
import com.example.data.repository.CuratedSanctuaryRepository
import com.example.ui.SanctuaryApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferencesRepository = PreferencesRepository(applicationContext)
        val database = SanctuaryDatabase.getInstance(applicationContext)
        val chakraCenterRepository = ChakraCenterRepository(database.chakraPracticeDao())
        val mantraAudioManager = MantraAudioManager.getInstance(applicationContext)
        val sanctuaryRepository = CuratedSanctuaryRepository()

        val viewModel = ViewModelProvider(
            this,
            MainViewModel.Factory(
                preferencesRepository = preferencesRepository,
                sanctuaryRepository = sanctuaryRepository,
                chakraCenterRepository = chakraCenterRepository,
                mantraAudioManager = mantraAudioManager,
            ),
        )[MainViewModel::class.java]

        setContent {
            SanctuaryApp(viewModel = viewModel)
        }
    }
}
