package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.ui.components.FloatingBrowserOverlay
import com.example.ui.screens.elforum.ElForumScreen
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.viewmodel.CodexViewModel
import com.example.viewmodel.CrucibleForgeViewModel
import com.example.viewmodel.DiscussionViewModel
import com.example.viewmodel.ElForumViewModel
import com.example.viewmodel.FaundeskLogViewModel
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.PresenceViewModel

@Composable
fun MainConsortiumShell(
  presenceViewModel: PresenceViewModel,
  discussionViewModel: DiscussionViewModel,
  gameViewModel: GameViewModel,
  codexViewModel: CodexViewModel,
  elForumViewModel: ElForumViewModel,
  faundeskLogViewModel: FaundeskLogViewModel,
  crucibleForgeViewModel: CrucibleForgeViewModel,
  isSignedIn: Boolean,
  onRequestSignIn: () -> Unit,
  onSignOut: () -> Unit,
  forumNavSignal: Int = 0,
  targetForumDispatchId: String? = null,
  onTargetForumDispatchConsumed: () -> Unit = {}
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }
  // 0: Project (Front Screen), 1: Briefings, 2: Forum (el.forum + Chambers), 3: 10% Sim, 4: Ledger (Crucible Ledger + Faundesk Log + Codex)
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var showPaintCanvas by rememberSaveable { mutableStateOf(false) }
  var showCloudChambers by rememberSaveable { mutableStateOf(false) }
  var showFloatingBrowser by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(forumNavSignal, targetForumDispatchId) {
    if (forumNavSignal > 0) {
      showPaintCanvas = false
      selectedTab = 2
      if (!targetForumDispatchId.isNullOrBlank()) {
        showCloudChambers = true
      }
    }
  }

  if (showPaintCanvas) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(ObsidianVoid)
        .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
      PaintCanvasScreen(
        onClose = { showPaintCanvas = false },
        onSendToBriefings = { bitmap, caption ->
          val prompt = if (caption.isBlank()) {
            "Examine this 2×3 visual sketch and offer constructive, neutral perspective on the concepts shown."
          } else {
            "Examine this 2×3 visual sketch titled \"$caption\" and offer constructive, neutral perspective on the concepts shown."
          }
          showPaintCanvas = false
          selectedTab = 1
          presenceViewModel.sendMessage(userText = prompt, photoBitmap = bitmap)
        }
      )
    }
    return
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    val isWideScreen = maxWidth >= 600.dp

    if (isWideScreen) {
      // Tablet / Foldable: Side Navigation Rail layout
      Row(modifier = Modifier.fillMaxSize()) {
        NavigationRail(
          containerColor = BasaltSurface,
          contentColor = AlabasterWhite
        ) {
          NavigationRailItem(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            icon = { Icon(Icons.Default.Public, contentDescription = "Home") },
            label = { Text("Project", fontFamily = SpaceGroteskFontFamily, fontSize = 11.sp) },
            colors = NavigationRailItemDefaults.colors(
              selectedIconColor = OnAmberGold,
              selectedTextColor = AmberGold,
              indicatorColor = AmberGold,
              unselectedIconColor = MutedSlate,
              unselectedTextColor = MutedSlate
            ),
            modifier = Modifier.testTag("nav_project_tab")
          )
          NavigationRailItem(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Brief") },
            label = { Text("Brief", fontFamily = SpaceGroteskFontFamily, fontSize = 11.sp) },
            colors = NavigationRailItemDefaults.colors(
              selectedIconColor = OnAmberGold,
              selectedTextColor = AmberGold,
              indicatorColor = AmberGold,
              unselectedIconColor = MutedSlate,
              unselectedTextColor = MutedSlate
            ),
            modifier = Modifier.testTag("nav_presence_tab")
          )
          NavigationRailItem(
            selected = selectedTab == 2,
            onClick = { selectedTab = 2 },
            icon = { Icon(Icons.Default.Forum, contentDescription = "Concertated Forum") },
            label = { Text("Forum", fontFamily = SpaceGroteskFontFamily, fontSize = 11.sp) },
            colors = NavigationRailItemDefaults.colors(
              selectedIconColor = OnAmberGold,
              selectedTextColor = AmberGold,
              indicatorColor = AmberGold,
              unselectedIconColor = MutedSlate,
              unselectedTextColor = MutedSlate
            ),
            modifier = Modifier.testTag("nav_chambers_tab")
          )
          NavigationRailItem(
            selected = selectedTab == 3,
            onClick = { selectedTab = 3 },
            icon = { Icon(Icons.Default.PlayArrow, contentDescription = "10% Sim") },
            label = { Text("10% Sim", fontFamily = SpaceGroteskFontFamily, fontSize = 11.sp) },
            colors = NavigationRailItemDefaults.colors(
              selectedIconColor = OnAmberGold,
              selectedTextColor = AmberGold,
              indicatorColor = AmberGold,
              unselectedIconColor = MutedSlate,
              unselectedTextColor = MutedSlate
            ),
            modifier = Modifier.testTag("nav_game_tab")
          )
          NavigationRailItem(
            selected = selectedTab == 4,
            onClick = { selectedTab = 4 },
            icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Crucible Ledger") },
            label = { Text("Ledger", fontFamily = SpaceGroteskFontFamily, fontSize = 11.sp) },
            colors = NavigationRailItemDefaults.colors(
              selectedIconColor = OnAmberGold,
              selectedTextColor = AmberGold,
              indicatorColor = AmberGold,
              unselectedIconColor = MutedSlate,
              unselectedTextColor = MutedSlate
            ),
            modifier = Modifier.testTag("nav_codex_tab")
          )

          Spacer(modifier = Modifier.weight(1f))

          if (isSignedIn) {
            IconButton(
              onClick = {
                performSignOut(context, credentialManager, onSignOut, scope)
              },
              modifier = Modifier
                .padding(bottom = 16.dp)
                .size(48.dp)
                .testTag("sign_out_button")
            ) {
              Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign Out", tint = MutedSlate)
            }
          } else {
            IconButton(
              onClick = onRequestSignIn,
              modifier = Modifier
                .padding(bottom = 16.dp)
                .size(48.dp)
                .testTag("sign_in_button")
            ) {
              Icon(Icons.AutoMirrored.Filled.Login, contentDescription = "Sign In", tint = AmberGold)
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          ShellContent(
            selectedTab = selectedTab,
            showCloudChambers = showCloudChambers,
            onSetShowCloudChambers = { showCloudChambers = it },
            presenceViewModel = presenceViewModel,
            discussionViewModel = discussionViewModel,
            gameViewModel = gameViewModel,
            codexViewModel = codexViewModel,
            elForumViewModel = elForumViewModel,
            faundeskLogViewModel = faundeskLogViewModel,
            crucibleForgeViewModel = crucibleForgeViewModel,
            isSignedIn = isSignedIn,
            onRequestSignIn = onRequestSignIn,
            onNavigateTab = { selectedTab = it },
            onOpenCanvas = { showPaintCanvas = true },
            onOpenCrucibleForging = { showFloatingBrowser = true },
            targetForumDispatchId = targetForumDispatchId,
            onTargetForumDispatchConsumed = onTargetForumDispatchConsumed
          )
        }
      }
    } else {
      // Phone: Top status header + Bottom Navigation Bar layout
      Scaffold(
        containerColor = ObsidianVoid,
        topBar = {
          Column(modifier = Modifier.fillMaxWidth().background(BasaltSurface)) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "AFFECT WARRANT",
                fontFamily = CinzelFontFamily,
                fontSize = 13.sp,
                letterSpacing = 1.4.sp,
                color = AmberGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
              )

              if (isSignedIn) {
                IconButton(
                  onClick = {
                    performSignOut(context, credentialManager, onSignOut, scope)
                  },
                  modifier = Modifier.size(48.dp).testTag("sign_out_button")
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Sign Out",
                    tint = MutedSlate
                  )
                }
              } else {
                TextButton(
                  onClick = onRequestSignIn,
                  modifier = Modifier.testTag("sign_in_button")
                ) {
                  Text(
                    text = "Sign In",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 12.sp,
                    color = AmberGold
                  )
                }
              }
            }
            HorizontalDivider(color = OutlineBorder, thickness = 1.dp)
          }
        },
        bottomBar = {
          NavigationBar(
            containerColor = BasaltSurface,
            contentColor = MutedSlate,
            modifier = Modifier
              .windowInsetsPadding(WindowInsets.navigationBars)
              .testTag("consortium_navigation_bar")
          ) {
            NavigationBarItem(
              selected = selectedTab == 0,
              onClick = { selectedTab = 0 },
              icon = { Icon(Icons.Default.Public, contentDescription = "Home") },
              label = { Text("Project", fontFamily = SpaceGroteskFontFamily, fontSize = 10.sp, maxLines = 1) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OnAmberGold,
                selectedTextColor = AmberGold,
                indicatorColor = AmberGold,
                unselectedIconColor = MutedSlate,
                unselectedTextColor = MutedSlate
              ),
              modifier = Modifier.testTag("nav_project_tab")
            )
            NavigationBarItem(
              selected = selectedTab == 1,
              onClick = { selectedTab = 1 },
              icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Brief") },
              label = { Text("Brief", fontFamily = SpaceGroteskFontFamily, fontSize = 10.sp, maxLines = 1) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OnAmberGold,
                selectedTextColor = AmberGold,
                indicatorColor = AmberGold,
                unselectedIconColor = MutedSlate,
                unselectedTextColor = MutedSlate
              ),
              modifier = Modifier.testTag("nav_presence_tab")
            )
            NavigationBarItem(
              selected = selectedTab == 2,
              onClick = { selectedTab = 2 },
              icon = { Icon(Icons.Default.Forum, contentDescription = "Concertated Forum") },
              label = { Text("Forum", fontFamily = SpaceGroteskFontFamily, fontSize = 10.sp, maxLines = 1) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OnAmberGold,
                selectedTextColor = AmberGold,
                indicatorColor = AmberGold,
                unselectedIconColor = MutedSlate,
                unselectedTextColor = MutedSlate
              ),
              modifier = Modifier.testTag("nav_chambers_tab")
            )
            NavigationBarItem(
              selected = selectedTab == 3,
              onClick = { selectedTab = 3 },
              icon = { Icon(Icons.Default.PlayArrow, contentDescription = "10% Sim") },
              label = { Text("10% Sim", fontFamily = SpaceGroteskFontFamily, fontSize = 10.sp, maxLines = 1) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OnAmberGold,
                selectedTextColor = AmberGold,
                indicatorColor = AmberGold,
                unselectedIconColor = MutedSlate,
                unselectedTextColor = MutedSlate
              ),
              modifier = Modifier.testTag("nav_game_tab")
            )
            NavigationBarItem(
              selected = selectedTab == 4,
              onClick = { selectedTab = 4 },
              icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Crucible Ledger") },
              label = { Text("Ledger", fontFamily = SpaceGroteskFontFamily, fontSize = 10.sp, maxLines = 1) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OnAmberGold,
                selectedTextColor = AmberGold,
                indicatorColor = AmberGold,
                unselectedIconColor = MutedSlate,
                unselectedTextColor = MutedSlate
              ),
              modifier = Modifier.testTag("nav_codex_tab")
            )
          }
        }
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
          ShellContent(
            selectedTab = selectedTab,
            showCloudChambers = showCloudChambers,
            onSetShowCloudChambers = { showCloudChambers = it },
            presenceViewModel = presenceViewModel,
            discussionViewModel = discussionViewModel,
            gameViewModel = gameViewModel,
            codexViewModel = codexViewModel,
            elForumViewModel = elForumViewModel,
            faundeskLogViewModel = faundeskLogViewModel,
            crucibleForgeViewModel = crucibleForgeViewModel,
            isSignedIn = isSignedIn,
            onRequestSignIn = onRequestSignIn,
            onNavigateTab = { selectedTab = it },
            onOpenCanvas = { showPaintCanvas = true },
            onOpenCrucibleForging = { showFloatingBrowser = true },
            targetForumDispatchId = targetForumDispatchId,
            onTargetForumDispatchConsumed = onTargetForumDispatchConsumed
          )
        }
      }
    }

    if (showFloatingBrowser) {
      FloatingBrowserOverlay(
        onClose = { showFloatingBrowser = false }
      )
    }
  }
}

@Composable
private fun ShellContent(
  selectedTab: Int,
  showCloudChambers: Boolean,
  onSetShowCloudChambers: (Boolean) -> Unit,
  presenceViewModel: PresenceViewModel,
  discussionViewModel: DiscussionViewModel,
  gameViewModel: GameViewModel,
  codexViewModel: CodexViewModel,
  elForumViewModel: ElForumViewModel,
  faundeskLogViewModel: FaundeskLogViewModel,
  crucibleForgeViewModel: CrucibleForgeViewModel,
  isSignedIn: Boolean,
  onRequestSignIn: () -> Unit,
  onNavigateTab: (Int) -> Unit,
  onOpenCanvas: () -> Unit = {},
  onOpenCrucibleForging: () -> Unit = {},
  targetForumDispatchId: String? = null,
  onTargetForumDispatchConsumed: () -> Unit = {}
) {
  val sessionLedger by gameViewModel.sessionLedger.collectAsState()
  val pastGameRuns by gameViewModel.pastGameRuns.collectAsState()

  when (selectedTab) {
    0 -> GlobalConsortiumHomeScreen(
      isSignedIn = isSignedIn,
      sessionLedger = sessionLedger,
      pastGameRuns = pastGameRuns,
      onNavigateTab = onNavigateTab,
      onOpenGlobalBriefing = {
        onNavigateTab(1)
        presenceViewModel.generateGlobalPerspectivesBriefing()
      },
      onOpenCanvas = onOpenCanvas,
      onOpenCrucibleForging = onOpenCrucibleForging,
      onBroadcastRun = { run ->
        if (!isSignedIn) {
          onRequestSignIn()
        } else {
          discussionViewModel.broadcastSimulationOutcome(
            taxRatePercent = run.taxRatePercent,
            treasuryMillions = run.finalTreasury,
            avgTrust = run.civicTrust,
            avgInfra = run.infrastructureHealth,
            outcomeMessage = run.outcome.ifBlank { "Crucible Ledger run (${run.ticksSurvived}/100 cycles)" }
          ) {
            onSetShowCloudChambers(true)
            onNavigateTab(2)
          }
        }
      },
      onRequestSignIn = onRequestSignIn
    )
    1 -> PresenceScreen(
      viewModel = presenceViewModel,
      isSignedIn = isSignedIn,
      onRequestSignIn = onRequestSignIn,
      onNavigateToCodex = { onNavigateTab(4) },
      onNavigateToChambers = {
        onSetShowCloudChambers(true)
        onNavigateTab(2)
      }
    )
    2 -> {
      if (showCloudChambers) {
        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(BasaltSurface)
              .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "CLOUD CHAMBERS · 10% PROPOSAL BOARD",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              color = MutedSlate
            )
            TextButton(
              onClick = { onSetShowCloudChambers(false) },
              modifier = Modifier.testTag("chambers_back_to_elforum")
            ) {
              Text(
                text = "Open Broadside",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 11.sp,
                color = AmberGold
              )
            }
          }
          HorizontalDivider(color = OutlineBorder, thickness = 1.dp)
          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            DiscussionChambersScreen(
              viewModel = discussionViewModel,
              isSignedIn = isSignedIn,
              targetDispatchId = targetForumDispatchId,
              onTargetDispatchConsumed = onTargetForumDispatchConsumed
            )
          }
        }
      } else {
        ElForumScreen(
          viewModel = elForumViewModel,
          onOpenCloudChambers = { onSetShowCloudChambers(true) }
        )
      }
    }
    3 -> GameScreen(
      viewModel = gameViewModel,
      onBroadcastOutcomeToChambers = { taxRate, treasury, avgTrust, avgInfra, outcome ->
        if (!isSignedIn) {
          onRequestSignIn()
        } else {
          discussionViewModel.broadcastSimulationOutcome(
            taxRatePercent = taxRate,
            treasuryMillions = treasury,
            avgTrust = avgTrust,
            avgInfra = avgInfra,
            outcomeMessage = outcome
          ) {
            onSetShowCloudChambers(true)
            onNavigateTab(2)
          }
        }
      }
    )
    4 -> CrucibleLedgerScreen(
      forgeViewModel = crucibleForgeViewModel,
      faundeskViewModel = faundeskLogViewModel,
      codexViewModel = codexViewModel,
      sessionLedger = sessionLedger,
      pastGameRuns = pastGameRuns,
      isSignedIn = isSignedIn,
      onRequestSignIn = onRequestSignIn,
      onOpenCrucibleForging = onOpenCrucibleForging,
      onBroadcastRun = { run ->
        if (!isSignedIn) {
          onRequestSignIn()
        } else {
          discussionViewModel.broadcastSimulationOutcome(
            taxRatePercent = run.taxRatePercent,
            treasuryMillions = run.finalTreasury,
            avgTrust = run.civicTrust,
            avgInfra = run.infrastructureHealth,
            outcomeMessage = run.outcome.ifBlank { "Crucible Ledger run (${run.ticksSurvived}/100 cycles)" }
          ) {
            onSetShowCloudChambers(true)
            onNavigateTab(2)
          }
        }
      }
    )
  }
}
