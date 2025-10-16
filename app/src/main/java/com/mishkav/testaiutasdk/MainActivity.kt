package com.mishkav.testaiutasdk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aiuta.fashionsdk.compose.core.context.LocalAiutaPlatformContext
import com.aiuta.fashionsdk.tryon.compose.ui.AiutaTryOnFlow
import com.aiuta.fashionsdk.tryon.core.tryon
import com.mishkav.testaiutasdk.ui.theme.TestAiutaSdkTheme
import sample.tryon.kmp.utils.buildMockProductItem

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TestAiutaSdkTheme {
                AiutaApp()
            }
        }
    }
}

@Composable
fun AiutaApp() {
    val aiutaPlatformContext = LocalAiutaPlatformContext.current
    val viewModel: AiutaViewModel = viewModel { AiutaViewModel() }

    val activeProductItem = viewModel.activeProductItem.collectAsState()
    val aiutaConfiguration = remember {
        viewModel.buildAiutaConfiguration(aiutaPlatformContext)
    }

    LaunchedEffect(Unit) {
        viewModel.loadActiveProduct(aiutaConfiguration.aiuta.tryon)
    }

    activeProductItem.value?.let { generationItem ->
        val mockProductItem = buildMockProductItem(generationItem)

        AiutaTryOnFlow(
            modifier = Modifier.fillMaxSize(),
            aiutaConfiguration = aiutaConfiguration,
            productForGeneration = mockProductItem,
        )
    }
}