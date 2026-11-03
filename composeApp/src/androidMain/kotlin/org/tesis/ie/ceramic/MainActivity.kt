package org.tesis.ie.ceramic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import org.tesis.ie.ceramic.data.TFLiteCeramicClassifierFactory
import org.tesis.ie.ceramic.navigation.AppNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val appNavGraph = AppNavGraph(TFLiteCeramicClassifierFactory(applicationContext))

        setContent {
            MaterialTheme {
                val navHostController = rememberNavController()
                NavHost(navHostController, startDestination = AppNavGraph.Dest.Root.route) {
                    appNavGraph.build(
                        navHostController = navHostController,
                        navGraphBuilder = this
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}