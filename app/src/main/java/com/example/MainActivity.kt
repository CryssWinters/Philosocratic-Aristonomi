package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.screens.CloudSignInDialog
import com.example.ui.screens.MainConsortiumShell
import com.example.ui.screens.refreshPersistedSession
import com.example.ui.theme.AffectWarrantTheme
import com.example.util.configureAppCheck
import com.example.viewmodel.CodexViewModel
import com.example.viewmodel.CrucibleForgeViewModel
import com.example.viewmodel.DiscussionViewModel
import com.example.viewmodel.ElForumViewModel
import com.example.viewmodel.FaundeskLogViewModel
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.PresenceViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {

  private val presenceViewModel: PresenceViewModel by viewModels()
  private val discussionViewModel: DiscussionViewModel by viewModels()
  private val gameViewModel: GameViewModel by viewModels()
  private val codexViewModel: CodexViewModel by viewModels()
  private val elForumViewModel: ElForumViewModel by viewModels()
  private val faundeskLogViewModel: FaundeskLogViewModel by viewModels()
  private val crucibleForgeViewModel: CrucibleForgeViewModel by viewModels()

  private var forumNavSignal by mutableIntStateOf(0)
  private var targetForumDispatchId by mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // App Check with launch intent before any UI or Firebase operations
    configureAppCheck(this, intent)
    handleDeepLink(intent)

    enableEdgeToEdge()

    setContent {
      AffectWarrantTheme {
        AppRoot(
          presenceViewModel = presenceViewModel,
          discussionViewModel = discussionViewModel,
          gameViewModel = gameViewModel,
          codexViewModel = codexViewModel,
          elForumViewModel = elForumViewModel,
          faundeskLogViewModel = faundeskLogViewModel,
          crucibleForgeViewModel = crucibleForgeViewModel,
          forumNavSignal = forumNavSignal,
          targetForumDispatchId = targetForumDispatchId,
          onTargetForumDispatchConsumed = { targetForumDispatchId = null }
        )
      }
    }
  }

  override fun onStart() {
    super.onStart()
    // Silently warm/refresh an already persisted Firebase session on cold start or emulator wake.
    // Never signs the user out on transient offline errors and never launches a sign-in dialog.
    refreshPersistedSession()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    handleDeepLink(intent)
  }

  private fun handleDeepLink(intent: Intent?) {
    val data = intent?.data ?: return
    if (data.scheme == "elforum" && data.host == "forum") {
      targetForumDispatchId = data.pathSegments.firstOrNull()?.takeIf { it.isNotBlank() }
      forumNavSignal += 1
    }
  }
}

@Composable
fun AppRoot(
  presenceViewModel: PresenceViewModel,
  discussionViewModel: DiscussionViewModel,
  gameViewModel: GameViewModel,
  codexViewModel: CodexViewModel,
  elForumViewModel: ElForumViewModel,
  faundeskLogViewModel: FaundeskLogViewModel,
  crucibleForgeViewModel: CrucibleForgeViewModel,
  forumNavSignal: Int = 0,
  targetForumDispatchId: String? = null,
  onTargetForumDispatchConsumed: () -> Unit = {}
) {
  var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
  var showSignInDialog by remember { mutableStateOf(false) }

  DisposableEffect(Unit) {
    val authListener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    val idTokenListener = FirebaseAuth.IdTokenListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(authListener)
    Firebase.auth.addIdTokenListener(idTokenListener)
    onDispose {
      Firebase.auth.removeAuthStateListener(authListener)
      Firebase.auth.removeIdTokenListener(idTokenListener)
    }
  }

  // Open directly into the app with no startup Google sign-in prompt or blocking auth gate.
  MainConsortiumShell(
    presenceViewModel = presenceViewModel,
    discussionViewModel = discussionViewModel,
    gameViewModel = gameViewModel,
    codexViewModel = codexViewModel,
    elForumViewModel = elForumViewModel,
    faundeskLogViewModel = faundeskLogViewModel,
    crucibleForgeViewModel = crucibleForgeViewModel,
    isSignedIn = currentUser != null,
    onRequestSignIn = { showSignInDialog = true },
    onSignOut = { currentUser = null },
    forumNavSignal = forumNavSignal,
    targetForumDispatchId = targetForumDispatchId,
    onTargetForumDispatchConsumed = onTargetForumDispatchConsumed
  )

  if (showSignInDialog) {
    CloudSignInDialog(
      onDismiss = { showSignInDialog = false },
      onAuthSuccess = {
        currentUser = Firebase.auth.currentUser
        showSignInDialog = false
      }
    )
  }
}
