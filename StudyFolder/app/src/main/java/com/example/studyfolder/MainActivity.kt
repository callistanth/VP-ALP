package com.example.studyfolder

import com.example.studyfolder.data.AuthRepository
import com.example.studyfolder.data.TokenStore
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.studyfolder.navigation.AppNavHost
import com.example.studyfolder.ui.theme.StudyFolderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Muat token login yang tersimpan (kalau ada, langsung masuk Beranda)
        TokenStore.init(applicationContext)
        AuthRepository.restore()
        setContent {
            StudyFolderTheme {
                AppNavHost()
            }
        }
    }
}
