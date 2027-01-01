package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.roundToInt

const val CRUCIBLE_FORGING_URL = "https://ehfudgeo.ai.studio/"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FloatingBrowserOverlay(
  initialUrl: String = CRUCIBLE_FORGING_URL,
  title: String = "Crucible Forging",
  startExpanded: Boolean = false,
  onClose: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val density = LocalDensity.current

  var isExpanded by remember(startExpanded) { mutableStateOf(startExpanded) }
  var isMinimized by remember { mutableStateOf(false) }
  var offsetX by remember { mutableFloatStateOf(0f) }
  var offsetY by remember { mutableFloatStateOf(0f) }

  var currentUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
  var loadProgress by remember { mutableIntStateOf(0) }
  var isLoading by remember { mutableStateOf(true) }
  var canGoBack by remember { mutableStateOf(false) }
  var canGoForward by remember { mutableStateOf(false) }

  val webView = remember(context, initialUrl) {
    WebView(context).apply {
      settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        loadWithOverviewMode = true
        useWideViewPort = true
        builtInZoomControls = true
        displayZoomControls = false
        allowFileAccess = false
        allowContentAccess = false
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
      }
      webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
          val scheme = request?.url?.scheme?.lowercase() ?: return true
          return scheme != "https"
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
          super.onPageStarted(view, url, favicon)
          if (!url.isNullOrBlank()) currentUrl = url
          isLoading = true
          canGoBack = view?.canGoBack() == true
          canGoForward = view?.canGoForward() == true
        }

        override fun onPageFinished(view: WebView?, url: String?) {
          super.onPageFinished(view, url)
          if (!url.isNullOrBlank()) currentUrl = url
          isLoading = false
          loadProgress = 100
          canGoBack = view?.canGoBack() == true
          canGoForward = view?.canGoForward() == true
        }
      }
      webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
          loadProgress = newProgress
          isLoading = newProgress in 1..99
        }
      }
      loadUrl(initialUrl)
    }
  }

  DisposableEffect(webView) {
    onDispose {
      try {
        webView.stopLoading()
        webView.destroy()
      } catch (_: Exception) {
        // Ignore teardown issues
      }
    }
  }

  BackHandler(enabled = !isMinimized) {
    if (webView.canGoBack()) {
      webView.goBack()
    } else {
      onClose()
    }
  }

  val displayHost = remember(currentUrl) {
    runCatching { Uri.parse(currentUrl).host?.takeIf { it.isNotBlank() } }.getOrNull()
      ?: currentUrl.removePrefix("https://").trimEnd('/')
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .testTag("floating_browser_overlay")
  ) {
    val maxW = maxWidth
    val maxH = maxHeight

    if (isMinimized) {
      Surface(
        onClick = { isMinimized = false },
        shape = RoundedCornerShape(24.dp),
        color = BasaltSurface,
        border = BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.8f)),
        shadowElevation = 10.dp,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(end = 14.dp, bottom = 74.dp)
          .testTag("floating_browser_restore_pill")
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
        ) {
          Text(
            text = title,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = EmpiricalCyan
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = displayHost,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = MutedSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("floating_browser_minimized_close")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close floating browser",
              tint = MutedSlate,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
    } else {
      val windowWidth = if (isExpanded) maxW else (maxW * 0.92f).coerceAtMost(520.dp)
      val windowHeight = if (isExpanded) maxH else (maxH * 0.62f).coerceAtLeast(320.dp)

      val maxOffsetX = with(density) { ((maxW - windowWidth) / 2f).toPx().coerceAtLeast(0f) }
      val maxOffsetY = with(density) { ((maxH - windowHeight) / 2f).toPx().coerceAtLeast(0f) }

      Surface(
        shape = RoundedCornerShape(if (isExpanded) 0.dp else 16.dp),
        color = BasaltSurface,
        border = if (isExpanded) null else BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.7f)),
        shadowElevation = if (isExpanded) 0.dp else 14.dp,
        modifier = Modifier
          .align(Alignment.Center)
          .offset {
            if (isExpanded) {
              IntOffset.Zero
            } else {
              IntOffset(
                offsetX.coerceIn(-maxOffsetX, maxOffsetX).roundToInt(),
                offsetY.coerceIn(-maxOffsetY, maxOffsetY).roundToInt()
              )
            }
          }
          .width(windowWidth)
          .height(windowHeight)
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          // Floating title & drag handle bar
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(SmokedObsidian)
              .pointerInput(isExpanded) {
                if (!isExpanded) {
                  detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX = (offsetX + dragAmount.x).coerceIn(-maxOffsetX, maxOffsetX)
                    offsetY = (offsetY + dragAmount.y).coerceIn(-maxOffsetY, maxOffsetY)
                  }
                }
              }
              .padding(start = 8.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.DragIndicator,
              contentDescription = "Drag floating browser",
              tint = MutedSlate,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
              Text(
                text = title,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 11.sp,
                color = AlabasterWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = displayHost,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = EmpiricalCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            IconButton(
              onClick = { isMinimized = true },
              modifier = Modifier.testTag("floating_browser_minimize")
            ) {
              Icon(
                imageVector = Icons.Default.Minimize,
                contentDescription = "Minimize floating browser",
                tint = MutedSlate,
                modifier = Modifier.size(16.dp)
              )
            }
            IconButton(
              onClick = { isExpanded = !isExpanded },
              modifier = Modifier.testTag("floating_browser_expand")
            ) {
              Icon(
                imageVector = if (isExpanded) Icons.Default.CloseFullscreen else Icons.Default.OpenInFull,
                contentDescription = if (isExpanded) "Restore window size" else "Expand floating browser",
                tint = AmberGold,
                modifier = Modifier.size(15.dp)
              )
            }
            IconButton(
              onClick = onClose,
              modifier = Modifier.testTag("floating_browser_close")
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close floating browser",
                tint = AlabasterWhite,
                modifier = Modifier.size(16.dp)
              )
            }
          }

          // Compact back / forward / reload strip
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(BasaltSurface)
              .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
          ) {
            IconButton(
              onClick = { if (webView.canGoBack()) webView.goBack() },
              enabled = canGoBack
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Browser Back",
                tint = if (canGoBack) AlabasterWhite else OutlineBorder,
                modifier = Modifier.size(15.dp)
              )
            }
            IconButton(
              onClick = { if (webView.canGoForward()) webView.goForward() },
              enabled = canGoForward
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Browser Forward",
                tint = if (canGoForward) AlabasterWhite else OutlineBorder,
                modifier = Modifier.size(15.dp)
              )
            }
            IconButton(onClick = { webView.reload() }) {
              Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Reload page",
                tint = MutedSlate,
                modifier = Modifier.size(15.dp)
              )
            }
            Text(
              text = currentUrl,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              color = MutedSlate,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f).padding(end = 10.dp)
            )
          }

          if (isLoading) {
            LinearProgressIndicator(
              progress = { (loadProgress / 100f).coerceIn(0.05f, 1f) },
              color = EmpiricalCyan,
              trackColor = ObsidianVoid,
              modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
            )
          } else {
            HorizontalDivider(color = OutlineBorder, thickness = 0.8.dp)
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .background(ObsidianVoid)
          ) {
            AndroidView(
              factory = { webView },
              modifier = Modifier.fillMaxSize()
            )
          }
        }
      }
    }
  }
}
