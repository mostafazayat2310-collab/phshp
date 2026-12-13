package com.photostudio.pro

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.photostudio.pro.ui.screens.EditorScreen
import com.photostudio.pro.ui.screens.HomeScreen
import com.photostudio.pro.ui.theme.PhotoStudioTheme
import com.photostudio.pro.ui.theme.StudioColors
import com.photostudio.pro.viewmodel.EditorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhotoStudioTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding(),
                    color = StudioColors.CanvasBg
                ) {
                    PhotoStudioApp()
                }
            }
        }
    }
}

@Composable
fun PhotoStudioApp(viewModel: EditorViewModel = viewModel()) {
    val context = LocalContext.current
    var inEditor by remember { mutableStateOf(false) }
    var pickingOverlay by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.loadImageFromUri(context, uri, addAsOverlay = pickingOverlay)
            inEditor = true
        }
    }

    if (!inEditor) {
        HomeScreen(
            templates = viewModel.availableTemplates,
            onPickPhoto = {
                pickingOverlay = false
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onCreateBlankCanvas = { w, h ->
                viewModel.initBlankCanvas(w, h)
                inEditor = true
            },
            onSelectTemplate = { tpl ->
                viewModel.loadTemplate(tpl)
                inEditor = true
            }
        )
    } else {
        EditorScreen(
            viewModel = viewModel,
            onBackHome = { inEditor = false },
            onPickOverlayImage = {
                pickingOverlay = true
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        )
    }
}
