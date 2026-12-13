package com.photostudio.pro.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.photostudio.pro.model.BrushPoint
import com.photostudio.pro.model.EditorToolCategory
import com.photostudio.pro.ui.components.ActiveToolPanel
import com.photostudio.pro.ui.components.ExportDialog
import com.photostudio.pro.ui.components.LayersPanel
import com.photostudio.pro.ui.theme.StudioColors
import com.photostudio.pro.viewmodel.EditorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onBackHome: () -> Unit,
    onPickOverlayImage: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showLayersSheet by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var canvasBoxSize by remember { mutableStateOf(IntSize(1, 1)) }
    var activeStrokePoints by remember { mutableStateOf<List<BrushPoint>>(emptyList()) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = StudioColors.CanvasBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioColors.SurfaceDark)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackHome) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = StudioColors.TextPrimary)
                    }
                    IconButton(onClick = viewModel::undo, enabled = state.canUndo) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Undo",
                            tint = if (state.canUndo) StudioColors.TextPrimary else StudioColors.TextMuted
                        )
                    }
                    IconButton(onClick = viewModel::redo, enabled = state.canRedo) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Redo,
                            contentDescription = "Redo",
                            tint = if (state.canRedo) StudioColors.TextPrimary else StudioColors.TextMuted
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { viewModel.setCompareOriginal(!state.isComparingOriginal) }) {
                        Icon(
                            Icons.Rounded.Compare,
                            contentDescription = "Compare",
                            tint = if (state.isComparingOriginal) StudioColors.AccentCyan else StudioColors.TextPrimary
                        )
                    }
                    BadgedBox(
                        badge = {
                            if (state.layers.isNotEmpty()) {
                                Badge(containerColor = StudioColors.Primary) {
                                    Text("${state.layers.size}", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    ) {
                        IconButton(onClick = { showLayersSheet = true }) {
                            Icon(Icons.Rounded.Layers, contentDescription = "Layers", tint = StudioColors.TextPrimary)
                        }
                    }
                    Button(
                        onClick = { showExportDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Export", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(StudioColors.CanvasBg)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                val aspect = (state.canvasWidth.toFloat() / state.canvasHeight.toFloat()).coerceIn(0.3f, 3f)
                Box(
                    modifier = Modifier
                        .aspectRatio(aspect)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1A1D26))
                        .border(1.dp, StudioColors.CardBorder, RoundedCornerShape(8.dp))
                        .onSizeChanged { canvasBoxSize = it }
                        .pointerInput(state.isDrawingMode, state.selectedLayerId) {
                            if (state.isDrawingMode) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val p = BrushPoint(
                                            (offset.x / canvasBoxSize.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                                            (offset.y / canvasBoxSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        )
                                        activeStrokePoints = listOf(p)
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val p = BrushPoint(
                                            (change.position.x / canvasBoxSize.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                                            (change.position.y / canvasBoxSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        )
                                        activeStrokePoints = activeStrokePoints + p
                                    },
                                    onDragEnd = {
                                        viewModel.addBrushStroke(activeStrokePoints)
                                        activeStrokePoints = emptyList()
                                    }
                                )
                            } else {
                                detectTransformGestures { _, pan, zoom, rotation ->
                                    val scaleToCanvas = state.canvasWidth.toFloat() / canvasBoxSize.width.coerceAtLeast(1)
                                    viewModel.transformSelectedLayer(
                                        dx = pan.x * scaleToCanvas,
                                        dy = pan.y * scaleToCanvas,
                                        scaleFactor = zoom,
                                        rotationDelta = rotation
                                    )
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    state.renderedPreview?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Canvas Preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (activeStrokePoints.size > 1) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                            val path = Path().apply {
                                moveTo(activeStrokePoints.first().x * size.width, activeStrokePoints.first().y * size.height)
                                activeStrokePoints.drop(1).forEach {
                                    lineTo(it.x * size.width, it.y * size.height)
                                }
                            }
                            drawPath(
                                path = path,
                                color = if (state.brushIsEraser) Color.Gray else Color(state.brushColorArgb),
                                style = Stroke(
                                    width = state.brushSize * (size.width / state.canvasWidth.coerceAtLeast(1)),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }

                    if (state.isComparingOriginal) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                        ) {
                            Text(
                                text = "ORIGINAL",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (state.isProcessingAi) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = StudioColors.AccentCyan)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = state.aiStatusMessage ?: "Processing AI...",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            ActiveToolPanel(
                state = state,
                viewModel = viewModel,
                onAddOverlayPhoto = onPickOverlayImage
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F1219))
                    .padding(vertical = 8.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(EditorToolCategory.entries) { category ->
                    val isSelected = state.activeTool == category
                    val icon = when (category) {
                        EditorToolCategory.AI -> Icons.Rounded.AutoAwesome
                        EditorToolCategory.ADJUST -> Icons.Rounded.Tune
                        EditorToolCategory.FILTERS -> Icons.Rounded.Filter
                        EditorToolCategory.TEXT -> Icons.Rounded.TextFields
                        EditorToolCategory.DRAW -> Icons.Rounded.Brush
                        EditorToolCategory.STICKERS -> Icons.Rounded.Category
                        EditorToolCategory.CROP -> Icons.Rounded.Crop
                        EditorToolCategory.TEMPLATES -> Icons.Rounded.Dashboard
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) StudioColors.Primary.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable { viewModel.selectTool(category) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = category.label,
                            tint = if (isSelected) StudioColors.PrimaryGlow else StudioColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = category.label,
                            color = if (isSelected) StudioColors.PrimaryGlow else StudioColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }

    if (showLayersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLayersSheet = false },
            containerColor = StudioColors.SurfaceDark
        ) {
            LayersPanel(
                layers = state.layers,
                selectedLayerId = state.selectedLayerId,
                onSelectLayer = viewModel::selectLayer,
                onToggleVisibility = viewModel::toggleLayerVisibility,
                onToggleLock = viewModel::toggleLayerLock,
                onMoveLayer = viewModel::moveLayer,
                onDeleteLayer = viewModel::deleteLayer,
                onOpacityChange = viewModel::updateLayerOpacity,
                onBlendModeChange = viewModel::updateLayerBlendMode,
                onAddImageLayer = {
                    showLayersSheet = false
                    onPickOverlayImage()
                },
                onClose = { showLayersSheet = false }
            )
        }
    }

    if (showExportDialog) {
        ExportDialog(
            canvasWidth = state.canvasWidth,
            canvasHeight = state.canvasHeight,
            onDismiss = { showExportDialog = false },
            onSaveGallery = { fmt, q -> viewModel.exportToGallery(context, fmt, q) },
            onShare = { fmt, q -> viewModel.shareComposition(context, fmt, q) }
        )
    }
}
