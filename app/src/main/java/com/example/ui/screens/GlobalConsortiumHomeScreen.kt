package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.SpinningGCanvas
import com.example.ui.theme.AetherViolet
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SpaceGroteskFontFamily

private fun shareText(context: Context, subject: String, body: String) {
  val sendIntent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, body)
  }
  val chooser = Intent.createChooser(sendIntent, "Share concept")
  context.startActivity(chooser)
}

@Composable
fun GlobalConsortiumHomeScreen(
  isSignedIn: Boolean,
  onNavigateTab: (Int) -> Unit,
  onOpenGlobalBriefing: () -> Unit,
  onOpenCanvas: () -> Unit = {},
  onRequestSignIn: () -> Unit
) {
  val context = LocalContext.current
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_consortium_hero)
  } else {
    null
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .testTag("home_front_screen"),
    contentAlignment = Alignment.TopCenter
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 840.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // 1. Compact Hero Showcase Banner: Global Consortium Project + Yin-Yang
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
        ) {
          AsyncImage(
            model = R.drawable.img_consortium_hero,
            contentDescription = "Global Consortium Project orbital ring above Earth horizon",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )

          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    ObsidianVoid.copy(alpha = 0.45f),
                    Color.Transparent,
                    ObsidianVoid.copy(alpha = 0.72f),
                    ObsidianVoid
                  )
                )
              )
          )

          Box(
            modifier = Modifier
              .padding(top = 36.dp, end = 14.dp)
              .size(42.dp)
              .clip(CircleShape)
              .background(ObsidianVoid.copy(alpha = 0.52f))
              .padding(4.dp)
              .align(Alignment.TopEnd)
          ) {
            SpinningGCanvas(
              modifier = Modifier.fillMaxSize(),
              primaryColor = AmberGold,
              accentColor = EmpiricalCyan
            )
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .align(Alignment.BottomStart)
              .padding(horizontal = 14.dp, vertical = 10.dp)
          ) {
            Box(
              modifier = Modifier
                .width(28.dp)
                .height(2.dp)
                .background(AmberGold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "GLOBAL CONSORTIUM PROJECT",
              fontFamily = CinzelFontFamily,
              fontSize = 19.sp,
              lineHeight = 23.sp,
              letterSpacing = 1.sp,
              color = AlabasterWhite,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("home_hero_title")
            )
          }
        }
      }

      // 2. Primary Action Row (Global Opinion · ? · Share)
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            onClick = onOpenGlobalBriefing,
            shape = RoundedCornerShape(8.dp),
            color = AmberGold,
            modifier = Modifier
              .weight(1.1f)
              .minimumInteractiveComponentSize()
              .testTag("home_global_opinion_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Public,
                contentDescription = null,
                tint = OnAmberGold,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Global Opinion",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = OnAmberGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          Surface(
            onClick = onOpenCanvas,
            shape = RoundedCornerShape(8.dp),
            color = BasaltSurface,
            border = BorderStroke(1.dp, AetherViolet.copy(alpha = 0.7f)),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("home_open_canvas_button")
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
              Text(
                text = "?",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = AetherViolet,
                maxLines = 1
              )
            }
          }

          Surface(
            onClick = {
              shareText(
                context = context,
                subject = "Affect Warrant — 10+ Means & Global Opinion",
                body = "An independent civic forum to discuss a presidential run, examine 10+ fiscal and governance means, and invite global opinion.\n\n\"More to warrant the affect, not effects of a warrant.\""
              )
            },
            shape = RoundedCornerShape(8.dp),
            color = BasaltSurface,
            border = BorderStroke(1.dp, OutlineBorder),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("home_share_vision_button")
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share Platform",
                tint = MutedSlate,
                modifier = Modifier.size(14.dp)
              )
            }
          }
        }
      }

      // 3. Compact Founding Axiom Strip
      item {
        Card(
          shape = RoundedCornerShape(10.dp),
          colors = CardDefaults.cardColors(containerColor = BasaltSurface),
          border = BorderStroke(1.dp, OutlineBorder),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
          ) {
            Text(
              text = "“More to warrant the affect, not effects of a warrant.”",
              fontFamily = CinzelFontFamily,
              fontSize = 12.sp,
              lineHeight = 16.sp,
              fontStyle = FontStyle.Normal,
              color = AlabasterWhite,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "Independent civic forum · Open viewpoints & trade-offs",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 10.sp,
              lineHeight = 14.sp,
              color = MutedSlate,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      // 4. Slim Delegate Status / Sign-In Footer Strip
      item {
        Card(
          shape = RoundedCornerShape(10.dp),
          colors = CardDefaults.cardColors(containerColor = BasaltSurface),
          border = BorderStroke(1.dp, OutlineBorder),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(
                text = if (isSignedIn) "DELEGATE CONNECTED" else "JOIN THE DISCUSSION",
                fontFamily = CinzelFontFamily,
                fontSize = 11.sp,
                letterSpacing = 0.9.sp,
                color = if (isSignedIn) EmpiricalCyan else AmberGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = if (isSignedIn) {
                  "10+ Means & live convos wait inside Forum."
                } else {
                  "Browse openly · sign in anytime to post in Forum."
                },
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 10.sp,
                color = MutedSlate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            if (isSignedIn) {
              OutlinedButton(
                onClick = { onNavigateTab(2) },
                border = BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmpiricalCyan),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
              ) {
                Text("Forum", fontFamily = SpaceGroteskFontFamily, fontSize = 11.sp)
              }
            } else {
              OutlinedButton(
                onClick = onRequestSignIn,
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGold),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("home_optional_sign_in_button")
              ) {
                Text("Sign In", fontFamily = SpaceGroteskFontFamily, fontSize = 11.sp)
              }
            }
          }
        }
      }
    }
  }
}
