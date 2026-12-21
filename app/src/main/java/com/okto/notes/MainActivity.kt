package com.okto.notes

import android.graphics.Color
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.okto.notes.data.ThemeMode
import com.okto.notes.ui.App
import com.okto.notes.ui.OktoTheme
import com.okto.notes.ui.buildTheme
import com.okto.notes.ui.stringsFor

class MainActivity : ComponentActivity() {
    private lateinit var vm: OktoViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        vm = ViewModelProvider(this)[OktoViewModel::class.java]
        if (intent?.getBooleanExtra("open_workouts", false) == true) vm.tab = Tab.WORKOUTS
        setContent {
            val dark = when (vm.settings.mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val theme = remember(dark) { buildTheme(dark) }
            // Системные значки контрастируют с выбранной темой приложения.
            LaunchedEffect(theme.c.dark) {
                val style = if (theme.c.dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                WindowCompat.getInsetsController(window, window.decorView)
                    .show(WindowInsetsCompat.Type.navigationBars())
            }
            OktoTheme(theme, stringsFor(vm.settings.lang)) {
                if (vm.storageError) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(if (vm.settings.lang == com.okto.notes.data.Lang.RU)
                            "Не удалось прочитать записи. Проверьте память устройства и перезапустите приложение."
                        else
                            "Could not read entries. Check device storage and restart the app.")
                    }
                } else {
                    App(vm)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra("open_workouts", false)) vm.tab = Tab.WORKOUTS
    }

    override fun onStart() {
        super.onStart()
        if (::vm.isInitialized) vm.requestSync(300)
    }

    override fun onStop() {
        super.onStop()
        vm.flush()
    }
}
