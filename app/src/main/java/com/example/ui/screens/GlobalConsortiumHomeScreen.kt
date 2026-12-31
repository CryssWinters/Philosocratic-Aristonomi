package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.model.GameRun
import com.example.ui.components.CrucibleLedgerSection
import com.example.ui.components.SpinningGCanvas
import com.example.viewmodel.CrucibleLedgerEntry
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
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily

private data class ConsortiumPillar(
  val tabIndex: Int,
  val title: String,
  val subtitle: String,
  val accent: Color,
  val icon: ImageVector,
  val testTag: String
)

private data class PolicyMeanItem(
  val id: String,
  val numberLabel: String,
  val category: String,
  val title: String,
  val summary: String,
  val globalQuestion: String,
  val accent: Color
)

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
  sessionLedger: List<CrucibleLedgerEntry> = emptyList(),
  pastGameRuns: List<GameRun> = emptyList(),
  onNavigateTab: (Int) -> Unit,
  onOpenGlobalBriefing: () -> Unit,
  onOpenCanvas: () -> Unit = {},
  onBroadcastRun: (GameRun) -> Unit = {},
  onOpenCrucibleForging: () -> Unit = {},
  onRequestSignIn: () -> Unit
) {
  val context = LocalContext.current
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_consortium_hero)
  } else {
    null
  }

  val pillars = remember {
    listOf(
      ConsortiumPillar(
        tabIndex = 1,
        title = "Brief",
        subtitle = "AI chat, search & voice.",
        accent = AmberGold,
        icon = Icons.Default.AutoAwesome,
        testTag = "home_pillar_briefings"
      ),
      ConsortiumPillar(
        tabIndex = 2,
        title = "Forum",
        subtitle = "Concertated · el.forum bridge.",
        accent = EmpiricalCyan,
        icon = Icons.Default.Forum,
        testTag = "home_pillar_chambers"
      ),
      ConsortiumPillar(
        tabIndex = 3,
        title = "10% Sim",
        subtitle = "Interactive fiscal simulation.",
        accent = AmberGold,
        icon = Icons.Default.PlayArrow,
        testTag = "home_pillar_sim"
      ),
      ConsortiumPillar(
        tabIndex = 4,
        title = "Crucible",
        subtitle = "Runs, Faundesk & Codex.",
        accent = AetherViolet,
        icon = Icons.Default.Book,
        testTag = "home_pillar_codex"
      )
    )
  }

  // 10+ policy means presented neutrally with open global questions & trade-offs
  val policyMeans = remember {
    listOf(
      PolicyMeanItem(
        id = "mean_01",
        numberLabel = "01",
        category = "10% RAISE CAP",
        title = "Suggested Tax Raise (Max 10%)",
        summary = "Explores a suggested tax raise up to 10%—and never above—to sustain public infrastructure without overtaxing local activity.",
        globalQuestion = "Global question: How effective is a hard 10% raise ceiling compared with flexible or progressive adjustments?",
        accent = AmberGold
      ),
      PolicyMeanItem(
        id = "mean_02",
        numberLabel = "02",
        category = "GLOBAL OPINION",
        title = "Open International Listening",
        summary = "Invites perspectives from communities beyond national borders when domestic decisions carry global climate, trade, or diplomatic effects.",
        globalQuestion = "Global question: How should international feedback inform policy without displacing local representation?",
        accent = EmpiricalCyan
      ),
      PolicyMeanItem(
        id = "mean_03",
        numberLabel = "03",
        category = "GOVERNANCE",
        title = "Warrant Before Effect",
        summary = "Rooted in the principle 'More to warrant the affect, not effects of a warrant'—proposals should earn trust through observable evidence.",
        globalQuestion = "Global question: Which public indicators best show whether a policy genuinely improves lived dignity?",
        accent = AetherViolet
      ),
      PolicyMeanItem(
        id = "mean_04",
        numberLabel = "04",
        category = "INFRASTRUCTURE",
        title = "Shared Commons Dividends",
        summary = "Allocates pooled revenue visibly toward transit, power grids, clean water, and digital access so contributors see tangible returns.",
        globalQuestion = "Global question: How do public audits prevent waste while funding long-horizon maintenance?",
        accent = AmberGold
      ),
      PolicyMeanItem(
        id = "mean_05",
        numberLabel = "05",
        category = "ECOLOGY",
        title = "Planetary & Orbital Stewardship",
        summary = "Treats atmospheric health, closed-loop resource cycles, and space-debris stewardship as shared responsibilities across generations.",
        globalQuestion = "Global question: Who bears transition costs when industries shift to lower-impact infrastructure?",
        accent = EmpiricalCyan
      ),
      PolicyMeanItem(
        id = "mean_06",
        numberLabel = "06",
        category = "CIVIC FORUM",
        title = "Deliberative Town Chambers",
        summary = "Creates open discussion spaces where supporters, skeptics, and domain observers can examine trade-offs before conclusions are drawn.",
        globalQuestion = "Global question: How can online forums keep debate constructive and resist polarization?",
        accent = AetherViolet
      ),
      PolicyMeanItem(
        id = "mean_07",
        numberLabel = "07",
        category = "SOCIAL STABILITY",
        title = "Basic Resilience Floor",
        summary = "Considers targeted safety-net buffers to soften economic shocks and support workforce transitions during rapid technological change.",
        globalQuestion = "Global question: How do fiscal reserves balance short-term relief with long-term solvency?",
        accent = AmberGold
      ),
      PolicyMeanItem(
        id = "mean_08",
        numberLabel = "08",
        category = "ECONOMICS",
        title = "Cross-Border Trade Resilience",
        summary = "Studies cooperative supply corridors and resilient trade treaties that lower scarcity spikes while protecting local livelihoods.",
        globalQuestion = "Global question: Where is the practical balance between domestic self-reliance and global exchange?",
        accent = EmpiricalCyan
      ),
      PolicyMeanItem(
        id = "mean_09",
        numberLabel = "09",
        category = "KNOWLEDGE",
        title = "Open Empirical Research Commons",
        summary = "Supports openly published science, public telemetry, and transparent budgets so claims can be independently checked.",
        globalQuestion = "Global question: How should governments safeguard privacy while opening public data for review?",
        accent = AetherViolet
      ),
      PolicyMeanItem(
        id = "mean_10",
        numberLabel = "10",
        category = "TIME HORIZON",
        title = "Intergenerational Budgeting",
        summary = "Weighs multi-decade outcomes alongside annual cycles so infrastructure, ecology, and debt decisions account for future residents.",
        globalQuestion = "Global question: How can short election terms align with 20- to 50-year public projects?",
        accent = AmberGold
      )
    )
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
      contentPadding = PaddingValues(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // 1. Compact Hero Showcase Banner: Global Consortium Project + Yin-Yang
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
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
              .size(40.dp)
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
              fontSize = 18.sp,
              lineHeight = 22.sp,
              letterSpacing = 1.sp,
              color = AlabasterWhite,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("home_hero_title")
            )
          }
        }
      }

      // 2. Primary Action Row (Global Opinion · Crucible Forging · ? · Share)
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
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Public,
                contentDescription = null,
                tint = OnAmberGold,
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "Global Opinion",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = OnAmberGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          Surface(
            onClick = onOpenCrucibleForging,
            shape = RoundedCornerShape(8.dp),
            color = BasaltSurface,
            border = BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.7f)),
            modifier = Modifier
              .weight(0.9f)
              .minimumInteractiveComponentSize()
              .testTag("home_forging_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Forging",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = EmpiricalCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open Crucible Forging",
                tint = EmpiricalCyan,
                modifier = Modifier.size(12.dp)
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
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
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
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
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

      // 3. Compact Loadout Grid (all 4 modules immediately visible above the fold)
      item {
        BoxWithConstraints(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
        ) {
          val useFourCols = maxWidth >= 700.dp
          if (useFourCols) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              pillars.forEach { pillar ->
                PillarCard(
                  pillar = pillar,
                  onClick = { onNavigateTab(pillar.tabIndex) },
                  modifier = Modifier.weight(1f)
                )
              }
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                PillarCard(
                  pillar = pillars[0],
                  onClick = { onNavigateTab(pillars[0].tabIndex) },
                  modifier = Modifier.weight(1f)
                )
                PillarCard(
                  pillar = pillars[1],
                  onClick = { onNavigateTab(pillars[1].tabIndex) },
                  modifier = Modifier.weight(1f)
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                PillarCard(
                  pillar = pillars[2],
                  onClick = { onNavigateTab(pillars[2].tabIndex) },
                  modifier = Modifier.weight(1f)
                )
                PillarCard(
                  pillar = pillars[3],
                  onClick = { onNavigateTab(pillars[3].tabIndex) },
                  modifier = Modifier.weight(1f)
                )
              }
            }
          }
        }
      }

      // 4. Compact Founding Axiom Strip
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
              .padding(horizontal = 12.dp, vertical = 8.dp)
          ) {
            Text(
              text = "“More to warrant the affect, not effects of a warrant.”",
              fontFamily = CinzelFontFamily,
              fontSize = 12.sp,
              lineHeight = 16.sp,
              fontStyle = FontStyle.Normal,
              color = AlabasterWhite,
              maxLines = 1,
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

      // 4b. Crucible Ledger (visible directly in the opening view)
      item {
        CrucibleLedgerSection(
          sessionEntries = sessionLedger,
          pastRuns = pastGameRuns,
          isSignedIn = isSignedIn,
          onRequestSignIn = onRequestSignIn,
          onBroadcastRun = onBroadcastRun,
          onOpenCrucibleForging = onOpenCrucibleForging,
          modifier = Modifier.padding(horizontal = 14.dp)
        )
      }

      // 5. 10+ Means & Global Opinion Questions
      item {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp)) {
          Text(
            text = "10+ MEANS & GLOBAL OPINION",
            fontFamily = CinzelFontFamily,
            fontSize = 15.sp,
            letterSpacing = 1.2.sp,
            color = AmberGold
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Ten starting proposals for public and international discussion—each with an open trade-off question.",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = MutedSlate
          )
        }
      }

      items(policyMeans, key = { it.id }) { item ->
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
          border = BorderStroke(1.dp, OutlineBorder),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("policy_mean_card_${item.id}")
        ) {
          Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Text(
                  text = item.numberLabel,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = item.accent
                )
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = BasaltSurface,
                  border = BorderStroke(1.dp, item.accent.copy(alpha = 0.45f))
                ) {
                  Text(
                    text = item.category,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = item.accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
              }

              IconButton(
                onClick = {
                  shareText(
                    context = context,
                    subject = "${item.numberLabel}. ${item.title}",
                    body = "${item.numberLabel}. ${item.title} (${item.category})\n\n${item.summary}\n\n${item.globalQuestion}"
                  )
                },
                modifier = Modifier.testTag("share_mean_${item.id}")
              ) {
                Icon(
                  imageVector = Icons.Default.Share,
                  contentDescription = "Share ${item.title}",
                  tint = MutedSlate,
                  modifier = Modifier.size(18.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
              text = item.title,
              fontFamily = CinzelFontFamily,
              fontSize = 15.sp,
              color = AlabasterWhite,
              modifier = Modifier.padding(end = 8.dp)
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
              text = item.summary,
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 13.sp,
              lineHeight = 19.sp,
              color = AlabasterWhite.copy(alpha = 0.85f),
              modifier = Modifier.padding(end = 8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = item.globalQuestion,
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 12.sp,
              lineHeight = 17.sp,
              color = EmpiricalCyan,
              modifier = Modifier.padding(end = 8.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth().padding(end = 4.dp),
              horizontalArrangement = Arrangement.End
            ) {
              TextButton(
                onClick = { onNavigateTab(2) },
                modifier = Modifier.testTag("discuss_mean_${item.id}")
              ) {
                Icon(
                  imageVector = Icons.Default.Forum,
                  contentDescription = null,
                  tint = AmberGold,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Discuss",
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 12.sp,
                  color = AmberGold
                )
              }
            }
          }
        }
      }

      // 6. Optional Cloud Delegate Invitation (Never forced on open)
      item {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = BasaltSurface),
          border = BorderStroke(1.dp, OutlineBorder),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = if (isSignedIn) "DELEGATE CONNECTED" else "JOIN THE DISCUSSION",
                fontFamily = CinzelFontFamily,
                fontSize = 13.sp,
                letterSpacing = 1.sp,
                color = if (isSignedIn) EmpiricalCyan else AmberGold
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = if (isSignedIn) {
                  "Post responses on the platform and global topics directly inside Chambers."
                } else {
                  "Browse everything openly. Sign in anytime to contribute viewpoints in Chambers or sync your Codex."
                },
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MutedSlate
              )
            }

            if (isSignedIn) {
              OutlinedButton(
                onClick = { onNavigateTab(2) },
                border = BorderStroke(1.dp, EmpiricalCyan.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmpiricalCyan),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(48.dp)
              ) {
                Text("Open Forum", fontFamily = SpaceGroteskFontFamily, fontSize = 12.sp)
              }
            } else {
              OutlinedButton(
                onClick = onRequestSignIn,
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGold),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(48.dp).testTag("home_optional_sign_in_button")
              ) {
                Text("Sign In", fontFamily = SpaceGroteskFontFamily, fontSize = 12.sp)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PillarCard(
  pillar: ConsortiumPillar,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(10.dp),
    colors = CardDefaults.cardColors(containerColor = BasaltSurface),
    border = BorderStroke(1.dp, OutlineBorder),
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .testTag(pillar.testTag)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(30.dp)
          .clip(RoundedCornerShape(7.dp))
          .background(pillar.accent.copy(alpha = 0.14f))
      ) {
        Icon(
          imageVector = pillar.icon,
          contentDescription = pillar.title,
          tint = pillar.accent,
          modifier = Modifier.size(16.dp)
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = pillar.title,
          fontFamily = CinzelFontFamily,
          fontSize = 12.sp,
          color = AlabasterWhite,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = pillar.subtitle,
          fontFamily = SpaceGroteskFontFamily,
          fontSize = 10.sp,
          lineHeight = 13.sp,
          color = MutedSlate,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = MutedSlate,
        modifier = Modifier.size(12.dp)
      )
    }
  }
}
