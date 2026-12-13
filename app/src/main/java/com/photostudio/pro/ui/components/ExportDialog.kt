package com.photostudio.pro.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.photostudio.pro.model.ExportFormat
import com.photostudio.pro.ui.theme.StudioColors

@Composable
fun ExportDialog(
    canvasWidth: Int,
    canvasHeight: Int,
    onDismiss: () -> Unit,
    onSaveGallery: (ExportFormat, Int) -> Unit,
    onShare: (ExportFormat, Int) -> Unit
) {
    var selectedFormat by remember { mutableStateOf(ExportFormat.PNG) }
    var quality by remember { mutableIntStateOf(95) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioColors.SurfaceDark,
        title = {
            Text(
                text = "Export Masterpiece",
                color = StudioColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Output Resolution: ${canvasWidth} × ${canvasHeight} px",
                    color = StudioColors.AccentCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text("Format", color = StudioColors.TextSecondary, fontSize = 12.sp)
                ExportFormat.entries.forEach { fmt ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        RadioButton(
                            selected = selectedFormat == fmt,
                            onClick = { selectedFormat = fmt }
                        )
                        Text(
                            text = fmt.label,
                            color = StudioColors.TextPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }

                if (selectedFormat != ExportFormat.PNG) {
                    Text(
                        text = "Compression Quality: $quality%",
                        color = StudioColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = quality.toFloat(),
                        onValueChange = { quality = it.toInt() },
                        valueRange = 50f..100f
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveGallery(selectedFormat, quality)
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = {
                    onShare(selectedFormat, quality)
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share")
            }
        }
    )
}
