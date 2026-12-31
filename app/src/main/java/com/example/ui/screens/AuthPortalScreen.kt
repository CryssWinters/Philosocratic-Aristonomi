package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SpaceGroteskFontFamily
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "AuthScreen"

private tailrec fun Context?.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

/**
 * Reusable inline card for tabs that require Google Sign-In to read/write Cloud Firestore.
 */
@Composable
fun CloudSignInCard(
  title: String,
  description: String,
  onAuthSuccess: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  OutlinedCard(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.outlinedCardColors(containerColor = BasaltSurface),
    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Text(
        text = title,
        fontFamily = CinzelFontFamily,
        fontSize = 15.sp,
        letterSpacing = 1.sp,
        color = AmberGold,
        textAlign = TextAlign.Center
      )
      Text(
        text = description,
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = MutedSlate,
        textAlign = TextAlign.Center
      )
      Spacer(modifier = Modifier.height(4.dp))
      Button(
        onClick = {
          isLoading = true
          errorMessage = null
          onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
              isLoading = false
              onAuthSuccess()
            },
            onAuthError = { err ->
              isLoading = false
              errorMessage = err
            },
            scope = coroutineScope,
            onAuthCancelled = {
              isLoading = false
            }
          )
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = AmberGold,
          contentColor = OnAmberGold
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("google_sign_in_button")
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = OnAmberGold,
            strokeWidth = 2.dp
          )
        } else {
          Text(
            text = "Sign in with Google",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 14.sp
          )
        }
      }

      if (errorMessage != null) {
        Text(
          text = errorMessage!!,
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.error,
          textAlign = TextAlign.Center
        )
      }

      OtherProvidersStatusSection()
    }
  }
}

/**
 * On-demand dialog shown only when a signed-out user taps a cloud action or Sign In button.
 */
@Composable
fun CloudSignInDialog(
  onDismiss: () -> Unit,
  onAuthSuccess: () -> Unit
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = BasaltSurface,
    title = {
      Text(
        text = "SIGN IN FOR CLOUD SYNC",
        fontFamily = CinzelFontFamily,
        fontSize = 16.sp,
        color = AmberGold
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Sign in with Google to save Warrants to your Codex, record simulation telemetry, and post in the Convention Chambers.",
          fontFamily = SpaceGroteskFontFamily,
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = AlabasterWhite
        )
        if (errorMessage != null) {
          Text(
            text = errorMessage!!,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.error
          )
        }
        OtherProvidersStatusSection()
      }
    },
    confirmButton = {
      Button(
        onClick = {
          isLoading = true
          errorMessage = null
          onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
              isLoading = false
              onAuthSuccess()
            },
            onAuthError = { err ->
              isLoading = false
              errorMessage = err
            },
            scope = coroutineScope,
            onAuthCancelled = {
              isLoading = false
            }
          )
        },
        enabled = !isLoading,
        colors = ButtonDefaults.buttonColors(
          containerColor = AmberGold,
          contentColor = OnAmberGold
        ),
        modifier = Modifier
          .height(48.dp)
          .testTag("dialog_google_sign_in_button")
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = OnAmberGold,
            strokeWidth = 2.dp
          )
        } else {
          Text("Sign in with Google", fontFamily = SpaceGroteskFontFamily)
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Not Now", color = MutedSlate)
      }
    }
  )
}

@Composable
private fun OtherProvidersStatusSection() {
  var expanded by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 6.dp)
      .testTag("other_auth_providers_section")
  ) {
    HorizontalDivider(color = OutlineBorder, thickness = 1.dp)
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clickable { expanded = !expanded }
        .padding(vertical = 4.dp)
        .testTag("other_auth_providers_toggle"),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Apple · Facebook · Amazon",
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 12.sp,
        color = MutedSlate
      )
      Text(
        text = if (expanded) "Hide setup" else "Setup required",
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 10.sp,
        textDecoration = TextDecoration.Underline,
        color = AmberGold
      )
    }

    AnimatedVisibility(visible = expanded) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp, bottom = 2.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        ProviderStatusRow(
          provider = "Apple",
          requirement = "Needs Apple Services ID, key & team ID enabled in Firebase Auth."
        )
        ProviderStatusRow(
          provider = "Facebook",
          requirement = "Needs Meta App ID & App Secret enabled in Firebase Auth."
        )
        ProviderStatusRow(
          provider = "Amazon",
          requirement = "Not built into Firebase Auth; needs Login with Amazon plus a custom-token backend."
        )
      }
    }
  }
}

@Composable
private fun ProviderStatusRow(
  provider: String,
  requirement: String
) {
  OutlinedCard(
    shape = RoundedCornerShape(6.dp),
    colors = CardDefaults.outlinedCardColors(containerColor = BasaltSurface),
    border = BorderStroke(1.dp, OutlineBorder),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = provider,
          fontFamily = SpaceGroteskFontFamily,
          fontSize = 12.sp,
          color = AlabasterWhite
        )
        Text(
          text = "NOT CONFIGURED",
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 9.sp,
          color = MutedSlate
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = requirement,
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        color = MutedSlate
      )
    }
  }
}

/**
 * Silently checks/refreshes an existing persisted Firebase session (e.g. after emulator wake).
 * Never prompts the user and never clears the session on transient offline errors.
 */
fun refreshPersistedSession() {
  val user = Firebase.auth.currentUser ?: return
  user.getIdToken(false).addOnFailureListener { err ->
    Log.w(TAG, "Deferred token refresh while resuming persisted session: ${err.message}")
  }
}

fun onGoogleSignInClicked(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onAuthError: (String) -> Unit,
  scope: CoroutineScope,
  onAuthCancelled: () -> Unit = {}
) {
  val activity = context.findActivity() ?: run {
    onAuthError("Unable to launch Google Sign-In without an Activity context")
    return
  }

  val clientId = try {
    context.getString(R.string.default_web_client_id)
  } catch (e: Exception) {
    onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
    return
  }

  // Exactly one credential option per request (keeps Android API 36 bottom sheet responsive)
  val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
  val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()

  scope.launch {
    try {
      val result = credentialManager.getCredential(activity, request)
      val credential = result.credential
      if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
        Firebase.auth.signInWithCredential(authCredential).await()
        onAuthSuccess()
      } else {
        onAuthError("Unexpected credential type returned")
      }
    } catch (e: GetCredentialCancellationException) {
      Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
      onAuthCancelled()
    } catch (e: NoCredentialException) {
      Log.w(TAG, "No Google credential available on device/emulator: ${e.message}", e)
      onAuthError("No Google account found on this device or emulator. Add one in Settings → Accounts and try again.")
    } catch (e: GetCredentialException) {
      Log.w(TAG, "Credential Manager error: ${e.message}", e)
      onAuthError(e.localizedMessage ?: "Unable to access Google credentials on this emulator.")
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Google Sign-In failed", e)
      onAuthError(e.localizedMessage ?: "Sign in failed")
    }
  }
}

fun performSignOut(
  context: Context,
  credentialManager: CredentialManager,
  onSignOutComplete: () -> Unit,
  scope: CoroutineScope
) {
  scope.launch {
    withContext(NonCancellable) {
      try {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
      } catch (e: Exception) {
        Log.w(TAG, "Failed to clear credential state: ${e.message}")
      } finally {
        Firebase.auth.signOut()
        onSignOutComplete()
      }
    }
  }
}
