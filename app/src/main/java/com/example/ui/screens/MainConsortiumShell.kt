package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Public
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.text.font.FontWeight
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
import com.example.viewmodel.PresenceViewModel

@Composable
fun MainConsortiumShell(
  presenceViewModel: PresenceViewModel,
  discussionViewModel: DiscussionViewModel,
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
  // 0: Project, 1: Brief, 2: Forum (10% tax conversation; optional el.forum broadside)
  // Crucible Ledger (CL) is opened ONLY via the single unobtrusive CL button (Fit All <-> Fullscreen).
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var showPaintCanvas by rememberSaveable { mutableStateOf(false) }
  var showCloudChambers by rememberSaveable { mutableStateOf(true) }
  var showCrucibleLedger by rememberSaveable { mutableStateOf(false) }
  var clInitialTab by rememberSaveable { mutableIntStateOf(0) }
  var showFloatingBrowser by rememberSaveable { mutableStateOf(false) }
  var browserStartExpanded by rememberSaveable { mutableStateOf(false) }
  var closeBrowserToForum by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(forumNavSignal, targetForumDispatchId) {
    if (forumNavSignal > 0) {
      showPaintCanvas = false
      showCrucibleLedger = false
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
            onClick = {
              if (selectedTab != 2) {
                selectedTab = 2
                showCloudChambers = false
                browserStartExpanded = true
                closeBrowserToForum = true
                showFloatingBrowser = true
              }
            },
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
          Spacer(modifier = Modifier.weight(1f))

          // Single unobtrusive CL toggle button (wide-screen rail)
          IconButton(
            onClick = {
              clInitialTab = 0
              showCrucibleLedger = !showCrucibleLedger
            },
            modifier = Modifier
              .size(48.dp)
              .testTag("single_cl_toggle_button")
          ) {
            Icon(
              imageVector = Icons.Default.LocalFireDepartment,
              contentDescription = "Toggle Crucible Ledger",
              tint = if (showCrucibleLedger) AmberGold else MutedSlate.copy(alpha = 0.78f),
              modifier = Modifier.size(19.dp)
            )
          }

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
            elForumViewModel = elForumViewModel,
            onNavigateTab = { selectedTab = it },
            onOpenCanvas = { showPaintCanvas = true },
            onOpenCodexInCl = {
              clInitialTab = 2
              showCrucibleLedger = true
            },
            onOpenFullScreenBrowser = {
              browserStartExpanded = true
              closeBrowserToForum = true
              showFloatingBrowser = true
            },
            isSignedIn = isSignedIn,
            onRequestSignIn = onRequestSignIn,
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

              Row(verticalAlignment = Alignment.CenterVertically) {
                // Single unobtrusive CL toggle button (opens Crucible Ledger fullscreen / fit all)
                TextButton(
                  onClick = {
                    clInitialTab = 0
                    showCrucibleLedger = !showCrucibleLedger
                  },
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("single_cl_toggle_button")
                ) {
                  Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Open Crucible Ledger",
                    tint = if (showCrucibleLedger) AmberGold else MutedSlate.copy(alpha = 0.78f),
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.size(3.dp))
                  Text(
                    text = "CL",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = if (showCrucibleLedger) AmberGold else MutedSlate.copy(alpha = 0.78f)
                  )
                }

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
              onClick = {
                if (selectedTab != 2) {
                  selectedTab = 2
                  showCloudChambers = false
                  browserStartExpanded = true
                  closeBrowserToForum = true
                  showFloatingBrowser = true
                }
              },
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
            elForumViewModel = elForumViewModel,
            onNavigateTab = { selectedTab = it },
            onOpenCanvas = { showPaintCanvas = true },
            onOpenCodexInCl = {
              clInitialTab = 2
              showCrucibleLedger = true
            },
            onOpenFullScreenBrowser = {
              browserStartExpanded = true
              closeBrowserToForum = true
              showFloatingBrowser = true
            },
            isSignedIn = isSignedIn,
            onRequestSignIn = onRequestSignIn,
            targetForumDispatchId = targetForumDispatchId,
            onTargetForumDispatchConsumed = onTargetForumDispatchConsumed
          )
        }
      }
    }

    // Single fullscreen Crucible Ledger overlay (Fit All <-> Fullscreen toggle inside)
    if (showCrucibleLedger) {
      CrucibleLedgerScreen(
        forgeViewModel = crucibleForgeViewModel,
        faundeskViewModel = faundeskLogViewModel,
        codexViewModel = codexViewModel,
        isSignedIn = isSignedIn,
        initialTab = clInitialTab,
        onOpenCrucibleForging = {
          browserStartExpanded = false
          closeBrowserToForum = false
          showFloatingBrowser = true
        },
        onClose = { showCrucibleLedger = false },
        modifier = Modifier.fillMaxSize()
      )
    }

    if (showFloatingBrowser) {
      FloatingBrowserOverlay(
        startExpanded = browserStartExpanded,
        onClose = {
          showFloatingBrowser = false
          if (closeBrowserToForum) {
            showCloudChambers = true
            closeBrowserToForum = false
          }
        }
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
  elForumViewModel: ElForumViewModel,
  isSignedIn: Boolean,
  onRequestSignIn: () -> Unit,
  onNavigateTab: (Int) -> Unit,
  onOpenCanvas: () -> Unit = {},
  onOpenCodexInCl: () -> Unit = {},
  onOpenFullScreenBrowser: () -> Unit = {},
  targetForumDispatchId: String? = null,
  onTargetForumDispatchConsumed: () -> Unit = {}
) {
  when (selectedTab) {
    0 -> GlobalConsortiumHomeScreen(
      isSignedIn = isSignedIn,
      onNavigateTab = onNavigateTab,
      onOpenGlobalBriefing = {
        onNavigateTab(1)
        presenceViewModel.generateGlobalPerspectivesBriefing()
      },
      onOpenCanvas = onOpenCanvas,
      onRequestSignIn = onRequestSignIn
    )
    1 -> PresenceScreen(
      viewModel = presenceViewModel,
      isSignedIn = isSignedIn,
      onRequestSignIn = onRequestSignIn,
      onNavigateToCodex = onOpenCodexInCl,
      onNavigateToChambers = {
        onSetShowCloudChambers(true)
        onNavigateTab(2)
      }
    )
    else -> {
      if (showCloudChambers) {
        // Regular Forum hosts the 10% tax conversation (kept out of el.forum).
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
              text = "FORUM · VIEWS & LIVE DISCUSSION",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              color = MutedSlate
            )
            TextButton(
              onClick = { onSetShowCloudChambers(false) },
              modifier = Modifier.testTag("chambers_back_to_elforum")
            ) {
              Text(
                text = "el.forum",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = MutedSlate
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
          onOpenCloudChambers = { onSetShowCloudChambers(true) },
          onOpenFullScreenBrowser = onOpenFullScreenBrowser
        )
      }
    }
  }
}
