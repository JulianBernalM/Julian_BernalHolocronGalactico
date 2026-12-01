
package com.example.julian_bernalholocrongalactico

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.julian_bernalholocrongalactico.ui.navigation.HolocronNavHost
import com.example.julian_bernalholocrongalactico.ui.theme.Julian_BernalHolocronGalacticoTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            Julian_BernalHolocronGalacticoTheme {
                HolocronNavHost(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
