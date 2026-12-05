package com.example.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.components.AcademyTopBar
import com.example.components.EmptyStateCard
import com.example.components.LessonListCard
import com.example.components.SourceBadgeChip
import com.example.database.IcEntity
import com.example.domain.AppLanguage
import com.example.domain.SearchResultsBundle
import com.example.utils.AppStrings
import com.example.utils.biText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    language: AppLanguage,
    isOnline: Boolean,
    recentSearches: List<String>,
    onToggleLanguage: () -> Unit,
    onExecuteSearch: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val popularTags = listOf(
        "Charging Problem", "Fake Charging", "Power IC", "CPU",
        "UFS", "Baseband", "WiFi Problem", "Camera Problem",
        "No Service", "PMIC", "Reballing", "7"
    )

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = AppStrings.search(language),
                language = language,
                isOnline = isOnline,
                onToggleLanguage = onToggleLanguage
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(AppStrings.searchHint(language)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { if (query.isNotBlank()) onExecuteSearch(query.trim()) }
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )

            Button(
                onClick = { if (query.isNotBlank()) onExecuteSearch(query.trim()) },
                enabled = query.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("global_search_submit"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(biText(language, "সার্চ করুন", "Search All Knowledge"))
            }

            Text(
                text = biText(language, "জনপ্রিয় টেকনিক্যাল টপিক ও ফল্ট", "Popular Faults & Technical Terms"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                popularTags.forEach { tag ->
                    SuggestionChip(
                        onClick = { onExecuteSearch(tag) },
                        label = { Text(tag) }
                    )
                }
            }

            if (recentSearches.isNotEmpty()) {
                Text(
                    text = biText(language, "সাম্প্রতিক সার্চ", "Recent Searches"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recentSearches.forEach { term ->
                        FilterChip(
                            selected = false,
                            onClick = { onExecuteSearch(term) },
                            label = { Text(term) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultsScreen(
    query: String,
    results: SearchResultsBundle,
    language: AppLanguage,
    isOnline: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onRunSearch: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenPdfPage: (Int) -> Unit,
    onOpenNotes: () -> Unit
) {
    LaunchedEffect(query) {
        onRunSearch(query)
    }

    var localQuery by remember(query) { mutableStateOf(query) }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "সার্চ ফলাফল", "Search Results"),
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = localQuery,
                        onValueChange = { localQuery = it },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = { if (localQuery.isNotBlank()) onRunSearch(localQuery) },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            }

            if (results.matchedPdfPage != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPdfPage(results.matchedPdfPage) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = biText(
                                    language,
                                    "সরাসরি PDF পেজ ${results.matchedPdfPage} খুলুন",
                                    "Open PDF Page ${results.matchedPdfPage} directly"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (results.lessons.isEmpty() && results.ics.isEmpty() && results.notes.isEmpty() && results.matchedPdfPage == null) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Search,
                        title = biText(language, "কিছু পাওয়া যায়নি", "No Matches Found"),
                        subtitle = biText(
                            language,
                            "অন্য শব্দ যেমন Power IC, Charging, UFS, Baseband বা পেজ নম্বর লিখে খুঁজুন।",
                            "Try another keyword such as Power IC, Charging, UFS, Baseband, or a page number."
                        )
                    )
                }
            }

            if (results.ics.isNotEmpty()) {
                item {
                    Text(
                        text = biText(language, "IC ডেটাবেস (${results.ics.size})", "IC Database (${results.ics.size})"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(results.ics, key = { it.id }) { ic ->
                    IcInfoCard(
                        ic = ic,
                        language = language,
                        onOpenLesson = onOpenLesson,
                        onOpenPdfPage = onOpenPdfPage
                    )
                }
            }

            if (results.lessons.isNotEmpty()) {
                item {
                    Text(
                        text = biText(language, "পাঠসমূহ (${results.lessons.size})", "Lessons (${results.lessons.size})"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(results.lessons, key = { it.id }) { lesson ->
                    LessonListCard(
                        lesson = lesson,
                        language = language,
                        onClick = { onOpenLesson(lesson.id) }
                    )
                }
            }

            if (results.notes.isNotEmpty()) {
                item {
                    Text(
                        text = biText(language, "ব্যক্তিগত নোটস (${results.notes.size})", "Personal Notes (${results.notes.size})"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(results.notes, key = { it.id }) { note ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenNotes() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(note.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(note.content, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IcDatabaseScreen(
    ics: List<IcEntity>,
    language: AppLanguage,
    isOnline: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenPdfPage: (Int) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }

    val categories = remember(ics) {
        listOf("ALL") + ics.map { it.category }.distinct()
    }

    val filtered = remember(ics, search, selectedCategory) {
        ics.filter { ic ->
            val catMatch = selectedCategory == "ALL" || ic.category == selectedCategory
            val q = search.trim()
            val qMatch = q.isEmpty() ||
                ic.icName.contains(q, true) ||
                ic.category.contains(q, true) ||
                ic.mainFunctionBn.contains(q, true) ||
                ic.mainFunctionEn.contains(q, true) ||
                ic.relatedSectionEn.contains(q, true)
            catMatch && qMatch
        }
    }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "IC নলেজ ডেটাবেস", "IC Knowledge Database"),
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text(biText(language, "IC নাম বা কাজ খুঁজুন (যেমন PMIC, WTR, BQ)", "Search IC name or function")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ic_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(if (cat == "ALL") biText(language, "সব IC", "All ICs") else cat) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Memory,
                        title = biText(language, "কোনো IC পাওয়া যায়নি", "No Matching ICs"),
                        subtitle = biText(language, "অন্য নাম বা ক্যাটাগরি দিয়ে খুঁজুন।", "Try another IC name or category.")
                    )
                }
            } else {
                items(filtered, key = { it.id }) { ic ->
                    IcInfoCard(
                        ic = ic,
                        language = language,
                        onOpenLesson = onOpenLesson,
                        onOpenPdfPage = onOpenPdfPage
                    )
                }
            }
        }
    }
}

@Composable
fun IcInfoCard(
    ic: IcEntity,
    language: AppLanguage,
    onOpenLesson: (String) -> Unit,
    onOpenPdfPage: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = ic.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                SourceBadgeChip(sourceType = ic.sourceType, language = language)
            }

            Text(
                text = ic.icName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${biText(language, "মূল কাজ:", "Main Function:")} ${biText(language, ic.mainFunctionBn, ic.mainFunctionEn)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = biText(language, ic.explanationBn, ic.explanationEn),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "${biText(language, "সংশ্লিষ্ট সেকশন:", "Section:")} ${biText(language, ic.relatedSectionBn, ic.relatedSectionEn)} • PDF p.${ic.referencePage}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onOpenLesson(ic.relatedLessonId) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(biText(language, "পাঠ পড়ুন", "Open Lesson"))
                }
                OutlinedButton(
                    onClick = { onOpenPdfPage(ic.referencePage) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("PDF p.${ic.referencePage}")
                }
            }
        }
    }
}
