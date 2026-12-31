package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AetherViolet
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.DimSlate
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurplusGreen

private data class PaintStroke(
  val points: List<Offset>, // Normalized 0f..1f coordinates
  val color: Color,
  val widthFraction: Float // Relative to canvas width
)

private fun renderSketchToBitmap(
  strokes: List<PaintStroke>,
  showGrid2x3: Boolean,
  caption: String,
  textFade: Float,
  width: Int = 768,
  height: Int = 1152
): Bitmap {
  val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
  val canvas = AndroidCanvas(bitmap)
  canvas.drawColor(ObsidianVoid.toArgb())

  if (showGrid2x3) {
    val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = OutlineBorder.toArgb()
      strokeWidth = 3f
      style = Paint.Style.STROKE
      alpha = 180
    }
    canvas.drawLine(width / 2f, 0f, width / 2f, height.toFloat(), gridPaint)
    canvas.drawLine(0f, height / 3f, width.toFloat(), height / 3f, gridPaint)
    canvas.drawLine(0f, height * 2f / 3f, width.toFloat(), height * 2f / 3f, gridPaint)

    if (textFade > 0.02f) {
      val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = MutedSlate.toArgb()
        textSize = 26f
        alpha = (textFade * 210).toInt().coerceIn(0, 255)
      }
      var index = 1
      for (row in 0 until 3) {
        for (col in 0 until 2) {
          canvas.drawText("$index", col * (width / 2f) + 18f, row * (height / 3f) + 34f, labelPaint)
          index++
        }
      }
    }
  }

  strokes.forEach { stroke ->
    if (stroke.points.isEmpty()) return@forEach
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = stroke.color.toArgb()
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
      strokeWidth = (stroke.widthFraction * width).coerceAtLeast(3f)
    }
    if (stroke.points.size == 1) {
      val pt = stroke.points.first()
      canvas.drawPoint(pt.x * width, pt.y * height, paint)
    } else {
      val path = AndroidPath().apply {
        moveTo(stroke.points.first().x * width, stroke.points.first().y * height)
        for (i in 1 until stroke.points.size) {
          lineTo(stroke.points[i].x * width, stroke.points[i].y * height)
        }
      }
      canvas.drawPath(path, paint)
    }
  }

  if (caption.isNotBlank() && textFade > 0.02f) {
    val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AlabasterWhite.toArgb()
      textSize = 34f
      textAlign = Paint.Align.CENTER
      alpha = (textFade * 255).toInt().coerceIn(0, 255)
    }
    canvas.drawText(caption.take(64), width / 2f, height - 42f, captionPaint)
  }

  return bitmap
}

@Composable
fun PaintCanvasScreen(
  onClose: () -> Unit,
  onSendToBriefings: (Bitmap, String) -> Unit
) {
  BackHandler(onBack = onClose)

  val palette = remember {
    listOf(
      AmberGold to "Gold",
      EmpiricalCyan to "Cyan",
      AetherViolet to "Violet",
      AlabasterWhite to "White",
      SurplusGreen to "Green",
      DeficitRed to "Red",
      ObsidianVoid to "Erase"
    )
  }

  var selectedColor by remember { mutableStateOf(AmberGold) }
  var brushSizeDp by remember { mutableFloatStateOf(6f) }
  var showGrid2x3 by remember { mutableStateOf(true) }
  var textFade by remember { mutableFloatStateOf(0.55f) }
  var overlayCaption by remember { mutableStateOf("") }
  var canvasSize by remember { mutableStateOf(IntSize.Zero) }

  val strokes = remember { mutableStateListOf<PaintStroke>() }
  val activePoints = remember { mutableStateListOf<Offset>() }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .padding(horizontal = 12.dp, vertical = 8.dp)
      .testTag("paint_canvas_screen")
  ) {
    // Top Studio Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onClose,
          modifier = Modifier.size(48.dp).testTag("canvas_back_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = AlabasterWhite
          )
        }
        Column {
          Text(
            text = "2×3 PAINT CANVAS",
            fontFamily = CinzelFontFamily,
            fontSize = 16.sp,
            letterSpacing = 1.sp,
            color = AmberGold
          )
          Text(
            text = if (showGrid2x3) "6-panel grid · freehand" else "Open freehand canvas",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = MutedSlate
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { showGrid2x3 = !showGrid2x3 },
          modifier = Modifier.size(48.dp).testTag("canvas_grid_toggle")
        ) {
          Icon(
            imageVector = Icons.Default.GridView,
            contentDescription = "Toggle 2x3 grid",
            tint = if (showGrid2x3) EmpiricalCyan else MutedSlate
          )
        }
        IconButton(
          onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
          enabled = strokes.isNotEmpty(),
          modifier = Modifier.size(48.dp).testTag("canvas_undo_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Undo,
            contentDescription = "Undo stroke",
            tint = if (strokes.isNotEmpty()) AlabasterWhite else DimSlate
          )
        }
        IconButton(
          onClick = {
            strokes.clear()
            activePoints.clear()
          },
          enabled = strokes.isNotEmpty() || activePoints.isNotEmpty(),
          modifier = Modifier.size(48.dp).testTag("canvas_clear_button")
        ) {
          Icon(
            imageVector = Icons.Default.DeleteOutline,
            contentDescription = "Clear canvas",
            tint = if (strokes.isNotEmpty()) DeficitRed else DimSlate
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Main 2:3 Aspect Ratio Drawing Canvas
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      contentAlignment = Alignment.Center
    ) {
      Box(
        modifier = Modifier
          .aspectRatio(2f / 3f)
          .fillMaxSize()
          .clip(RoundedCornerShape(12.dp))
          .background(ObsidianVoid)
          .border(BorderStroke(1.dp, OutlineBorder), RoundedCornerShape(12.dp))
          .onSizeChanged { canvasSize = it }
          .pointerInput(selectedColor, brushSizeDp) {
            detectDragGestures(
              onDragStart = { startOffset ->
                val w = size.width.toFloat().coerceAtLeast(1f)
                val h = size.height.toFloat().coerceAtLeast(1f)
                activePoints.clear()
                activePoints.add(
                  Offset(
                    (startOffset.x / w).coerceIn(0f, 1f),
                    (startOffset.y / h).coerceIn(0f, 1f)
                  )
                )
              },
              onDrag = { change, _ ->
                change.consume()
                val w = size.width.toFloat().coerceAtLeast(1f)
                val h = size.height.toFloat().coerceAtLeast(1f)
                activePoints.add(
                  Offset(
                    (change.position.x / w).coerceIn(0f, 1f),
                    (change.position.y / h).coerceIn(0f, 1f)
                  )
                )
              },
              onDragEnd = {
                if (activePoints.isNotEmpty()) {
                  val w = size.width.toFloat().coerceAtLeast(1f)
                  strokes.add(
                    PaintStroke(
                      points = activePoints.toList(),
                      color = selectedColor,
                      widthFraction = (brushSizeDp * density) / w
                    )
                  )
                  activePoints.clear()
                }
              },
              onDragCancel = {
                activePoints.clear()
              }
            )
          }
          .testTag("paint_canvas_surface")
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          // Draw saved strokes
          strokes.forEach { stroke ->
            if (stroke.points.size == 1) {
              val pt = stroke.points.first()
              drawCircle(
                color = stroke.color,
                radius = (stroke.widthFraction * size.width) / 2f,
                center = Offset(pt.x * size.width, pt.y * size.height)
              )
            } else if (stroke.points.size > 1) {
              val path = Path().apply {
                moveTo(stroke.points.first().x * size.width, stroke.points.first().y * size.height)
                for (i in 1 until stroke.points.size) {
                  lineTo(stroke.points[i].x * size.width, stroke.points[i].y * size.height)
                }
              }
              drawPath(
                path = path,
                color = stroke.color,
                style = Stroke(
                  width = stroke.widthFraction * size.width,
                  cap = StrokeCap.Round,
                  join = StrokeJoin.Round
                )
              )
            }
          }

          // Draw active stroke in progress
          if (activePoints.size > 1) {
            val activePath = Path().apply {
              moveTo(activePoints.first().x * size.width, activePoints.first().y * size.height)
              for (i in 1 until activePoints.size) {
                lineTo(activePoints[i].x * size.width, activePoints[i].y * size.height)
              }
            }
            drawPath(
              path = activePath,
              color = selectedColor,
              style = Stroke(
                width = brushSizeDp.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
              )
            )
          }

          // Subtle 2x3 panel grid lines drawn above background
          if (showGrid2x3) {
            val gridColor = OutlineBorder.copy(alpha = 0.7f)
            drawLine(gridColor, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 1.5f)
            drawLine(gridColor, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), strokeWidth = 1.5f)
            drawLine(gridColor, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), strokeWidth = 1.5f)
          }
        }

        // Faded 2x3 panel numbers
        if (showGrid2x3 && textFade > 0.02f) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .alpha(textFade)
          ) {
            for (row in 0 until 3) {
              Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                for (col in 0 until 2) {
                  val num = row * 2 + col + 1
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxSize()
                      .padding(8.dp)
                  ) {
                    Text(
                      text = "$num",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 11.sp,
                      color = MutedSlate
                    )
                  }
                }
              }
            }
          }
        }

        // Faded overlay caption text
        if (overlayCaption.isNotBlank() && textFade > 0.02f) {
          Text(
            text = overlayCaption,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 14.sp,
            color = AlabasterWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .padding(horizontal = 16.dp, vertical = 12.dp)
              .alpha(textFade)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Color Palette Row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      palette.forEach { (color, name) ->
        val selected = selectedColor == color
        val isEraser = color == ObsidianVoid
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = if (selected) BasaltSurface else SmokedObsidian,
          border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) AmberGold else OutlineBorder),
          onClick = { selectedColor = color },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("canvas_color_${name.lowercase()}")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Box(
              modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color)
                .border(1.dp, if (isEraser) MutedSlate else Color.Transparent, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = name,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              color = if (selected) AlabasterWhite else MutedSlate
            )
          }
        }
      }
    }

    // Brush & Text Fade sliders
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "BRUSH ${brushSizeDp.toInt()}dp",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 10.sp,
          color = MutedSlate
        )
        Slider(
          value = brushSizeDp,
          onValueChange = { brushSizeDp = it },
          valueRange = 2f..24f,
          colors = SliderDefaults.colors(
            thumbColor = AmberGold,
            activeTrackColor = AmberGold,
            inactiveTrackColor = DimSlate
          ),
          modifier = Modifier.testTag("canvas_brush_slider")
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "TEXT FADE ${(textFade * 100).toInt()}%",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 10.sp,
          color = EmpiricalCyan
        )
        Slider(
          value = textFade,
          onValueChange = { textFade = it },
          valueRange = 0f..1f,
          colors = SliderDefaults.colors(
            thumbColor = EmpiricalCyan,
            activeTrackColor = EmpiricalCyan,
            inactiveTrackColor = DimSlate
          ),
          modifier = Modifier.testTag("canvas_text_fade_slider")
        )
      }
    }

    // Optional caption + Send to Briefings
    Row(
      modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      OutlinedTextField(
        value = overlayCaption,
        onValueChange = { overlayCaption = it },
        singleLine = true,
        placeholder = {
          Text("Overlay text (fades above)...", fontSize = 12.sp, color = DimSlate)
        },
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = BasaltSurface,
          unfocusedContainerColor = BasaltSurface,
          focusedTextColor = AlabasterWhite,
          unfocusedTextColor = AlabasterWhite,
          focusedBorderColor = EmpiricalCyan,
          unfocusedBorderColor = OutlineBorder
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f).testTag("canvas_caption_input")
      )

      Button(
        onClick = {
          val bmp = renderSketchToBitmap(
            strokes = strokes.toList(),
            showGrid2x3 = showGrid2x3,
            caption = overlayCaption,
            textFade = textFade
          )
          onSendToBriefings(bmp, overlayCaption)
        },
        enabled = strokes.isNotEmpty() || overlayCaption.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = OnAmberGold),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(52.dp).testTag("canvas_send_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Send,
          contentDescription = "Send sketch to Briefings",
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Send", fontFamily = SpaceGroteskFontFamily, fontSize = 13.sp)
      }
    }
  }
}
