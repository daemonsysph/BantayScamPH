package com.daemonsys.bantayscam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.daemonsys.bantayscam.data.ScamDatabaseRepository
import com.daemonsys.bantayscam.ui.BantayScamApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = ScamDatabaseRepository(applicationContext)
        setContent {
            BantayScamApp(repository)
        }
    }
}
