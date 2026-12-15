package foss.pragmaticlogic.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.activity.compose.setContent
import androidx.compose.ui.tooling.preview.Preview
import foss.pragmaticlogic.app.compose.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PragmaticLogicTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Greeting("Android")
		}
	    }
	}
    }
}

@Composable
fun Greeting(name: String) {
 Text(text = "Hello $name!")
}