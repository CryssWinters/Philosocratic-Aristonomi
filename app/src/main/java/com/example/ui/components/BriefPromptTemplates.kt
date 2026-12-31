package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.DimSlate
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OnAmberGold
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurplusGreen

enum class TemplateCategory(val label: String) {
  ALL("All"),
  POLICY("Policy"),
  EVIDENCE("Evidence"),
  EDITING("Editing")
}

data class DelegatePromptTemplate(
  val id: String,
  val category: TemplateCategory,
  val title: String,
  val summary: String,
  val promptBody: String,
  val needsSearch: Boolean,
  val accent: Color
)

data class QuickResponsePill(
  val id: String,
  val label: String,
  val prompt: String,
  val needsSearch: Boolean,
  val accent: Color
)

val DELEGATE_PROMPT_TEMPLATES: List<DelegatePromptTemplate> = listOf(
  DelegatePromptTemplate(
    id = "cap_tradeoffs",
    category = TemplateCategory.POLICY,
    title = "10% Raise Cap Trade-Offs",
    summary = "Balanced pros, cons, revenue base questions, and safeguards under a 0%–10% ceiling.",
    promptBody = "Outline the main arguments for and against a suggested tax raise capped at 0%–10% (never above). Highlight revenue-base questions, taxpayer impact, and one practical safeguard in concise bullets.",
    needsSearch = false,
    accent = AmberGold
  ),
  DelegatePromptTemplate(
    id = "global_scan",
    category = TemplateCategory.EVIDENCE,
    title = "Global Opinion Scan",
    summary = "Source-attributed international perspectives with both supporters and critics.",
    promptBody = "Scan recent international policy views on a modest capped tax raise (0%–10%, never above) paired with public consultation. Attribute each viewpoint clearly to retrieved sources, include criticisms, and avoid rankings or endorsements.",
    needsSearch = true,
    accent = EmpiricalCyan
  ),
  DelegatePromptTemplate(
    id = "counter_stress",
    category = TemplateCategory.EVIDENCE,
    title = "Counterargument Stress-Test",
    summary = "Strongest fair skeptic critique, blind spots, and realistic mitigations.",
    promptBody = "Stress-test our latest proposal: give the strongest fair counterargument, one hidden blind spot, and one realistic mitigation. Keep it direct and non-partisan.",
    needsSearch = false,
    accent = AetherViolet
  ),
  DelegatePromptTemplate(
    id = "municipal_audit",
    category = TemplateCategory.POLICY,
    title = "Municipal Audit Checklist",
    summary = "3–5 measurable checkpoints, transparent metrics, and sunset/renewal triggers.",
    promptBody = "Draft a brief municipal audit checklist (3–5 checkpoints) for a funded public program: measurable outcome, cost cap, public reporting cadence, and a renewal trigger.",
    needsSearch = false,
    accent = SurplusGreen
  ),
  DelegatePromptTemplate(
    id = "compare_options",
    category = TemplateCategory.POLICY,
    title = "Compare Two Options",
    summary = "Neutral side-by-side trade-offs without endorsing a winner.",
    promptBody = "Compare Option A ([describe]) vs Option B ([describe]) across cost risk, speed to implement, and resident impact. Present trade-offs neutrally without picking a winner.",
    needsSearch = false,
    accent = EmpiricalCyan
  ),
  DelegatePromptTemplate(
    id = "ticket_digest",
    category = TemplateCategory.EDITING,
    title = "Faundesk Ticket Digest",
    summary = "Turn rough meeting or status notes into a structured Ref / Summary / Next Action log.",
    promptBody = "Condense the notes below into a concise Faundesk log entry with Ref, Status, Summary (1 sentence), and Next Action:\n[paste notes here]",
    needsSearch = false,
    accent = AmberGold
  ),
  DelegatePromptTemplate(
    id = "plain_rewrite",
    category = TemplateCategory.EDITING,
    title = "Plain-Language Rewrite",
    summary = "Strip policy jargon so any resident can read it in 2–4 short sentences.",
    promptBody = "Rewrite the draft below in plain everyday language (2–4 short sentences, no jargon or hype) for public residents:\n[paste draft here]",
    needsSearch = false,
    accent = SurplusGreen
  ),
  DelegatePromptTemplate(
    id = "warrant_prep",
    category = TemplateCategory.EVIDENCE,
    title = "Warrant Draft Prep",
    summary = "Separate empirical anchor from felt affect before committing to Codex.",
    promptBody = "From our discussion or text below, separate (1) the observable empirical anchor, (2) the lived affect claimed, and (3) what would falsify or weaken the claim.",
    needsSearch = false,
    accent = AetherViolet
  )
)

val QUICK_RESPONSE_PILLS: List<QuickResponsePill> = listOf(
  QuickResponsePill(
    id = "shorter",
    label = "Shorter",
    prompt = "Condense your last reply to 2 tight sentences.",
    needsSearch = false,
    accent = SurplusGreen
  ),
  QuickResponsePill(
    id = "counter",
    label = "Counter",
    prompt = "Give the strongest fair counterargument to that point in 2–3 sentences.",
    needsSearch = false,
    accent = AetherViolet
  ),
  QuickResponsePill(
    id = "sources",
    label = "Sources",
    prompt = "List only verifiable sources for the last point, or clearly note what still needs checking.",
    needsSearch = true,
    accent = EmpiricalCyan
  ),
  QuickResponsePill(
    id = "ten_math",
    label = "10% Math",
    prompt = "Illustrate this with a simple example under a hard 0%–10% tax raise cap (never above).",
    needsSearch = false,
    accent = AmberGold
  ),
  QuickResponsePill(
    id = "next_q",
    label = "Next Q",
    prompt = "Suggest 2 sharp follow-up questions for delegates.",
    needsSearch = false,
    accent = EmpiricalCyan
  ),
  QuickResponsePill(
    id = "to_ticket",
    label = "To Ticket",
    prompt = "Format the last exchange as a concise Faundesk item: Ref, Summary, and Next Action.",
    needsSearch = false,
    accent = AmberGold
  )
)

@Composable
fun QuickResponsePillsRow(
  enabled: Boolean,
  onPillClick: (QuickResponsePill) -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState())
      .testTag("quick_response_pills_row"),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    QUICK_RESPONSE_PILLS.forEach { pill ->
      val borderColor = if (enabled) pill.accent.copy(alpha = 0.55f) else OutlineBorder
      val contentColor = if (enabled) pill.accent else DimSlate
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = SmokedObsidian,
        border = BorderStroke(1.dp, borderColor),
        enabled = enabled,
        onClick = { onPillClick(pill) },
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("quick_pill_${pill.id}")
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
          if (pill.needsSearch) {
            Icon(
              imageVector = Icons.Default.Public,
              contentDescription = null,
              tint = contentColor,
              modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
          } else {
            Box(
              modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(contentColor.copy(alpha = 0.85f))
            )
            Spacer(modifier = Modifier.width(5.dp))
          }
          Text(
            text = pill.label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = if (enabled) AlabasterWhite else DimSlate,
            maxLines = 1
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DelegateTemplatesBottomSheet(
  onDismiss: () -> Unit,
  onInsert: (DelegatePromptTemplate) -> Unit,
  onSend: (DelegatePromptTemplate) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedCategory by remember { mutableStateOf(TemplateCategory.ALL) }

  val filteredTemplates = remember(selectedCategory) {
    if (selectedCategory == TemplateCategory.ALL) DELEGATE_PROMPT_TEMPLATES
    else DELEGATE_PROMPT_TEMPLATES.filter { it.category == selectedCategory }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = BasaltSurface,
    scrimColor = Color.Black.copy(alpha = 0.72f)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp)
        .padding(bottom = 24.dp)
        .testTag("delegate_templates_sheet")
    ) {
      Text(
        text = "DELEGATE TEMPLATES",
        fontFamily = CinzelFontFamily,
        fontSize = 17.sp,
        letterSpacing = 1.sp,
        color = AmberGold
      )
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = "Insert to edit or Send now · Fast skips web search to lower cost.",
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 12.sp,
        color = MutedSlate
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Category Filter Strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        TemplateCategory.entries.forEach { category ->
          val selected = selectedCategory == category
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (selected) AmberGold.copy(alpha = 0.2f) else SmokedObsidian,
            border = BorderStroke(1.dp, if (selected) AmberGold else OutlineBorder),
            onClick = { selectedCategory = category },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("template_cat_${category.name.lowercase()}")
          ) {
            Text(
              text = category.label,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              color = if (selected) AmberGold else MutedSlate,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 440.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 8.dp)
      ) {
        items(filteredTemplates, key = { it.id }) { template ->
          Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = SmokedObsidian),
            border = BorderStroke(1.dp, template.accent.copy(alpha = 0.35f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("template_card_${template.id}")
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = template.title,
                  fontFamily = SpaceGroteskFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                  color = AlabasterWhite,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = BasaltSurface,
                  border = BorderStroke(
                    1.dp,
                    if (template.needsSearch) EmpiricalCyan.copy(alpha = 0.5f)
                    else SurplusGreen.copy(alpha = 0.5f)
                  )
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  ) {
                    Icon(
                      imageVector = if (template.needsSearch) Icons.Default.Public else Icons.Default.Bolt,
                      contentDescription = null,
                      tint = if (template.needsSearch) EmpiricalCyan else SurplusGreen,
                      modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                      text = if (template.needsSearch) "SEARCH" else "FAST",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 9.sp,
                      color = if (template.needsSearch) EmpiricalCyan else SurplusGreen
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = template.summary,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = MutedSlate
              )

              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedButton(
                  onClick = { onInsert(template) },
                  border = BorderStroke(1.dp, OutlineBorder),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("template_insert_${template.id}")
                ) {
                  Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Insert ${template.title}",
                    tint = AlabasterWhite,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Insert",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 12.sp,
                    color = AlabasterWhite
                  )
                }

                Button(
                  onClick = { onSend(template) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = template.accent,
                    contentColor = OnAmberGold
                  ),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("template_send_${template.id}")
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send ${template.title}",
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Send",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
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
