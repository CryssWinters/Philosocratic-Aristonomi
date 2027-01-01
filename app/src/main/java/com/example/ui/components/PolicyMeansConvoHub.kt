package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AetherViolet
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily

data class PolicyMeanItem(
  val id: String,
  val numberLabel: String,
  val category: String,
  val title: String,
  val summary: String,
  val globalQuestion: String,
  val accent: Color
)

fun buildPolicyMeansCatalog(): List<PolicyMeanItem> = listOf(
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

private fun sharePolicyMean(context: Context, item: PolicyMeanItem) {
  val sendIntent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, "${item.numberLabel}. ${item.title}")
    putExtra(
      Intent.EXTRA_TEXT,
      "${item.numberLabel}. ${item.title} (${item.category})\n\n${item.summary}\n\n${item.globalQuestion}"
    )
  }
  context.startActivity(Intent.createChooser(sendIntent, "Share topic"))
}

/**
 * Compact 10+ Means & Global Opinion topic strip housed inside the underlying Forum view.
 * Collapsed by default to a single horizontal strip; tapping a chip reveals its detail card,
 * and "All 10" opens an inline single-row accordion.
 */
@Composable
fun PolicyMeansConvoHub(
  onDiscussTopic: ((PolicyMeanItem) -> Unit)? = null,
  initiallyExpandedId: String? = null,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val policyMeans = remember { buildPolicyMeansCatalog() }
  var selectedMeanId by rememberSaveable { mutableStateOf(initiallyExpandedId) }
  var expandAllMeans by rememberSaveable { mutableStateOf(false) }
  val activeMean = policyMeans.firstOrNull { it.id == selectedMeanId }

  Card(
    shape = RoundedCornerShape(10.dp),
    colors = CardDefaults.cardColors(containerColor = BasaltSurface),
    border = BorderStroke(1.dp, OutlineBorder),
    modifier = modifier
      .fillMaxWidth()
      .testTag("forum_compact_means_hub")
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 0.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "10+ MEANS & GLOBAL OPINION",
          fontFamily = CinzelFontFamily,
          fontSize = 11.sp,
          letterSpacing = 0.9.sp,
          color = AmberGold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        TextButton(
          onClick = { expandAllMeans = !expandAllMeans },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("forum_toggle_all_means")
        ) {
          Text(
            text = if (expandAllMeans) "Compact" else "All 10",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = EmpiricalCyan
          )
          Spacer(modifier = Modifier.width(2.dp))
          Icon(
            imageVector = if (expandAllMeans) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (expandAllMeans) "Switch to compact topic view" else "Expand all 10 topics",
            tint = EmpiricalCyan,
            modifier = Modifier.size(16.dp)
          )
        }
      }

      if (!expandAllMeans) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          policyMeans.forEach { item ->
            val selected = item.id == selectedMeanId
            Surface(
              onClick = { selectedMeanId = if (selected) null else item.id },
              shape = RoundedCornerShape(8.dp),
              color = if (selected) item.accent.copy(alpha = 0.18f) else SmokedObsidian,
              border = BorderStroke(1.dp, if (selected) item.accent else OutlineBorder),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("mean_chip_${item.id}")
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
              ) {
                Text(
                  text = item.numberLabel,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (selected) item.accent else MutedSlate
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = item.category,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 9.sp,
                  color = if (selected) AlabasterWhite else MutedSlate,
                  maxLines = 1
                )
              }
            }
          }
        }

        AnimatedVisibility(visible = activeMean != null) {
          activeMean?.let { item ->
            CompactMeanDetailPanel(
              item = item,
              onDiscuss = onDiscussTopic?.let { callback -> { callback(item) } },
              onShare = { sharePolicyMean(context, item) },
              modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 10.dp)
            )
          }
        }
        if (activeMean == null) {
          Spacer(modifier = Modifier.height(6.dp))
        }
      } else {
        HorizontalDivider(color = OutlineBorder, thickness = 0.8.dp)
        policyMeans.forEachIndexed { idx, item ->
          val isExpanded = item.id == selectedMeanId
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("mean_accordion_row_${item.id}")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable { selectedMeanId = if (isExpanded) null else item.id }
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(
                text = item.numberLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = item.accent
              )
              Text(
                text = item.title,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 12.sp,
                fontWeight = if (isExpanded) FontWeight.SemiBold else FontWeight.Normal,
                color = AlabasterWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
              )
              Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "Collapse ${item.title}" else "Expand ${item.title}",
                tint = MutedSlate,
                modifier = Modifier.size(16.dp)
              )
            }
            AnimatedVisibility(visible = isExpanded) {
              CompactMeanDetailPanel(
                item = item,
                onDiscuss = onDiscussTopic?.let { callback -> { callback(item) } },
                onShare = { sharePolicyMean(context, item) },
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
              )
            }
            if (idx < policyMeans.lastIndex) {
              HorizontalDivider(color = OutlineBorder.copy(alpha = 0.6f), thickness = 0.6.dp)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CompactMeanDetailPanel(
  item: PolicyMeanItem,
  onDiscuss: (() -> Unit)?,
  onShare: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = SmokedObsidian,
    border = BorderStroke(1.dp, item.accent.copy(alpha = 0.35f)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("policy_mean_card_${item.id}")
  ) {
    Column(modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "${item.numberLabel} · ${item.title}",
          fontFamily = CinzelFontFamily,
          fontSize = 13.sp,
          color = AlabasterWhite,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        IconButton(
          onClick = onShare,
          modifier = Modifier.testTag("share_mean_${item.id}")
        ) {
          Icon(
            imageVector = Icons.Default.Share,
            contentDescription = "Share ${item.title}",
            tint = MutedSlate,
            modifier = Modifier.size(16.dp)
          )
        }
      }

      Text(
        text = item.summary,
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = AlabasterWhite.copy(alpha = 0.85f),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(end = 6.dp)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = item.globalQuestion,
          fontFamily = SpaceGroteskFontFamily,
          fontSize = 10.sp,
          lineHeight = 14.sp,
          color = EmpiricalCyan,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(end = 4.dp)
        )
        if (onDiscuss != null) {
          TextButton(
            onClick = onDiscuss,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("discuss_mean_${item.id}")
          ) {
            Icon(
              imageVector = Icons.Default.Forum,
              contentDescription = null,
              tint = AmberGold,
              modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Discuss",
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 11.sp,
              color = AmberGold
            )
          }
        }
      }
    }
  }
}
