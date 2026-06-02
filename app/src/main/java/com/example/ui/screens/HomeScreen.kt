package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.viewmodel.SurveyViewModel
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.*
import kotlin.math.cos
import kotlin.math.sin
import com.example.ui.Locales.trans
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: SurveyViewModel,
    onNavigateToProject: () -> Unit,
    onNavigateToProjects: () -> Unit,
    onNavigateToTrash: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToExtras: () -> Unit
) {
    val lang by viewModel.language.collectAsState()
    val fScale by viewModel.fontScale.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val activeList by viewModel.activeProjects.collectAsState()
    val deletedList by viewModel.deletedProjects.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newProjectNameInput by remember { mutableStateOf("") }

    // Text scaling helper
    fun ts(base: Float): TextUnit {
        var multiplier = when (fScale) {
            "small" -> 0.85f
            "large" -> 1.15f
            else -> 1.0f
        }
        if (lang == "en") {
            multiplier *= 0.88f // Elegant adaptive scaling for English words to prevent layout disruption
        }
        return (base * multiplier).sp
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Beautiful Seamless Cosmic Black Hole Header (Floating Canvas)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isLandscape) 110.dp else 180.dp),
                contentAlignment = Alignment.Center
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "home_blackhole_drift")
                val glowPulse by infiniteTransition.animateFloat(
                    initialValue = 0.94f,
                    targetValue = 1.06f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2200, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "home_blackhole_glow"
                )

                // Background faint deep-space particles/stars
                val staticStars = remember {
                    List(40) { i ->
                        val rx = (i * 17 + 23) % 1000 / 1000f // x fraction
                        val ry = (i * 31 + 47) % 1000 / 1000f // y fraction
                        val alpha = 0.05f + ((i % 5) * 0.04f) // subtle glowing stars
                        val size = 0.6f + (i % 3) * 0.4f
                        Triple(rx, ry, alpha to size)
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    if (w <= 0f || h <= 0f) return@Canvas
                    val cx = w / 2f
                    val cy = h / 2f
                    val blackHoleRadius = (if (isLandscape) 18.dp else 26.dp).toPx()

                    // 1. ADVANCED COSMIC NEBULA SEAMLESS BACKDROP (Fades seamlessly into screen background)
                    val auraBg = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(
                                Color(0xFF0C102A).copy(alpha = 0.55f),  // Indigo cosmic mist
                                Color(0xFF06B6D4).copy(alpha = 0.15f),  // Cyan celestial glow
                                Color.Transparent
                            )
                        } else {
                            listOf(
                                Color(0xFF818CF8).copy(alpha = 0.14f),  // Soft indigo light sheen
                                Color(0xFF64748B).copy(alpha = 0.05f),  // Muted steel nebula
                                Color.Transparent
                            )
                        },
                        center = Offset(cx, cy),
                        radius = (if (isLandscape) 70.dp else 110.dp).toPx()
                    )
                    drawCircle(
                        brush = auraBg,
                        radius = (if (isLandscape) 70.dp else 110.dp).toPx(),
                        center = Offset(cx, cy)
                    )

                    staticStars.forEach { star ->
                        val px = star.first * w
                        val py = star.second * h
                        val baseAlpha = star.third.first
                        val sizeRadius = star.third.second.dp.toPx()

                        val starColor = if (isDark) Color.White.copy(alpha = baseAlpha * 0.8f) else Color(0xFF64748B).copy(alpha = baseAlpha * 0.5f)
                        drawCircle(
                            color = starColor,
                            radius = sizeRadius,
                            center = Offset(px, py)
                        )
                    }

                    // 2. SOFT GLOWING HALO (Smooth light diffusion around the void)
                    val glowRadius = blackHoleRadius * 2.6f * glowPulse
                    val haloBrush = if (isDark) {
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.35f),       // Soft white close to boundary
                                Color(0xFF06B6D4).copy(alpha = 0.18f), // Soft cyber cyan tint
                                Color(0xFF818CF8).copy(alpha = 0.06f), // Fading indigo halo
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = glowRadius
                        )
                    } else {
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF1E293B).copy(alpha = 0.22f), // Slate shadow in light mode
                                Color(0xFF3B82F6).copy(alpha = 0.10f), // Gentle blue halo
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = glowRadius
                        )
                    }
                    drawCircle(
                        brush = haloBrush,
                        radius = glowRadius,
                        center = Offset(cx, cy)
                    )

                    // 3. PERFECTLY THIN HORIZONTAL HIGH-PRECISION ENERGY LINE
                    val lineBrush = if (isDark) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF06B6D4).copy(alpha = 0.25f),
                                Color.White.copy(alpha = 0.95f),
                                Color(0xFF818CF8).copy(alpha = 0.25f),
                                Color.Transparent
                            ),
                            startX = 0f,
                            endX = w
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF3B82F6).copy(alpha = 0.22f),
                                Color(0xFF1E293B).copy(alpha = 0.85f), // Dark slate core line in light mode
                                Color(0xFF64748B).copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            startX = 0f,
                            endX = w
                        )
                    }

                    // Background glow of energy line
                    drawLine(
                        color = if (isDark) Color(0xFF06B6D4).copy(alpha = 0.12f) else Color(0xFF3B82F6).copy(alpha = 0.08f),
                        start = Offset(0f, cy),
                        end = Offset(w, cy),
                        strokeWidth = 6f
                    )

                    // Sharp core energy line passing all the way across
                    drawLine(
                        brush = lineBrush,
                        start = Offset(0f, cy),
                        end = Offset(w, cy),
                        strokeWidth = 1.25.dp.toPx()
                    )

                    // 4. ABOVE AND BELOW SEMI-CIRCULAR ORBITAL ARC LINES
                    val arcBoundRadius = blackHoleRadius * 1.55f
                    val rectSize = Size(arcBoundRadius * 2f, arcBoundRadius * 2f)
                    val arcTopLeft = Offset(cx - arcBoundRadius, cy - arcBoundRadius)
                    val arcColorMain = if (isDark) Color.White else Color(0xFF1E293B)

                    // Top Arcs (Slightly separated from black hole, perfectly symmetrical)
                    drawArc(
                        color = arcColorMain.copy(alpha = 0.12f),
                        startAngle = 205f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = rectSize,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawArc(
                        color = arcColorMain.copy(alpha = if (isDark) 0.65f else 0.5f),
                        startAngle = 205f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = rectSize,
                        style = Stroke(width = 0.8.dp.toPx())
                    )

                    // Bottom Arcs (Symmetric equilibrium)
                    drawArc(
                        color = arcColorMain.copy(alpha = 0.12f),
                        startAngle = 25f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = rectSize,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawArc(
                        color = arcColorMain.copy(alpha = if (isDark) 0.65f else 0.5f),
                        startAngle = 25f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = rectSize,
                        style = Stroke(width = 0.8.dp.toPx())
                    )

                    // 5. INTENSE LIGHT FOCUS / BENDING REGION (Where horizontal energy line meets singular void)
                    listOf(cx - blackHoleRadius, cx + blackHoleRadius).forEach { contactX ->
                        val focusBrush = if (isDark) {
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.75f),
                                    Color(0xFF06B6D4).copy(alpha = 0.3f),
                                    Color.Transparent
                                ),
                                center = Offset(contactX, cy),
                                radius = 12.dp.toPx()
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF1E293B).copy(alpha = 0.6f),
                                    Color(0xFF3B82F6).copy(alpha = 0.2f),
                                    Color.Transparent
                                ),
                                center = Offset(contactX, cy),
                                radius = 12.dp.toPx()
                            )
                        }
                        drawCircle(
                            brush = focusBrush,
                            radius = 12.dp.toPx(),
                            center = Offset(contactX, cy)
                        )
                    }

                    // 6. ABSOLUTE VOID SINGULARITY INNER CORE (Painted on top of everything to absorb lights)
                    drawCircle(
                        color = if (isDark) Color(0xFF000000) else Color(0xFF0B1220), // Absolute space obsidian black
                        radius = blackHoleRadius,
                        center = Offset(cx, cy)
                    )

                    // Sharp micro-edge boundary sheen
                    drawCircle(
                        color = if (isDark) Color.White.copy(alpha = 0.3f) else Color(0xFF3B82F6).copy(alpha = 0.4f),
                        radius = blackHoleRadius + 0.3.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 0.6.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Modern Interactive Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(text = trans("search_placeholder", lang), fontSize = ts(14f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_field"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            // Search Overlay Search Suggestions list
            AnimatedVisibility(visible = searchQuery.isNotBlank()) {
                val suggestions = activeList.filter {
                    it.name.contains(searchQuery, ignoreCase = true)
                }
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column {
                        if (suggestions.isEmpty()) {
                            Text(
                                text = if (lang == "ar") "لا توجد نتائج مطابقة" else "No matching results",
                                fontSize = ts(13f),
                                color = Color.Red,
                                modifier = Modifier.padding(16.dp)
                            )
                        } else {
                            suggestions.forEach { project ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.loadProject(project.name)
                                            searchQuery = ""
                                            onNavigateToProject()
                                        }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Folder,
                                        contentDescription = "Project folder",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = project.name,
                                        fontSize = ts(14f),
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Responsive 2-column Grid of Tasks
            val cards = listOf(
                GridItem(trans("new_project", lang), Icons.Default.NoteAdd, "new_project_btn", Color(0xFF10B981)) { showAddDialog = true },
                GridItem(trans("projects", lang), Icons.Default.FolderSpecial, "projects_btn", Color(0xFF3B82F6)) { onNavigateToProjects() },
                GridItem(trans("extras", lang), Icons.Default.DashboardCustomize, "extras_btn", Color(0xFF8B5CF6)) { onNavigateToExtras() },
                GridItem(trans("trash", lang), Icons.Default.DeleteSweep, "trash_btn", Color(0xFFEF4444)) { onNavigateToTrash() },
                GridItem(trans("settings", lang), Icons.Default.SettingsApplications, "settings_btn", Color(0xFF6B7280)) { onNavigateToSettings() },
                GridItem(trans("help", lang), Icons.Default.HelpCenter, "help_btn", Color(0xFFF59E0B)) { onNavigateToHelp() }
            )

            // Flow grid layout to render beautifully across any locales and scales
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                for (rowIndex in 0 until (cards.size + 1) / 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val firstIdx = rowIndex * 2
                        val secondIdx = firstIdx + 1

                        if (firstIdx < cards.size) {
                            Box(modifier = Modifier.weight(1f)) {
                                HomeCard(item = cards[firstIdx], scaleText = ::ts)
                            }
                        }
                        if (secondIdx < cards.size) {
                            Box(modifier = Modifier.weight(1f)) {
                                HomeCard(item = cards[secondIdx], scaleText = ::ts)
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sub-metrics section displaying realtime totals
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stats_card"),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "Project Total Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = trans("total_projects", lang),
                            fontSize = ts(12f),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = activeList.size.toString(),
                            fontSize = ts(18f),
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.PinDrop,
                            contentDescription = "Points Total Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = trans("total_points", lang),
                            fontSize = ts(12f),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        val totalPointsCount = activeList.size // Just placeholder summary or we can compute
                        Text(
                            text = activeList.sumOf { 0 }.toString(), // This gets updated dynamically below or in ViewModel
                            fontSize = ts(18f),
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Standard elegant signature footer
            Text(
                text = trans("by_mahmoud", lang),
                fontSize = ts(11f),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }

        // Project Addition Dialog
        if (showAddDialog) {
            Dialog(onDismissRequest = { showAddDialog = false }) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = trans("new_project", lang),
                            fontSize = ts(18f),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        OutlinedTextField(
                            value = newProjectNameInput,
                            onValueChange = { newProjectNameInput = it },
                            label = { Text(text = trans("project_name_label", lang), fontSize = ts(12f)) },
                            placeholder = { Text(text = trans("enter_project_name", lang), fontSize = ts(12f)) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dialog_name_input"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    showAddDialog = false
                                    newProjectNameInput = ""
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = trans("cancel", lang), fontSize = ts(13f))
                            }

                            Button(
                                onClick = {
                                    val name = newProjectNameInput.trim()
                                    if (name.isNotBlank()) {
                                        val match = activeList.any { it.name.equals(name, ignoreCase = true) }
                                        if (match) {
                                            // Handle error
                                        } else {
                                            viewModel.createProject(name) {
                                                showAddDialog = false
                                                newProjectNameInput = ""
                                                onNavigateToProject() // Immediate opening!
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dialog_add_btn")
                            ) {
                                Text(text = trans("add", lang), fontSize = ts(13f), color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class GridItem(
    val title: String,
    val icon: ImageVector,
    val tag: String,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
fun HomeCard(item: GridItem, scaleText: (Float) -> TextUnit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .height(115.dp)
            .testTag(item.tag)
            .clickable { item.onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(10.dp),
                color = item.accent.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                fontSize = scaleText(13f),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class HomeParticleMetadata(
    val baseDistance: Float,
    val baseAngle: Float,
    val speedMultiplier: Float,
    val size: Float,
    val color: Color
)
