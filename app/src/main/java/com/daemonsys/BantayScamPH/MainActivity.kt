package com.daemonsys.BantayScamPH

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.daemonsys.BantayScamPH.data.ScamDatabaseRepository
import com.daemonsys.BantayScamPH.ui.BantayScamApp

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
