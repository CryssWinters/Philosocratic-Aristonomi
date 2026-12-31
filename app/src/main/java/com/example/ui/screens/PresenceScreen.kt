package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.repository.CodexRepository
import com.example.ui.components.DelegateTemplatesBottomSheet
import com.example.ui.components.QuickResponsePillsRow
import com.example.ui.components.SpinningGCanvas
import com.example.ui.components.VoicePresenceModal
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
import com.example.viewmodel.BriefingModelMode
import com.example.viewmodel.PresenceUiState
import com.example.viewmodel.PresenceViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PresenceScreen(
  viewModel: PresenceViewModel,
  isSignedIn: Boolean,
  onRequestSignIn: () -> Unit,
  onNavigateToCodex: () -> Unit,
  onNavigateToChambers: () -> Unit = {}
) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsState()
  val chatHistory by viewModel.chatHistory.collectAsState()
  val activeWarrants by viewModel.activeWarrants.collectAsState()
  val draftWarrant by viewModel.draftWarrant.collectAsState()
  val modelMode by viewModel.modelMode.collectAsState()
  val searchGroundingEnabled by viewModel.searchGroundingEnabled.collectAsState()
  val grokConfigured = viewModel.grokConfigured
  val publishStatus by viewModel.publishStatus.collectAsState()
  val latestVoiceReplyEvent by viewModel.latestVoiceReplyEvent.collectAsState()

  var inputText by remember { mutableStateOf("") }
  var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var showVoiceModal by remember { mutableStateOf(false) }
  var showTemplatesSheet by remember { mutableStateOf(false) }
  var micDeniedNotice by remember { mutableStateOf(false) }
  var showPublishDialog by remember { mutableStateOf(false) }
  var selectedPublishSector by remember { mutableStateOf(CodexRepository.CONVENTION_SECTORS.first()) }
  var publishTitle by remember { mutableStateOf("Executive Convention Briefing") }

  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val listState = rememberLazyListState()

  LaunchedEffect(chatHistory.size) {
    if (chatHistory.isNotEmpty()) {
      listState.animateScrollToItem(chatHistory.lastIndex)
    }
  }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri: Uri? ->
    if (uri != null) {
      try {
        val originalBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
        } else {
          @Suppress("DEPRECATION")
          MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        val scaled = Bitmap.createScaledBitmap(originalBitmap, 512, 512, true)
        attachedBitmap = scaled
      } catch (_: Exception) {
      }
    }
  }

  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    if (isGranted) {
      micDeniedNotice = false
      showVoiceModal = true
    } else {
      micDeniedNotice = true
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .testTag("presence_screen")
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp)
    ) {
      // Header: Presence Core Status & Active Axiom Pulse
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "CONVENTION BRIEFINGS",
            fontFamily = CinzelFontFamily,
            fontSize = 17.sp,
            letterSpacing = 1.sp,
            color = AmberGold
          )
          val activeCount = activeWarrants.count { it.isActive }
          val modeSummary = when (modelMode) {
            BriefingModelMode.GEMINI ->
              if (searchGroundingEnabled) "Gemini · Search Grounded" else "Flash-Lite · Fast (No Search)"
            BriefingModelMode.GROK ->
              if (grokConfigured) "xAI Grok Ready" else "xAI Grok · Key Needed"
            BriefingModelMode.BOTH ->
              if (searchGroundingEnabled) "Dual · Search + Grok" else "Dual · Fast + Grok"
          }
          Text(
            text = "$activeCount Active Warrants · $modeSummary",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = when {
              modelMode == BriefingModelMode.GROK -> AetherViolet
              !searchGroundingEnabled && modelMode != BriefingModelMode.GROK -> SurplusGreen
              else -> MutedSlate
            }
          )
        }

        Box(modifier = Modifier.size(46.dp)) {
          SpinningGCanvas(
            modifier = Modifier.fillMaxSize(),
            isThinking = uiState is PresenceUiState.Connecting || uiState is PresenceUiState.Streaming
          )
        }
      }

      // AI Model Selector: Presence (Gemini) | Grok (xAI) | Both + Search/Fast Toggle
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "MODEL",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 10.sp,
          letterSpacing = 1.sp,
          color = DimSlate
        )
        BriefingModelMode.entries.forEach { mode ->
          val selected = modelMode == mode
          val accent = when (mode) {
            BriefingModelMode.GEMINI -> EmpiricalCyan
            BriefingModelMode.GROK -> AetherViolet
            BriefingModelMode.BOTH -> AmberGold
          }
          val tag = when (mode) {
            BriefingModelMode.GEMINI -> "mode_chip_gemini"
            BriefingModelMode.GROK -> "mode_chip_grok"
            BriefingModelMode.BOTH -> "mode_chip_both"
          }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (selected) accent.copy(alpha = 0.18f) else SmokedObsidian,
            border = androidx.compose.foundation.BorderStroke(
              1.dp,
              if (selected) accent else OutlineBorder
            ),
            onClick = { viewModel.setModelMode(mode) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag(tag)
          ) {
            Text(
              text = mode.label,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              color = if (selected) accent else MutedSlate,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
          }
        }

        if (modelMode != BriefingModelMode.GROK) {
          val groundingAccent = if (searchGroundingEnabled) EmpiricalCyan else SurplusGreen
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = groundingAccent.copy(alpha = 0.14f),
            border = androidx.compose.foundation.BorderStroke(1.dp, groundingAccent.copy(alpha = 0.7f)),
            onClick = { viewModel.toggleSearchGrounding() },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("toggle_search_grounding")
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Icon(
                imageVector = if (searchGroundingEnabled) Icons.Default.Public else Icons.Default.Bolt,
                contentDescription = if (searchGroundingEnabled) "Search grounding on. Tap for low-cost Fast mode." else "Fast low-cost mode on. Tap to enable Search grounding.",
                tint = groundingAccent,
                modifier = Modifier.size(12.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (searchGroundingEnabled) "Search" else "Fast",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = groundingAccent
              )
            }
          }
        }
      }

      if ((modelMode == BriefingModelMode.GROK || modelMode == BriefingModelMode.BOTH) && !grokConfigured) {
        Card(
          shape = RoundedCornerShape(8.dp),
          colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
          border = androidx.compose.foundation.BorderStroke(1.dp, AetherViolet.copy(alpha = 0.55f)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .testTag("grok_key_notice_card")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "Add XAI_API_KEY in the AI Studio Secrets panel to enable live xAI Grok (grok-4.7) replies.",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 11.sp,
              lineHeight = 16.sp,
              color = AlabasterWhite,
              modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { viewModel.setModelMode(BriefingModelMode.GEMINI) }) {
              Text("Use Presence", color = EmpiricalCyan, fontSize = 11.sp)
            }
          }
        }
      }

      // Quick Prompt Pills + Delegate Templates (Horizontal Scroll)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = AmberGold.copy(alpha = 0.18f),
          border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold),
          onClick = { showTemplatesSheet = true },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("open_templates_chip")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
          ) {
            Icon(
              imageVector = Icons.Default.LibraryBooks,
              contentDescription = "Open delegate prompt templates",
              tint = AmberGold,
              modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "Templates",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              color = AmberGold
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = SmokedObsidian,
          border = androidx.compose.foundation.BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.7f)),
          onClick = { viewModel.generateGlobalPerspectivesBriefing() },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("global_opinion_chip")
        ) {
          Text(
            text = "Global Opinion",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = EmpiricalCyan,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
          )
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = SmokedObsidian,
          border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold.copy(alpha = 0.65f)),
          onClick = { viewModel.generateExecutiveBriefing() },
          modifier = Modifier.testTag("executive_briefing_chip")
        ) {
          Text(
            text = "Executive Briefing",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = AmberGold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
          )
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = BasaltSurface,
          border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
          onClick = {
            inputText = "What are the main arguments for and against a suggested tax raise capped at 10% (never above) and related 10+ fiscal means?"
          },
          modifier = Modifier.testTag("prompt_10_percent_chip")
        ) {
          Text(
            text = "10+ Means",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = EmpiricalCyan,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
          )
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = BasaltSurface,
          border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
          onClick = {
            inputText = "Where should global opinion inform domestic presidential proposals, and what are the trade-offs around national sovereignty?"
          },
          modifier = Modifier.testTag("prompt_solidarity_chip")
        ) {
          Text(
            text = "Global vs Local",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = AetherViolet,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
          )
        }
      }

      if (micDeniedNotice) {
        Spacer(modifier = Modifier.height(6.dp))
        Card(
          shape = RoundedCornerShape(8.dp),
          colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
          border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "Microphone permission declined. You can continue via text or grant audio access later.",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 12.sp,
              color = AlabasterWhite,
              modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { micDeniedNotice = false }) {
              Text("Dismiss", color = AmberGold, fontSize = 11.sp)
            }
          }
        }
      }

      if (publishStatus != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Card(
          shape = RoundedCornerShape(8.dp),
          colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
          border = androidx.compose.foundation.BorderStroke(1.dp, SurplusGreen.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = publishStatus!!,
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 12.sp,
              color = SurplusGreen,
              modifier = Modifier.weight(1f)
            )
            TextButton(onClick = {
              viewModel.clearPublishStatus()
              onNavigateToChambers()
            }) {
              Text("Open Chambers", color = AmberGold, fontSize = 11.sp)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Chat Stream / Dialogue Thread
      LazyColumn(
        state = listState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(chatHistory) { msg ->
          val isUser = msg.role == "user"
          val isGrok = !isUser && msg.provider == "grok"
          val cardBorderColor = when {
            isUser -> OutlineBorder
            isGrok -> AetherViolet.copy(alpha = 0.5f)
            else -> EmpiricalCyan.copy(alpha = 0.35f)
          }
          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
          ) {
            Card(
              shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (isUser) 12.dp else 2.dp,
                bottomEnd = if (isUser) 2.dp else 12.dp
              ),
              colors = CardDefaults.cardColors(
                containerColor = if (isUser) SmokedObsidian else BasaltSurface
              ),
              border = androidx.compose.foundation.BorderStroke(1.dp, cardBorderColor),
              modifier = Modifier.fillMaxWidth(0.92f)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = when {
                      isUser -> "DELEGATE"
                      isGrok -> "GROK · xAI"
                      else -> "CONSORTIUM PRESENCE · GEMINI"
                    },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = when {
                      isUser -> MutedSlate
                      isGrok -> AetherViolet
                      else -> AmberGold
                    }
                  )

                  if (isGrok) {
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = SmokedObsidian,
                      border = androidx.compose.foundation.BorderStroke(1.dp, AetherViolet.copy(alpha = 0.45f))
                    ) {
                      Text(
                        text = "GROK 4.7",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = AetherViolet,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  } else if (!isUser && msg.isFastMode) {
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = SmokedObsidian,
                      border = androidx.compose.foundation.BorderStroke(1.dp, SurplusGreen.copy(alpha = 0.45f))
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      ) {
                        Icon(
                          imageVector = Icons.Default.Bolt,
                          contentDescription = "Fast low-cost mode without Search grounding",
                          tint = SurplusGreen,
                          modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                          text = "FAST · LITE",
                          fontFamily = JetBrainsMonoFontFamily,
                          fontSize = 9.sp,
                          color = SurplusGreen
                        )
                      }
                    }
                  } else if (!isUser && (msg.sources.isNotEmpty() || msg.searchQueries.isNotEmpty())) {
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = SmokedObsidian,
                      border = androidx.compose.foundation.BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.4f))
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      ) {
                        Icon(
                          imageVector = Icons.Default.Public,
                          contentDescription = "Google Search Grounded",
                          tint = EmpiricalCyan,
                          modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                          text = "GROUNDED",
                          fontFamily = JetBrainsMonoFontFamily,
                          fontSize = 9.sp,
                          color = EmpiricalCyan
                        )
                      }
                    }
                  }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                  text = msg.text,
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                  color = AlabasterWhite
                )

                // Clickable Google Search Grounding Sources
                if (msg.sources.isNotEmpty()) {
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(
                    text = "VERIFIED SOURCES",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                    color = MutedSlate
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                  ) {
                    msg.sources.take(5).forEach { source ->
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SmokedObsidian,
                        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
                        modifier = Modifier.clickable {
                          try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(source.uri))
                            context.startActivity(intent)
                          } catch (_: Exception) {
                          }
                        }
                      ) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                          Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = "Open source ${source.title}",
                            tint = EmpiricalCyan,
                            modifier = Modifier.size(12.dp)
                          )
                          Spacer(modifier = Modifier.width(5.dp))
                          Text(
                            text = source.domain.ifBlank { source.title },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = EmpiricalCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        if (uiState is PresenceUiState.Streaming) {
          val partial = (uiState as PresenceUiState.Streaming).partialResponse
          item {
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = BasaltSurface),
              border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
              modifier = Modifier.fillMaxWidth(0.92f)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Text(
                  text = "PRESENCE (STREAMING...)",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  letterSpacing = 1.sp,
                  color = AmberGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = partial,
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 14.sp,
                  lineHeight = 20.sp,
                  color = AlabasterWhite
                )
              }
            }
          }
        }

        if (uiState is PresenceUiState.Connecting) {
          item {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(8.dp)
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = AmberGold,
                strokeWidth = 2.dp
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = when (modelMode) {
                  BriefingModelMode.GEMINI ->
                    if (searchGroundingEnabled) "Consulting Empirical Codex & Search Grounding..."
                    else "Drafting in Fast mode (Flash-Lite)..."
                  BriefingModelMode.GROK -> "Querying xAI Grok (grok-4.7)..."
                  BriefingModelMode.BOTH ->
                    if (searchGroundingEnabled) "Consulting Gemini Grounding & xAI Grok..."
                    else "Consulting Fast Flash-Lite & xAI Grok..."
                },
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 12.sp,
                color = if (modelMode == BriefingModelMode.GROK) AetherViolet else MutedSlate
              )
            }
          }
        }

        if (uiState is PresenceUiState.Error) {
          val err = (uiState as PresenceUiState.Error).message
          item {
            Card(
              shape = RoundedCornerShape(8.dp),
              colors = CardDefaults.cardColors(containerColor = BasaltSurface),
              border = androidx.compose.foundation.BorderStroke(1.dp, DeficitRed),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = "Transmission Error: $err",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 12.sp,
                color = DeficitRed,
                modifier = Modifier.padding(12.dp)
              )
            }
          }
        }
      }

      // Briefing Actions Row: Distill Warrant + Publish to Chambers
      if (chatHistory.any { it.role == "presence" }) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
          Button(
            onClick = {
              if (isSignedIn) showPublishDialog = true else onRequestSignIn()
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = SmokedObsidian,
              contentColor = EmpiricalCyan
            ),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.5f)),
            modifier = Modifier.testTag("publish_briefing_button")
          ) {
            Icon(
              imageVector = Icons.Default.Campaign,
              contentDescription = "Publish to Chambers",
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Publish Briefing",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 12.sp
            )
          }

          Button(
            onClick = { viewModel.distillWarrantFromLastExchange() },
            colors = ButtonDefaults.buttonColors(
              containerColor = SmokedObsidian,
              contentColor = AmberGold
            ),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
            modifier = Modifier.testTag("distill_warrant_button")
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "Distill Warrant",
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Distill Warrant",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 12.sp
            )
          }
        }
      }

      // One-Tap Quick Response Pills above Composer
      val isBusy = uiState is PresenceUiState.Connecting || uiState is PresenceUiState.Streaming
      if (chatHistory.any { it.role == "presence" }) {
        QuickResponsePillsRow(
          enabled = !isBusy,
          onPillClick = { pill ->
            viewModel.sendMessage(
              userText = pill.prompt,
              overrideSearchGrounding = pill.needsSearch
            )
          },
          modifier = Modifier.padding(top = 2.dp)
        )
      }

      // Input Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(BasaltSurface)
            .border(1.dp, OutlineBorder, CircleShape)
            .testTag("attach_photo_button")
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Attach empirical photo",
            tint = if (attachedBitmap != null) EmpiricalCyan else MutedSlate
          )
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
          onClick = {
            val granted = ContextCompat.checkSelfPermission(
              context,
              Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
              micDeniedNotice = false
              showVoiceModal = true
            } else {
              micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
          },
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(BasaltSurface)
            .border(1.dp, OutlineBorder, CircleShape)
            .testTag("voice_presence_button")
        ) {
          Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = "Voice Presence conversation",
            tint = AmberGold
          )
        }

        Spacer(modifier = Modifier.width(6.dp))

        OutlinedTextField(
          value = inputText,
          onValueChange = { inputText = it },
          placeholder = {
            Text(
              text = when {
                attachedBitmap != null && modelMode == BriefingModelMode.GROK -> "Photo works best in Presence mode..."
                attachedBitmap != null -> "Photo attached. Ask Presence..."
                modelMode == BriefingModelMode.GROK -> "Ask Grok (xAI)..."
                modelMode == BriefingModelMode.BOTH -> "Compare Presence + Grok..."
                else -> "Ask or brief the Presence..."
              },
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 13.sp,
              color = DimSlate
            )
          },
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = BasaltSurface,
            unfocusedContainerColor = BasaltSurface,
            focusedTextColor = AlabasterWhite,
            unfocusedTextColor = AlabasterWhite,
            focusedBorderColor = AmberGold,
            unfocusedBorderColor = OutlineBorder
          ),
          shape = RoundedCornerShape(24.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("presence_input_field")
        )

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
          onClick = {
            val textToSend = inputText
            val bitmapToSend = attachedBitmap
            inputText = ""
            attachedBitmap = null
            viewModel.sendMessage(textToSend, bitmapToSend)
          },
          enabled = inputText.isNotBlank() || attachedBitmap != null,
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (inputText.isNotBlank() || attachedBitmap != null) AmberGold else BasaltSurface)
            .testTag("presence_send_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = "Send to Presence",
            tint = if (inputText.isNotBlank() || attachedBitmap != null) OnAmberGold else DimSlate
          )
        }
      }
    }

    // Delegate Prompt Templates Sheet
    if (showTemplatesSheet) {
      DelegateTemplatesBottomSheet(
        onDismiss = { showTemplatesSheet = false },
        onInsert = { template ->
          inputText = template.promptBody
          viewModel.setSearchGroundingEnabled(template.needsSearch)
          showTemplatesSheet = false
        },
        onSend = { template ->
          showTemplatesSheet = false
          viewModel.sendMessage(
            userText = template.promptBody,
            overrideSearchGrounding = template.needsSearch
          )
        }
      )
    }

    // Voice Presence Modal
    if (showVoiceModal) {
      VoicePresenceModal(
        uiState = uiState,
        latestVoiceReplyEvent = latestVoiceReplyEvent,
        onSpeakConsumed = { viewModel.clearVoiceReplyEvent() },
        onSendVoiceTranscript = { transcript ->
          viewModel.sendMessage(transcript, emitVoiceReply = true)
        },
        onDismiss = { showVoiceModal = false }
      )
    }

    // Publish Briefing to Discussion Chambers Dialog
    if (showPublishDialog) {
      AlertDialog(
        onDismissRequest = { showPublishDialog = false },
        containerColor = BasaltSurface,
        title = {
          Text(
            text = "PUBLISH TO CHAMBERS",
            fontFamily = CinzelFontFamily,
            fontSize = 16.sp,
            color = AmberGold
          )
        },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Select the Space Convention sector for this delegate briefing:",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 13.sp,
              color = MutedSlate
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              CodexRepository.CONVENTION_SECTORS.forEach { sector ->
                val selected = selectedPublishSector == sector
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = if (selected) AmberGold else SmokedObsidian,
                  border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (selected) AmberGold else OutlineBorder
                  ),
                  onClick = { selectedPublishSector = sector }
                ) {
                  Text(
                    text = sector,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = if (selected) OnAmberGold else AlabasterWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                  )
                }
              }
            }
            OutlinedTextField(
              value = publishTitle,
              onValueChange = { publishTitle = it },
              label = { Text("Briefing Subject", fontSize = 12.sp) },
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SmokedObsidian,
                unfocusedContainerColor = SmokedObsidian,
                focusedTextColor = AlabasterWhite,
                unfocusedTextColor = AlabasterWhite,
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = OutlineBorder
              ),
              modifier = Modifier.fillMaxWidth()
            )
          }
        },
        confirmButton = {
          Button(
            onClick = {
              val activeTitle = activeWarrants.firstOrNull { it.isActive }?.title
              viewModel.publishLastBriefingToChambers(
                sector = selectedPublishSector,
                customTitle = publishTitle,
                warrantRef = activeTitle
              )
              showPublishDialog = false
            },
            colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = OnAmberGold),
            modifier = Modifier.testTag("confirm_publish_briefing")
          ) {
            Text("Transmit", fontFamily = SpaceGroteskFontFamily)
          }
        },
        dismissButton = {
          TextButton(onClick = { showPublishDialog = false }) {
            Text("Cancel", color = MutedSlate)
          }
        }
      )
    }

    // Modal Bottom Sheet: Distilled Warrant Confirmation
    if (draftWarrant != null) {
      ModalBottomSheet(
        onDismissRequest = { viewModel.dismissDraftWarrant() },
        sheetState = sheetState,
        containerColor = BasaltSurface,
        scrimColor = Color.Black.copy(alpha = 0.7f)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
        ) {
          Text(
            text = "DISTILLED PHILOSOPHICAL WARRANT",
            fontFamily = CinzelFontFamily,
            fontSize = 16.sp,
            color = AmberGold
          )

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = draftWarrant!!.title,
            fontFamily = CinzelFontFamily,
            fontSize = 18.sp,
            color = AlabasterWhite
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "AFFECT: ",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              color = MutedSlate
            )
            Text(
              text = draftWarrant!!.affectName,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 12.sp,
              color = EmpiricalCyan
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "Empirical Anchor:",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = MutedSlate
          )
          Text(
            text = draftWarrant!!.empiricalAnchor,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 13.sp,
            color = AlabasterWhite
          )

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "Philosophical Warrant:",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = MutedSlate
          )
          Text(
            text = draftWarrant!!.philosophicalWarrant,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 13.sp,
            color = AmberGold
          )

          Spacer(modifier = Modifier.height(20.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Button(
              onClick = { viewModel.dismissDraftWarrant() },
              colors = ButtonDefaults.buttonColors(containerColor = SmokedObsidian, contentColor = MutedSlate),
              modifier = Modifier.weight(1f).height(48.dp)
            ) {
              Text("Discard", fontFamily = SpaceGroteskFontFamily)
            }

            Button(
              onClick = {
                if (!isSignedIn) {
                  onRequestSignIn()
                } else {
                  viewModel.saveDraftWarrant(draftWarrant!!) {
                    onNavigateToCodex()
                  }
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = OnAmberGold),
              modifier = Modifier.weight(1f).height(48.dp).testTag("save_warrant_button")
            ) {
              Text(if (isSignedIn) "Commit to Codex" else "Sign In to Save", fontFamily = SpaceGroteskFontFamily)
            }
          }
        }
      }
    }
  }
}
