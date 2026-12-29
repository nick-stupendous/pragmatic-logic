package foss.pragmaticlogic.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import foss.pragmaticlogic.app.data.local.LocalPrefsStore
import foss.pragmaticlogic.app.ui.PragmaticLogicApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = LocalPrefsStore(applicationContext)
        setContent {
            PragmaticLogicApp(store = store)
        }
    }
}
