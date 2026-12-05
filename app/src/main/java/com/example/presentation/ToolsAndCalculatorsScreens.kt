package com.example.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.components.AcademyTopBar
import com.example.components.SafetyNoticeBanner
import com.example.domain.AppLanguage
import com.example.theme.RoyalBlue
import com.example.theme.SuccessEmerald
import com.example.utils.CalculatorMath
import com.example.utils.biText

@Composable
fun ElectronicsToolsScreen(
    language: AppLanguage,
    isOnline: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenCalculators: () -> Unit,
    onOpenIcDatabase: () -> Unit,
    onOpenNotes: () -> Unit
) {
    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "ইলেকট্রনিক্স টুলস ও গাইড", "Electronics Lab Tools"),
                language = language,
                isOnline = isOnline,
                onBackClick = onBack,
                onToggleLanguage = onToggleLanguage
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SafetyNoticeBanner(
                    language = language,
                    customMessage = biText(
                        language,
                        "নিচের ডায়োড ও ভোল্টেজ রেফারেন্সগুলো শুধুমাত্র শিক্ষামূলক ধারণা—মডেলভেদে মান ভিন্ন হতে পারে, তাই সর্বদা নির্দিষ্ট মডেলের স্কিম্যাটিক যাচাই করুন।",
                        "Reference readings below are educational guidelines only—actual values vary across phone models. Always verify with the device schematic."
                    )
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenCalculators)
                            .testTag("tools_open_calculators"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalBlue)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Default.Calculate, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = biText(language, "৬টি ক্যালকুলেটর", "6 Calculators"),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = biText(language, "Ohm, Resistor, Cost", "Ohm, Resistor, Cost"),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenNotes)
                            .testTag("tools_open_notes"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = biText(language, "ইলেকট্রনিক্স নোটস", "Electronics Notes"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = biText(language, "আপনার ল্যাব নোট", "Saved bench notes"),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenIcDatabase),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = biText(language, "IC নলেজ ডেটাবেস খুলুন", "Open IC Knowledge Database"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = biText(language, "PMIC, Charging IC, WTR, UFS ও PA পরিচিতি", "Search PMIC, Charging, WTR, UFS & PA"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = biText(language, "ডিজিটাল মাল্টিমিটার ও DC সাপ্লাই রেফারেন্স", "Multimeter & DC Bench Reference"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            val guideCards = listOf(
                Triple(
                    biText(language, "কোল্ড টেস্টিং (Diode Mode)", "Cold Testing (Diode Mode)"),
                    biText(language, "ব্যাটারি খুলে লাল প্রোব GND এবং কালো প্রোব টেস্ট পয়েন্টে ধরুন।", "Battery disconnected: Red probe on GND, Black probe on pad."),
                    "0.000V = Short | 0.250–0.650V = Typical Line | OL = Open"
                ),
                Triple(
                    biText(language, "SMD প্যাকেজ সাইজ গাইড", "SMD Package Size Guide"),
                    biText(language, "মোবাইল বোর্ডে ব্যবহৃত প্রধান SMD কোড (Inch):", "Standard imperial SMD sizes found on mobile boards:"),
                    "0201 (0.6×0.3mm) | 0402 (1.0×0.5mm) | 0603 (1.6×0.8mm)"
                ),
                Triple(
                    biText(language, "হট এয়ার তাপমাত্রা প্রোফাইল (সতর্কতা)", "Hot Air Thermal Profile (Caution)"),
                    biText(language, "বোর্ডের ধরন অনুযায়ী তাপ ও বাতাস নিয়ন্ত্রণ করুন।", "Adjust airflow and nozzle distance to avoid board blistering."),
                    "Plastic FPC: 260–290°C | Small SMD: 310–340°C | BGA IC: 350–375°C"
                )
            )

            itemsIndexed(guideCards) { _, item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.first, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(item.second, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = item.third,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorsScreen(
    language: AppLanguage,
    isOnline: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val tabs = listOf(
        biText(language, "ভোল্টেজ ডিভাইডার", "Voltage"),
        biText(language, "ওহমের সূত্র", "Ohm's Law"),
        biText(language, "রেজিস্টর কোড", "Resistor"),
        biText(language, "সিরিজ/প্যারালাল", "Series/Parallel"),
        biText(language, "ইউনিট কনভার্টার", "Unit Converter"),
        biText(language, "রিপেয়ার খরচ", "Repair Cost")
    )
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "ইলেকট্রনিক্স ক্যালকুলেটর", "Electronics Calculators"),
                language = language,
                isOnline = isOnline,
                onBackClick = onBack,
                onToggleLanguage = onToggleLanguage
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(tabs) { idx, label ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(label) },
                            modifier = Modifier.testTag("calc_tab_$idx")
                        )
                    }
                }
            }

            item {
                when (selectedTab) {
                    0 -> VoltageDividerCalculatorCard(language)
                    1 -> OhmsLawCalculatorCard(language)
                    2 -> ResistorColorCalculatorCard(language)
                    3 -> SeriesParallelCalculatorCard(language)
                    4 -> UnitConverterCalculatorCard(language)
                    else -> RepairCostEstimatorCard(language)
                }
            }
        }
    }
}

@Composable
private fun VoltageDividerCalculatorCard(language: AppLanguage) {
    var vin by remember { mutableStateOf("1.8") }
    var r1 by remember { mutableStateOf("10000") }
    var r2 by remember { mutableStateOf("10000") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = biText(language, "ভোল্টেজ ডিভাইডার (THERM / ADC লাইন)", "Voltage Divider Calculator (Vout)"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = vin, onValueChange = { vin = it },
                label = { Text("Vin (V)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true, modifier = Modifier.fillMaxWidth().testTag("vd_vin")
            )
            OutlinedTextField(
                value = r1, onValueChange = { r1 = it },
                label = { Text("R1 (Ω)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true, modifier = Modifier.fillMaxWidth().testTag("vd_r1")
            )
            OutlinedTextField(
                value = r2, onValueChange = { r2 = it },
                label = { Text("R2 (Ω)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true, modifier = Modifier.fillMaxWidth().testTag("vd_r2")
            )
            Button(
                onClick = {
                    val v = vin.toDoubleOrNull()
                    val r1v = r1.toDoubleOrNull()
                    val r2v = r2.toDoubleOrNull()
                    if (v == null || r1v == null || r2v == null) {
                        errorText = biText(language, "সঠিক সংখ্যা লিখুন।", "Enter valid numeric values.")
                        resultText = null
                    } else {
                        CalculatorMath.calculateVoltageDivider(v, r1v, r2v)
                            .onSuccess {
                                errorText = null
                                resultText = "Vout = ${String.format(java.util.Locale.US, "%.4f", it)} V"
                            }
                            .onFailure {
                                errorText = it.localizedMessage
                                resultText = null
                            }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("vd_calculate_btn")
            ) {
                Text(biText(language, "হিসাব করুন", "Calculate Vout"))
            }
            if (errorText != null) Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (resultText != null) ResultBox(resultText!!)
        }
    }
}

@Composable
private fun OhmsLawCalculatorCard(language: AppLanguage) {
    var v by remember { mutableStateOf("3.8") }
    var i by remember { mutableStateOf("") }
    var r by remember { mutableStateOf("10") }
    var p by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = biText(language, "ওহমের সূত্র (যেকোনো ২টি মান দিন)", "Ohm's Law (Enter any 2 values)"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = v, onValueChange = { v = it }, label = { Text("Voltage (V)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = i, onValueChange = { i = it }, label = { Text("Current (A)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = r, onValueChange = { r = it }, label = { Text("Resistance (Ω)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = p, onValueChange = { p = it }, label = { Text("Power (W)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = {
                    val vd = v.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                    val id = i.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                    val rd = r.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                    val pd = p.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                    CalculatorMath.solveOhmsLaw(vd, id, rd, pd)
                        .onSuccess { res ->
                            errorText = null
                            resultText = "V = ${String.format(java.util.Locale.US, "%.3f", res.voltageV)} V\n" +
                                "I = ${String.format(java.util.Locale.US, "%.3f", res.currentA)} A\n" +
                                "R = ${CalculatorMath.formatResistance(res.resistanceOhm)}\n" +
                                "P = ${String.format(java.util.Locale.US, "%.3f", res.powerW)} W"
                        }
                        .onFailure {
                            errorText = it.localizedMessage
                            resultText = null
                        }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ohm_calculate_btn")
            ) {
                Text(biText(language, "হিসাব করুন", "Solve Ohm's Law"))
            }
            if (errorText != null) Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (resultText != null) ResultBox(resultText!!)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResistorColorCalculatorCard(language: AppLanguage) {
    var is5Band by remember { mutableStateOf(false) }
    var b1 by remember { mutableIntStateOf(1) }
    var b2 by remember { mutableIntStateOf(0) }
    var b3 by remember { mutableIntStateOf(0) }
    var mult by remember { mutableIntStateOf(3) }
    var tol by remember { mutableIntStateOf(10) }

    val digitBands = remember { CalculatorMath.resistorBands.filter { it.digit >= 0 } }
    val tolBands = remember {
        CalculatorMath.resistorBands.mapIndexedNotNull { idx, b -> if (b.tolerance != null) idx to b else null }
    }

    val (resValue, resTol) = remember(is5Band, b1, b2, b3, mult, tol) {
        if (is5Band) CalculatorMath.calculateResistor5Band(b1, b2, b3, mult, tol)
        else CalculatorMath.calculateResistor4Band(b1, b2, mult, tol)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = biText(language, "রেজিস্টর কালার কোড", "Resistor Color Code"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = !is5Band, onClick = { is5Band = false }, label = { Text("4-Band") })
                    FilterChip(selected = is5Band, onClick = { is5Band = true }, label = { Text("5-Band") })
                }
            }

            ResultBox("$resValue  ($resTol)")

            BandSelectorRow("Band 1", digitBands.mapIndexed { idx, b -> idx to b.name }, b1) { b1 = it }
            BandSelectorRow("Band 2", digitBands.mapIndexed { idx, b -> idx to b.name }, b2) { b2 = it }
            if (is5Band) {
                BandSelectorRow("Band 3", digitBands.mapIndexed { idx, b -> idx to b.name }, b3) { b3 = it }
            }
            BandSelectorRow("Multiplier", CalculatorMath.resistorBands.mapIndexed { idx, b -> idx to b.name }, mult) { mult = it }
            BandSelectorRow("Tolerance", tolBands.map { it.first to "${it.second.name} (${it.second.tolerance})" }, tol) { tol = it }
        }
    }
}

@Composable
private fun BandSelectorRow(
    label: String,
    options: List<Pair<Int, String>>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(options) { _, (idx, name) ->
                val bandColor = Color(CalculatorMath.resistorBands[idx].colorHex)
                FilterChip(
                    selected = selected == idx,
                    onClick = { onSelect(idx) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(bandColor)
                        )
                    },
                    label = { Text(name, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }
}

@Composable
private fun SeriesParallelCalculatorCard(language: AppLanguage) {
    var isResistor by remember { mutableStateOf(true) }
    var isSeries by remember { mutableStateOf(true) }
    var valuesInput by remember { mutableStateOf("1000, 1000") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = biText(language, "সিরিজ / প্যারালাল ক্যালকুলেটর", "Series / Parallel Calculator"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = isResistor, onClick = { isResistor = true }, label = { Text("Resistors (Ω)") })
                FilterChip(selected = !isResistor, onClick = { isResistor = false }, label = { Text("Capacitors (µF)") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = isSeries, onClick = { isSeries = true }, label = { Text("Series") })
                FilterChip(selected = !isSeries, onClick = { isSeries = false }, label = { Text("Parallel") })
            }
            OutlinedTextField(
                value = valuesInput,
                onValueChange = { valuesInput = it },
                label = { Text(biText(language, "কমা দিয়ে মান লিখুন (যেমন 1000, 2200)", "Comma-separated values (e.g. 1000, 2200)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val nums = valuesInput.split(",").mapNotNull { it.trim().toDoubleOrNull() }
                    if (nums.isEmpty()) {
                        errorText = biText(language, "সঠিক সংখ্যা লিখুন।", "Enter valid comma-separated numbers.")
                        resultText = null
                    } else {
                        val res = if (isResistor) CalculatorMath.calculateSeriesParallelResistance(nums, isSeries)
                        else CalculatorMath.calculateSeriesParallelCapacitance(nums, isSeries)
                        res.onSuccess { total ->
                            errorText = null
                            resultText = if (isResistor) "Total = ${CalculatorMath.formatResistance(total)}"
                            else "Total = ${String.format(java.util.Locale.US, "%.3f", total)} µF"
                        }.onFailure {
                            errorText = it.localizedMessage
                            resultText = null
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(biText(language, "মোট মান হিসাব করুন", "Calculate Total"))
            }
            if (errorText != null) Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (resultText != null) ResultBox(resultText!!)
        }
    }
}

@Composable
private fun UnitConverterCalculatorCard(language: AppLanguage) {
    val categories = listOf(
        "Voltage" to listOf("µV", "mV", "V"),
        "Current" to listOf("µA", "mA", "A"),
        "Resistance" to listOf("Ω", "kΩ", "MΩ"),
        "Capacitance" to listOf("pF", "nF", "µF", "mF"),
        "Temperature" to listOf("°C", "°F")
    )
    var catIdx by remember { mutableIntStateOf(0) }
    val (category, units) = categories[catIdx]
    var fromIdx by remember(catIdx) { mutableIntStateOf(1.coerceAtMost(units.lastIndex)) }
    var toIdx by remember(catIdx) { mutableIntStateOf(units.lastIndex) }
    var inputVal by remember { mutableStateOf("1800") }

    val converted = remember(inputVal, catIdx, fromIdx, toIdx) {
        val v = inputVal.toDoubleOrNull()
        if (v == null) null
        else CalculatorMath.convertUnit(v, category, units[fromIdx], units[toIdx])
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = biText(language, "ইলেকট্রনিক্স ইউনিট কনভার্টার", "Electronics Unit Converter"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(categories) { idx, (name, _) ->
                    FilterChip(selected = catIdx == idx, onClick = { catIdx = idx }, label = { Text(name) })
                }
            }
            OutlinedTextField(
                value = inputVal,
                onValueChange = { inputVal = it },
                label = { Text(biText(language, "মান লিখুন", "Value")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("From:", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                units.forEachIndexed { idx, u ->
                    FilterChip(selected = fromIdx == idx, onClick = { fromIdx = idx }, label = { Text(u) })
                }
            }
            Text("To:", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                units.forEachIndexed { idx, u ->
                    FilterChip(selected = toIdx == idx, onClick = { toIdx = idx }, label = { Text(u) })
                }
            }
            if (converted != null) {
                ResultBox("${String.format(java.util.Locale.US, "%.4f", converted).trimEnd('0').trimEnd('.')} ${units[toIdx]}")
            } else {
                Text(biText(language, "সঠিক সংখ্যা লিখুন।", "Enter a valid number."), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun RepairCostEstimatorCard(language: AppLanguage) {
    var partsCost by remember { mutableStateOf("850") }
    var laborCost by remember { mutableStateOf("500") }
    var diagnosticFee by remember { mutableStateOf("100") }
    var marginPercent by remember { mutableStateOf("15") }
    var currency by remember { mutableStateOf("৳") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = biText(language, "রিপেয়ার কস্ট এস্টিমেটর", "Repair Cost Estimator"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = currency == "৳", onClick = { currency = "৳" }, label = { Text("BDT ৳") })
                    FilterChip(selected = currency == "$", onClick = { currency = "$" }, label = { Text("USD $") })
                }
            }

            OutlinedTextField(
                value = partsCost, onValueChange = { partsCost = it },
                label = { Text(biText(language, "পার্টস/IC খরচ", "Parts / IC Cost")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = laborCost, onValueChange = { laborCost = it },
                label = { Text(biText(language, "সার্ভিস চার্জ / শ্রম", "Technician Labor Fee")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = diagnosticFee, onValueChange = { diagnosticFee = it },
                    label = { Text(biText(language, "ডায়াগনস্টিক ফি", "Diagnostic")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = marginPercent, onValueChange = { marginPercent = it },
                    label = { Text(biText(language, "মার্জিন %", "Margin %")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = {
                    val p = partsCost.toDoubleOrNull()
                    val l = laborCost.toDoubleOrNull()
                    val d = diagnosticFee.toDoubleOrNull()
                    val m = marginPercent.toDoubleOrNull()
                    if (p == null || l == null || d == null || m == null) {
                        errorText = biText(language, "সব ঘরে সঠিক সংখ্যা দিন।", "Enter valid numbers in all fields.")
                        resultText = null
                    } else {
                        CalculatorMath.estimateRepairCost(p, l, d, m)
                            .onSuccess { est ->
                                errorText = null
                                resultText = "${biText(language, "বেস খরচ", "Base Cost")}: $currency${est.subtotal.toInt()}\n" +
                                    "${biText(language, "পার্টস মার্জিন", "Parts Margin")}: $currency${est.profitAmount.toInt()}\n" +
                                    "${biText(language, "গ্রাহক বিল (মোট)", "Customer Quote")}: $currency${est.totalQuote.toInt()}"
                            }
                            .onFailure {
                                errorText = it.localizedMessage
                                resultText = null
                            }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(biText(language, "বিল হিসাব করুন", "Estimate Quote"))
            }
            if (errorText != null) Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (resultText != null) ResultBox(resultText!!)
        }
    }
}

@Composable
private fun ResultBox(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SuccessEmerald.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = SuccessEmerald,
            modifier = Modifier.padding(14.dp)
        )
    }
}
