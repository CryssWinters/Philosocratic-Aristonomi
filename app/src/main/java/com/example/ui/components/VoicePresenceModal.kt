package com.example.ui.components

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.example.viewmodel.PresenceUiState
import java.util.Locale

@Composable
fun VoicePresenceModal(
  uiState: PresenceUiState,
  latestVoiceReplyEvent: Pair<Long, String>?,
  onSpeakConsumed: () -> Unit,
  onSendVoiceTranscript: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val recognitionAvailable = remember { SpeechRecognizer.isRecognitionAvailable(context) }

  var isListening by remember { mutableStateOf(false) }
  var isSpeaking by remember { mutableStateOf(false) }
  var ttsEnabled by remember { mutableStateOf(true) }
  var ttsReady by remember { mutableStateOf(false) }
  var transcriptText by remember { mutableStateOf("Tap Speak to address the Convention Presence.") }
  var errorNote by remember { mutableStateOf<String?>(null) }
  var rmsLevel by remember { mutableFloatStateOf(0f) }

  val ttsRef = remember { mutableStateOf<TextToSpeech?>(null) }
  val recognizerRef = remember { mutableStateOf<SpeechRecognizer?>(null) }

  // Initialize TextToSpeech & SpeechRecognizer cleanly
  DisposableEffect(Unit) {
    val tts = TextToSpeech(context.applicationContext) { status ->
      if (status == TextToSpeech.SUCCESS) {
        ttsRef.value?.language = Locale.US
        ttsReady = true
      }
    }
    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
      override fun onStart(utteranceId: String?) {
        isSpeaking = true
      }

      override fun onDone(utteranceId: String?) {
        isSpeaking = false
      }

      @Deprecated("Deprecated in Java")
      override fun onError(utteranceId: String?) {
        isSpeaking = false
      }
    })
    ttsRef.value = tts

    val recognizer = if (recognitionAvailable) {
      SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
    } else {
      null
    }
    recognizer?.setRecognitionListener(object : RecognitionListener {
      override fun onReadyForSpeech(params: Bundle?) {
        isListening = true
        errorNote = null
        transcriptText = "Listening for your briefing inquiry..."
      }

      override fun onBeginningOfSpeech() {}

      override fun onRmsChanged(rmsdB: Float) {
        rmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
      }

      override fun onBufferReceived(buffer: ByteArray?) {}

      override fun onEndOfSpeech() {
        isListening = false
        rmsLevel = 0f
      }

      override fun onError(error: Int) {
        isListening = false
        rmsLevel = 0f
        errorNote = when (error) {
          SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected. Tap Speak to try again."
          SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timed out. Tap Speak to retry."
          SpeechRecognizer.ERROR_AUDIO -> "Audio capture error."
          SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
          else -> "Voice recognition interrupted (code $error)."
        }
      }

      override fun onResults(results: Bundle?) {
        isListening = false
        rmsLevel = 0f
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        val spoken = matches?.firstOrNull()?.trim().orEmpty()
        if (spoken.isNotBlank()) {
          transcriptText = spoken
          onSendVoiceTranscript(spoken)
        } else {
          errorNote = "Could not transcribe inquiry. Tap Speak to retry."
        }
      }

      override fun onPartialResults(partialResults: Bundle?) {
        val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
        if (!partial.isNullOrBlank()) {
          transcriptText = partial
        }
      }

      override fun onEvent(eventType: Int, params: Bundle?) {}
    })
    recognizerRef.value = recognizer

    onDispose {
      try {
        recognizerRef.value?.destroy()
      } catch (_: Exception) {}
      try {
        ttsRef.value?.stop()
        ttsRef.value?.shutdown()
      } catch (_: Exception) {}
    }
  }

  // Speak Presence reply when available
  LaunchedEffect(latestVoiceReplyEvent, ttsEnabled, ttsReady) {
    val event = latestVoiceReplyEvent ?: return@LaunchedEffect
    if (ttsEnabled && ttsReady) {
      val cleanSpeech = event.second
        .replace(Regex("[*_`#>]"), "")
        .take(1500)
      ttsRef.value?.speak(cleanSpeech, TextToSpeech.QUEUE_FLUSH, null, "presence_${event.first}")
      onSpeakConsumed()
    } else if (!ttsEnabled) {
      onSpeakConsumed()
    }
  }

  val animatedRingScale by animateFloatAsState(
    targetValue = if (isListening) 1f + rmsLevel * 0.25f else if (isSpeaking) 1.12f else 1f,
    animationSpec = tween(150),
    label = "VoiceRingScale"
  )

  val isThinking = uiState is PresenceUiState.Connecting || uiState is PresenceUiState.Streaming

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = BasaltSurface),
      border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .testTag("voice_presence_modal")
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "VOICE PRESENCE",
            fontFamily = CinzelFontFamily,
            fontSize = 16.sp,
            letterSpacing = 1.5.sp,
            color = AmberGold
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = {
                ttsEnabled = !ttsEnabled
                if (!ttsEnabled) {
                  ttsRef.value?.stop()
                  isSpeaking = false
                }
              },
              modifier = Modifier.size(48.dp).testTag("voice_tts_toggle")
            ) {
              Icon(
                imageVector = if (ttsEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                contentDescription = if (ttsEnabled) "Mute spoken replies" else "Enable spoken replies",
                tint = if (ttsEnabled) EmpiricalCyan else MutedSlate
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.size(48.dp).testTag("voice_modal_close")
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close Voice Presence",
                tint = MutedSlate
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.size(164.dp)
        ) {
          Box(
            modifier = Modifier
              .size(144.dp)
              .scale(animatedRingScale)
              .clip(CircleShape)
              .border(
                width = 2.dp,
                color = when {
                  isListening -> EmpiricalCyan.copy(alpha = 0.75f)
                  isSpeaking -> AmberGold.copy(alpha = 0.75f)
                  else -> OutlineBorder
                },
                shape = CircleShape
              )
              .background(ObsidianVoid.copy(alpha = 0.6f))
          )
          Box(modifier = Modifier.size(120.dp)) {
            SpinningGCanvas(
              modifier = Modifier.fillMaxSize(),
              isThinking = isThinking || isListening || isSpeaking
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = SmokedObsidian,
          border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = when {
              !recognitionAvailable -> "On-device speech recognizer is unavailable on this device. Please use text dialogue in Briefings."
              uiState is PresenceUiState.Streaming -> uiState.partialResponse.takeLast(240)
              uiState is PresenceUiState.Connecting -> "Consulting Empirical Codex & Search Grounding..."
              else -> transcriptText
            },
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = AlabasterWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(14.dp)
          )
        }

        if (errorNote != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = errorNote!!,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = DeficitRed,
            textAlign = TextAlign.Center
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Button(
            onClick = {
              val recognizer = recognizerRef.value ?: return@Button
              if (isListening) {
                recognizer.stopListening()
                isListening = false
              } else {
                ttsRef.value?.stop()
                isSpeaking = false
                errorNote = null
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                  putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                  )
                  putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                  putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                }
                try {
                  recognizer.startListening(intent)
                } catch (e: Exception) {
                  errorNote = "Could not start microphone: ${e.localizedMessage}"
                }
              }
            },
            enabled = recognitionAvailable && !isThinking,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isListening) EmpiricalCyan else AmberGold,
              contentColor = OnAmberGold,
              disabledContainerColor = SmokedObsidian,
              disabledContentColor = DimSlate
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("voice_listen_button")
          ) {
            Icon(
              imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
              contentDescription = null,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isListening) "Stop Listening" else "Speak to Presence",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 14.sp
            )
          }
        }
      }
    }
  }
}
