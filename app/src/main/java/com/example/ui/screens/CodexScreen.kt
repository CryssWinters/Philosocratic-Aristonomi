package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Warrant
import com.example.ui.theme.AlabasterWhite
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DimSlate
import com.example.ui.theme.EmpiricalCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OutlineBorder
import com.example.ui.theme.SmokedObsidian
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.viewmodel.CodexViewModel

@Composable
fun CodexScreen(
  viewModel: CodexViewModel,
  isSignedIn: Boolean
) {
  if (!isSignedIn) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(ObsidianVoid)
        .padding(24.dp)
        .testTag("codex_signed_out"),
      contentAlignment = Alignment.Center
    ) {
      CloudSignInCard(
        title = "WARRANT CODEX",
        description = "Sign in with Google to save, organize, and sync your active philosophical warrants across sessions.",
        onAuthSuccess = {}
      )
    }
    return
  }

  val warrants by viewModel.warrants.collectAsState()
  val searchQuery by viewModel.searchQuery.collectAsState()
  val selectedAffect by viewModel.selectedAffectFilter.collectAsState()

  val filteredWarrants = warrants.filter { w ->
    (selectedAffect == null || w.affectName.equals(selectedAffect, ignoreCase = true)) &&
      (searchQuery.isBlank() || w.title.contains(searchQuery, ignoreCase = true) || w.empiricalAnchor.contains(searchQuery, ignoreCase = true))
  }

  val uniqueAffects = warrants.map { it.affectName }.distinct()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .testTag("codex_screen")
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {
      // Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "WARRANT CODEX",
            fontFamily = CinzelFontFamily,
            fontSize = 18.sp,
            color = AmberGold
          )
          Text(
            text = "Empirical Anchors & Active Resonance",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 12.sp,
            color = MutedSlate
          )
        }

        if (warrants.isEmpty()) {
          Button(
            onClick = { viewModel.seedDefaultPhilosophicalAxioms() },
            colors = ButtonDefaults.buttonColors(containerColor = BasaltSurface, contentColor = AmberGold),
            border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("seed_axioms_button")
          ) {
            Text("Seed Axioms", fontFamily = SpaceGroteskFontFamily, fontSize = 11.sp)
          }
        }
      }

      // Constellation Canvas (Visualizing interconnected warrants)
      if (warrants.isNotEmpty()) {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = BasaltSurface),
          border = androidx.compose.foundation.BorderStroke(1.dp, OutlineBorder),
          modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
        ) {
          Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            val nodeCount = warrants.size
            val step = if (nodeCount > 1) size.width / (nodeCount + 1) else size.width / 2f

            warrants.forEachIndexed { i, warrant ->
              val x = step * (i + 1)
              val y = size.height * (0.35f + (i % 3) * 0.25f)
              val color = if (warrant.isActive) AmberGold else DimSlate

              if (i > 0) {
                val prevX = step * i
                val prevY = size.height * (0.35f + ((i - 1) % 3) * 0.25f)
                drawLine(
                  color = OutlineBorder,
                  start = Offset(prevX, prevY),
                  end = Offset(x, y),
                  strokeWidth = 1.5f
                )
              }

              drawCircle(
                color = color,
                radius = if (warrant.isActive) 7f else 4f,
                center = Offset(x, y)
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
      }

      // Search & Filter
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { viewModel.setSearchQuery(it) },
        placeholder = { Text("Search empirical warrants or anchors...", color = DimSlate, fontSize = 13.sp) },
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = BasaltSurface,
          unfocusedContainerColor = BasaltSurface,
          focusedTextColor = AlabasterWhite,
          unfocusedTextColor = AlabasterWhite,
          focusedBorderColor = AmberGold,
          unfocusedBorderColor = OutlineBorder
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth().testTag("codex_search_field")
      )

      // Affect Filter Chips
      if (uniqueAffects.isNotEmpty()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          uniqueAffects.forEach { affect ->
            val isSelected = selectedAffect == affect
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (isSelected) AmberGold else BasaltSurface,
              border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) AmberGold else OutlineBorder),
              modifier = Modifier.clickable { viewModel.selectAffectFilter(affect) }
            ) {
              Text(
                text = affect,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = if (isSelected) ObsidianVoid else AlabasterWhite,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Warrants List
      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(filteredWarrants) { warrant ->
          Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (warrant.isActive) BasaltSurface else SmokedObsidian.copy(alpha = 0.5f)
            ),
            border = androidx.compose.foundation.BorderStroke(
              1.dp,
              if (warrant.isActive) AmberGold.copy(alpha = 0.4f) else OutlineBorder
            ),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = warrant.title,
                  fontFamily = CinzelFontFamily,
                  fontSize = 15.sp,
                  color = if (warrant.isActive) AlabasterWhite else MutedSlate,
                  modifier = Modifier.weight(1f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = if (warrant.isActive) "ACTIVE" else "MUTED",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = if (warrant.isActive) AmberGold else DimSlate
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Switch(
                    checked = warrant.isActive,
                    onCheckedChange = { viewModel.toggleActive(warrant) },
                    colors = SwitchDefaults.colors(
                      checkedThumbColor = AmberGold,
                      checkedTrackColor = AmberGold.copy(alpha = 0.3f),
                      uncheckedThumbColor = DimSlate,
                      uncheckedTrackColor = BasaltSurface
                    ),
                    modifier = Modifier.size(36.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(4.dp))

              Surface(
                shape = RoundedCornerShape(4.dp),
                color = SmokedObsidian,
                modifier = Modifier.padding(vertical = 4.dp)
              ) {
                Text(
                  text = "AFFECT: ${warrant.affectName}",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 10.sp,
                  color = EmpiricalCyan,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }

              Spacer(modifier = Modifier.height(6.dp))

              Text(
                text = "Empirical Anchor: ${warrant.empiricalAnchor}",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 12.sp,
                color = MutedSlate
              )

              Spacer(modifier = Modifier.height(6.dp))

              Text(
                text = "Philosophical Warrant: ${warrant.philosophicalWarrant}",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 13.sp,
                color = AmberGold
              )

              if (!warrant.counterIllusion.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Counter-Illusion: ${warrant.counterIllusion}",
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 11.sp,
                  color = DimSlate
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
              ) {
                IconButton(
                  onClick = { viewModel.deleteWarrant(warrant.id) },
                  modifier = Modifier.size(48.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Warrant",
                    tint = DimSlate,
                    modifier = Modifier.size(16.dp)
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
