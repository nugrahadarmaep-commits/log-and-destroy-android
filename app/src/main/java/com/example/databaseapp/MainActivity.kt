package com.example.databaseapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.databaseapp.ui.CatatanScreen
import com.example.databaseapp.ui.theme.Pertemuan6Theme

/**
 * Activity hanya memasang tema, edge-to-edge, dan layar utama.
 * Activity tidak membuka database dan tidak menyimpan daftar catatan.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Pertemuan6Theme {
                CatatanScreen()
            }
        }
    }
}
