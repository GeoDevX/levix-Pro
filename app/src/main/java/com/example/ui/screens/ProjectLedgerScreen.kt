package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.viewmodel.SurveyViewModel
import com.example.ui.Locales.trans

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectLedgerScreen(
    viewModel: SurveyViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val lang by viewModel.language.collectAsState()
    val fScale by viewModel.fontScale.collectAsState()

    val currentProj by viewModel.currentProject.collectAsState()
    val pointsList by viewModel.points.collectAsState()

    var backSightInput by remember { mutableStateOf("") }
    var referenceBmInput by remember { mutableStateOf("") }
    var staffReadingInput by remember { mutableStateOf("") }

    var selectedMethodTab by remember { mutableStateOf(0) } // 0: IH (Instrument Height), 1: Rise & Fall

    var showEditDialog by remember { mutableStateOf(false) }
    var editPointNoInput by remember { mutableStateOf("") }
    var editPointReadInput by remember { mutableStateOf("") }

    fun ts(base: Float): TextUnit {
        var multiplier = when (fScale) {
            "small" -> 0.85f
            "large" -> 1.15f
            else -> 1.0f
        }
        if (lang == "en") {
            multiplier *= 0.88f
        }
        return (base * multiplier).sp
    }

    if (currentProj == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "No project selected", fontSize = ts(16f))
        }
        return
    }

    val proj = currentProj!!

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = proj.name, fontSize = ts(18f), fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("ledger_back")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.verifyLeveling { message ->
                                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.testTag("verify_ledger_btn")
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = "Math Check", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // 1. Bench Mark Creation Card (BS / BM)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = trans("add_rubir", lang),
                        fontSize = ts(14f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = backSightInput,
                            onValueChange = { backSightInput = it },
                            label = { Text(text = trans("back_reading", lang), fontSize = ts(10f)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bs_input_field"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        OutlinedTextField(
                            value = referenceBmInput,
                            onValueChange = { referenceBmInput = it },
                            label = { Text(text = trans("elevation_entry", lang), fontSize = ts(10f)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bm_input_field"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val bs = backSightInput.toDoubleOrNull()
                                val bm = referenceBmInput.toDoubleOrNull()
                                if (bs != null && bm != null) {
                                    viewModel.addInstrument(bs, bm, "روبير")
                                    backSightInput = ""
                                    referenceBmInput = ""
                                } else {
                                    Toast.makeText(context, trans("invalid_reading", lang), Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_bm_btn")
                        ) {
                            Text(text = trans("add_rubir", lang), fontSize = ts(11f), color = Color.White)
                        }

                        Button(
                            onClick = {
                                val bs = backSightInput.toDoubleOrNull()
                                val bm = referenceBmInput.toDoubleOrNull()
                                if (bs != null && bm != null) {
                                    viewModel.addInstrument(bs, bm, "دوران")
                                    backSightInput = ""
                                    referenceBmInput = ""
                                } else {
                                    Toast.makeText(context, trans("invalid_reading", lang), Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("move_cp_btn")
                        ) {
                            Text(text = trans("move_instrument", lang), fontSize = ts(11f), color = Color.White)
                        }
                    }
                }
            }

            // 2. Intermediate Sight staff inputs view
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = trans("add_points_section", lang),
                        fontSize = ts(14f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = staffReadingInput,
                            onValueChange = { staffReadingInput = it },
                            placeholder = { Text(text = trans("point_reading_label", lang), fontSize = ts(12f)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("staff_reading_input"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        Button(
                            onClick = {
                                val isRead = staffReadingInput.toDoubleOrNull()
                                if (isRead != null) {
                                    viewModel.addPoint(isRead) { success ->
                                        if (!success) {
                                            Toast.makeText(context, trans("add_instrument_first", lang), Toast.LENGTH_LONG).show()
                                        }
                                    }
                                    staffReadingInput = ""
                                } else {
                                    Toast.makeText(context, trans("invalid_reading", lang), Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.0f)
                                .height(50.dp)
                                .testTag("add_staff_read_btn")
                        ) {
                            Text(text = trans("add", lang), fontSize = ts(12f), color = Color.White)
                        }
                    }
                }
            }

            // 3. Edit & Delete panel
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.deleteLastPoint() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("delete_last_btn")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "", modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = trans("delete_last", lang), fontSize = ts(11f), color = Color.White)
                    }

                    Button(
                        onClick = { showEditDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_point_btn")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "", modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = trans("edit_point", lang), fontSize = ts(11f), color = Color.White)
                    }
                }
            }

            // 4. Detailed scrolling table ledger sheets
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = trans("ledger_table", lang),
                        fontSize = ts(14f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // Method tabs switch toggle
                    TabRow(
                        selectedTabIndex = selectedMethodTab,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        Tab(
                            selected = selectedMethodTab == 0,
                            onClick = { selectedMethodTab = 0 },
                            text = { Text(text = trans("level_surface_table_tab", lang), fontSize = ts(11f), fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.testTag("tab_ih_method")
                        )
                        Tab(
                            selected = selectedMethodTab == 1,
                            onClick = { selectedMethodTab = 1 },
                            text = { Text(text = trans("rise_fall_table_tab", lang), fontSize = ts(11f), fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.testTag("tab_rf_method")
                        )
                    }

                    // Render tabular layouts wrapped dynamically in scrolling boxes
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .horizontalScroll(rememberScrollState())
                    ) {
                        if (pointsList.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (lang == "ar") "لا توجد أي قراءات مدخلة مسبقاً!" else "No readings imported yet!",
                                    fontSize = ts(12f),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        } else {
                            if (selectedMethodTab == 0) {
                                // Instrument Setup method table layout
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    // Header
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary)
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        TableHeaderCell(trans("point_no", lang), ts(11f), 50)
                                        TableHeaderCell(trans("point_reading", lang), ts(11f), 80)
                                        TableHeaderCell(trans("point_elevation", lang), ts(11f), 90)
                                        TableHeaderCell(trans("inst_level", lang), ts(11f), 90)
                                        TableHeaderCell(trans("notes", lang), ts(11f), 100)
                                    }

                                    // Rows list
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        pointsList.forEach { point ->
                                            val isBack = point.note == "روبير" || point.note == "دوران"
                                            val rowBg = when {
                                                isBack -> Color(0xFFEF4444).copy(alpha = 0.08f)
                                                else -> Color(0xFFF59E0B).copy(alpha = 0.08f)
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(rowBg)
                                                    .padding(8.dp),
                                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                                            ) {
                                                TableCellText(point.pointNumber.toString(), ts(11f), 50)
                                                TableCellText(String.format("%.3f", point.reading), ts(11f), 80)
                                                TableCellText(String.format("%.3f", point.elevation), ts(11f), 90)
                                                TableCellText(String.format("%.3f", point.instrumentLevel), ts(11f), 90)
                                                TableCellText(point.note, ts(11f), 100)
                                            }
                                        }
                                    }
                                }
                            } else {
                                // Rise & Fall method table layout
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    // Header
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary)
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        TableHeaderCell(trans("point_no", lang), ts(11f), 50)
                                        TableHeaderCell(trans("point_reading", lang), ts(11f), 80)
                                        TableHeaderCell(if (lang == "ar") "ارتفاع" else "Rise", ts(11f), 70)
                                        TableHeaderCell(if (lang == "ar") "انخفاض" else "Fall", ts(11f), 70)
                                        TableHeaderCell(trans("point_elevation", lang), ts(11f), 90)
                                        TableHeaderCell(trans("notes", lang), ts(11f), 90)
                                    }

                                    // Rows list with Rise/Fall computing on client state
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        pointsList.forEachIndexed { idx, point ->
                                            var riseStr = ""
                                            var fallStr = ""
                                            if (idx > 0) {
                                                val prev = pointsList[idx - 1]
                                                val diff = prev.reading - point.reading
                                                if (diff > 0) {
                                                    riseStr = String.format("%.3f", diff)
                                                } else if (diff < 0) {
                                                    fallStr = String.format("%.3f", -diff)
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                                    .padding(8.dp),
                                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                                            ) {
                                                TableCellText(point.pointNumber.toString(), ts(11f), 50)
                                                TableCellText(String.format("%.3f", point.reading), ts(11f), 80)
                                                TableCellText(riseStr, ts(11f), 70, color = Color(0xFF10B981))
                                                TableCellText(fallStr, ts(11f), 70, color = Color(0xFFEF4444))
                                                TableCellText(String.format("%.3f", point.elevation), ts(11f), 90)
                                                TableCellText(point.note, ts(11f), 90)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. PDF & CSV export action bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.exportToPDF(context)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("expr_pdf_btn")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = trans("export_pdf", lang), fontSize = ts(12f), color = Color.White)
                }

                Button(
                    onClick = {
                        viewModel.exportToCSV(context)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("expr_csv_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Default.GridOn, contentDescription = "")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = trans("export_csv", lang), fontSize = ts(12f), color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }

        // Editing Dialog Popup
        if (showEditDialog) {
            Dialog(onDismissRequest = { showEditDialog = false }) {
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
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = trans("edit_point", lang),
                            fontSize = ts(18f),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = editPointNoInput,
                            onValueChange = { editPointNoInput = it },
                            label = { Text(text = if (lang == "ar") "رقم النقطة" else "Point Number", fontSize = ts(12f)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_point_no_input"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        OutlinedTextField(
                            value = editPointReadInput,
                            onValueChange = { editPointReadInput = it },
                            label = { Text(text = if (lang == "ar") "القراءة الجديدة" else "New Staff Reading", fontSize = ts(12f)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_point_read_input"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    showEditDialog = false
                                    editPointNoInput = ""
                                    editPointReadInput = ""
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = trans("cancel", lang), fontSize = ts(13f))
                            }

                            Button(
                                onClick = {
                                    val no = editPointNoInput.toIntOrNull()
                                    val reading = editPointReadInput.toDoubleOrNull()
                                    if (no != null && reading != null) {
                                        viewModel.editPoint(no, reading)
                                        showEditDialog = false
                                        editPointNoInput = ""
                                        editPointReadInput = ""
                                        Toast.makeText(context, if (lang == "ar") "تم تعديل النقطة بنجاح!" else "Point updated successfully!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, trans("invalid_reading", lang), Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_edit_btn")
                            ) {
                                Text(text = if (lang == "ar") "تعديل" else "Edit", fontSize = ts(13f), color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TableHeaderCell(text: String, fontSize: TextUnit, widthDp: Int) {
    Text(
        text = text,
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(widthDp.dp)
    )
}

@Composable
fun TableCellText(text: String, fontSize: TextUnit, widthDp: Int, color: Color = Color.Unspecified) {
    Text(
        text = text,
        fontSize = fontSize,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        color = if (color == Color.Unspecified) MaterialTheme.colorScheme.onSurface else color,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(widthDp.dp)
    )
}
