package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.SurveyViewModel
import com.example.ui.Locales.trans

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtrasHubScreen(
    viewModel: SurveyViewModel,
    onNavigateBack: () -> Unit
) {
    val lang by viewModel.language.collectAsState()
    val fScale by viewModel.fontScale.collectAsState()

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

    var currentTab by remember { mutableStateOf(0) } // 0: Calculator, 1: Unit Converter, 2: Formulas

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = trans("extras", lang), fontSize = ts(18f), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("extras_back")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
        ) {
            // Elegant top tab switcher row
            TabRow(
                selectedTabIndex = currentTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    text = { Text(text = trans("calculator", lang), fontSize = ts(11f), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    icon = { Icon(Icons.Default.Calculate, contentDescription = "Calculator tab", modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.testTag("calc_tab")
                )
                Tab(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    text = { Text(text = trans("unit_converter", lang), fontSize = ts(11f), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    icon = { Icon(Icons.Default.CompareArrows, contentDescription = "Converter tab", modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.testTag("conv_tab")
                )
                Tab(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    text = { Text(text = trans("formulas", lang), fontSize = ts(11f), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    icon = { Icon(Icons.Default.Functions, contentDescription = "Formulas tab", modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.testTag("formulas_tab")
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (currentTab) {
                    0 -> CalculatorView(viewModel, ::ts)
                    1 -> UnitConverterView(viewModel, ::ts)
                    2 -> FormulasView(viewModel, ::ts)
                }
            }
        }
    }
}

@Composable
fun CalculatorView(viewModel: SurveyViewModel, ts: (Float) -> TextUnit) {
    val lang by viewModel.language.collectAsState()
    var inputExpr by remember { mutableStateOf("") }
    var expressionResult by remember { mutableStateOf("") }
    val calcHistory = remember { mutableStateListOf<HistoryItem>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = trans("calculator_title", lang),
            fontSize = ts(15f),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Scientific Display Panel
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = inputExpr.ifEmpty { "0" },
                    fontSize = ts(20f),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = expressionResult.ifEmpty { "=" },
                    fontSize = ts(16f),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Scientific Quick-Inject Buttons
        val row1 = listOf("sin", "cos", "tan", "sqrt")
        val row2 = listOf("sin⁻¹", "cos⁻¹", "tan⁻¹", "^")
        val row3 = listOf("π", "e", "(", ")")

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(row1, row2, row3).forEach { keys ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    keys.forEach { op ->
                        Button(
                            onClick = {
                                if (op == "sqrt") {
                                    inputExpr += "sqrt("
                                } else if (op in listOf("sin", "cos", "tan", "sin⁻¹", "cos⁻¹", "tan⁻¹")) {
                                    inputExpr += "$op("
                                } else {
                                    inputExpr += op
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("btn_sci_$op")
                        ) {
                            Text(text = op, fontSize = ts(11f), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Mechanical numeric pad
        val rowsNum = listOf(
            listOf("7", "8", "9", "/"),
            listOf("4", "5", "6", "*"),
            listOf("1", "2", "3", "-"),
            listOf("0", ".", "C", "+")
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rowsNum.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { char ->
                        Button(
                            onClick = {
                                when (char) {
                                    "C" -> {
                                        inputExpr = ""
                                        expressionResult = ""
                                    }
                                    else -> inputExpr += char
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (char == "C") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (char == "C") MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("btn_num_$char")
                        ) {
                            Text(text = char, fontSize = ts(15f), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Primary Evaluation Bar
        Button(
            onClick = {
                if (inputExpr.isNotBlank()) {
                    try {
                        val numeric = viewModel.evaluateScientific(inputExpr)
                        val formatted = String.format("%.6f", numeric).trimEnd('0').trimEnd('.')
                        expressionResult = "= $formatted"
                        calcHistory.add(0, HistoryItem(expr = inputExpr, result = formatted))
                    } catch (e: Exception) {
                        expressionResult = "= " + (if (lang == "ar") "خطأ حسابي" else "Math Error")
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("submit_calc_btn")
        ) {
            Text(text = "=", fontSize = ts(18f), fontWeight = FontWeight.Bold, color = Color.White)
        }

        // History Logs Panel
        if (calcHistory.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = trans("calc_history", lang),
                fontSize = ts(13f),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    calcHistory.take(5).forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.expr,
                                fontSize = ts(12f),
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "= ${item.result}",
                                fontSize = ts(12f),
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

data class HistoryItem(val expr: String, val result: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterView(viewModel: SurveyViewModel, ts: (Float) -> TextUnit) {
    val lang by viewModel.language.collectAsState()
    val categories = listOf("length", "volume", "area", "angles")

    var selectedCategory by remember { mutableStateOf("length") }
    var inputAmount by remember { mutableStateOf("") }
    var outputAmount by remember { mutableStateOf("") }

    // Units map per categories
    val unitsMap = mapOf(
        "length" to listOf("m", "cm", "mm", "km", "inch", "ft"),
        "volume" to listOf("m³", "l", "ml", "gallon"),
        "area" to listOf("m²", "cm²", "hectare", "acre", "faddan"),
        "angles" to listOf("degree", "radian", "gradian")
    )

    var unitFrom by remember(selectedCategory) { mutableStateOf(unitsMap[selectedCategory]!![0]) }
    var unitTo by remember(selectedCategory) { mutableStateOf(unitsMap[selectedCategory]!![1]) }

    fun processConversion() {
        val amt = inputAmount.toDoubleOrNull()
        if (amt == null) {
            outputAmount = ""
            return
        }

        val result = when (selectedCategory) {
            "length" -> convertLength(amt, unitFrom, unitTo)
            "volume" -> convertVolume(amt, unitFrom, unitTo)
            "area" -> convertArea(amt, unitFrom, unitTo)
            "angles" -> convertAngles(amt, unitFrom, unitTo)
            else -> 0.0
        }
        outputAmount = String.format("%.5f", result).trimEnd('0').trimEnd('.')
    }

    LaunchedEffect(inputAmount, unitFrom, unitTo, selectedCategory) {
        processConversion()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = trans("unit_converter", lang),
            fontSize = ts(15f),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Horizontal Category Filter Buttons (Length, Volume, Area, Angles ONLY)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                Button(
                    onClick = { selectedCategory = cat },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedCategory == cat) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selectedCategory == cat) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cat_$cat")
                ) {
                    Text(
                        text = trans(cat, lang),
                        fontSize = ts(10f),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Amount Input text field
        OutlinedTextField(
            value = inputAmount,
            onValueChange = { inputAmount = it },
            label = { Text(text = trans("input_value", lang), fontSize = ts(11f)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("conv_input"),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )

        // Dropdowns / Switch selectors of From-To
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = trans("from", lang), fontSize = ts(11f), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                // Clean selectors using scrollable chip box instead of buggy menus
                Row(modifier = Modifier.height(40.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    unitsMap[selectedCategory]!!.forEach { u ->
                        ElevatedFilterChip(
                            selected = unitFrom == u,
                            onClick = { unitFrom = u },
                            label = { Text(u, fontSize = ts(11f)) }
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(text = trans("to", lang), fontSize = ts(11f), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.height(40.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    unitsMap[selectedCategory]!!.forEach { u ->
                        ElevatedFilterChip(
                            selected = unitTo == u,
                            onClick = { unitTo = u },
                            label = { Text(u, fontSize = ts(11f)) }
                        )
                    }
                }
            }
        }

        // Output Result card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = trans("result", lang),
                    fontSize = ts(12f),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = outputAmount.ifEmpty { "..." },
                    fontSize = ts(22f),
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

// Geodesic math helper converters
fun convertLength(v: Double, from: String, to: String): Double {
    val meters = when (from) {
        "m" -> v
        "cm" -> v / 100.0
        "mm" -> v / 1000.0
        "km" -> v * 1000.0
        "inch" -> v * 0.0254
        "ft" -> v * 0.3048
        else -> v
    }
    return when (to) {
        "m" -> meters
        "cm" -> meters * 100.0
        "mm" -> meters * 1000.0
        "km" -> meters / 1000.0
        "inch" -> meters / 0.0254
        "ft" -> meters / 0.3048
        else -> meters
    }
}

fun convertVolume(v: Double, from: String, to: String): Double {
    val liters = when (from) {
        "m³" -> v * 1000.0
        "l" -> v
        "ml" -> v / 1000.0
        "gallon" -> v * 3.78541
        else -> v
    }
    return when (to) {
        "m³" -> liters / 1000.0
        "l" -> liters
        "ml" -> liters * 1000.0
        "gallon" -> liters / 3.78541
        else -> liters
    }
}

fun convertArea(v: Double, from: String, to: String): Double {
    val sqMeters = when (from) {
        "m²" -> v
        "cm²" -> v / 10000.0
        "hectare" -> v * 10000.0
        "acre" -> v * 4046.86
        "faddan" -> v * 4200.83
        else -> v
    }
    return when (to) {
        "m²" -> sqMeters
        "cm²" -> sqMeters * 10000.0
        "hectare" -> sqMeters / 10000.0
        "acre" -> sqMeters / 4046.86
        "faddan" -> sqMeters / 4200.83
        else -> sqMeters
    }
}

fun convertAngles(v: Double, from: String, to: String): Double {
    val deg = when (from) {
        "degree" -> v
        "radian" -> Math.toDegrees(v)
        "gradian" -> v * 0.9
        else -> v
    }
    return when (to) {
        "degree" -> deg
        "radian" -> Math.toRadians(deg)
        "gradian" -> deg / 0.9
        else -> deg
    }
}

@Composable
fun FormulasView(viewModel: SurveyViewModel, ts: (Float) -> TextUnit) {
    val lang by viewModel.language.collectAsState()
    val list = listOf(
        FormulaItem(trans("triangle_area", lang), listOf("tri_base_height", "tri_sides", "tri_sine", "tri_right", "tri_equilateral")),
        FormulaItem(trans("quad_area", lang), listOf("para_area", "trap_area", "rhom_area")),
        FormulaItem(trans("regular_area", lang), listOf("regular_formula")),
        FormulaItem(trans("circle_area", lang), listOf("circ_formula", "sect_formula")),
        FormulaItem(trans("bearings", lang), listOf("circ_bearing", "reduced_bearing", "quadrant_1", "quadrant_2", "quadrant_3", "quadrant_4")),
        FormulaItem(trans("coordinates", lang), listOf("dist_coords", "bear_coords", "unknown_coords")),
        FormulaItem(trans("level_distance", lang), listOf("level_dist_formula")),
        FormulaItem(trans("triangle_angles", lang), listOf("sine_law", "pythagoras"))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = trans("formulas_subtitle", lang),
            fontSize = ts(13f),
            color = MaterialTheme.colorScheme.secondary
        )

        for (item in list) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.School, contentDescription = "", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = item.catName,
                            fontSize = ts(14f),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (formKey in item.formulaKeys) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = trans(formKey, lang),
                                    fontSize = ts(12f),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class FormulaItem(val catName: String, val formulaKeys: List<String>)
