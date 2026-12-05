package com.example.presentation

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.database.LessonEntity
import com.example.database.PdfBookmarkEntity
import com.example.database.PdfDocumentEntity
import com.example.domain.AppLanguage
import com.example.utils.biText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfReaderScreen(
    initialPdfId: String,
    initialPage: Int,
    language: AppLanguage,
    highQualityPdf: Boolean,
    pdfDocuments: List<PdfDocumentEntity>,
    pdfBookmarks: List<PdfBookmarkEntity>,
    allLessons: List<LessonEntity>,
    onBack: () -> Unit,
    onPageChanged: (pdfId: String, page: Int) -> Unit,
    onTrackStudySeconds: (Long) -> Unit,
    onToggleBookmark: (pdfId: String, page: Int, existing: PdfBookmarkEntity?, favoriteOnly: Boolean) -> Unit,
    onImportPdf: (Uri, (PdfDocumentEntity) -> Unit) -> Unit
) {
    var activePdfId by remember(initialPdfId) { mutableStateOf(initialPdfId) }
    val activeDoc = remember(pdfDocuments, activePdfId) {
        pdfDocuments.firstOrNull { it.id == activePdfId } ?: pdfDocuments.firstOrNull()
    }

    var currentPage by remember(activeDoc?.id, initialPage) {
        val total = (activeDoc?.totalPages ?: 1).coerceAtLeast(1)
        mutableIntStateOf(initialPage.coerceIn(1, total))
    }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var isFullScreen by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showLibrarySheet by remember { mutableStateOf(false) }

    val recentPages = remember { mutableStateListOf<Int>() }

    LaunchedEffect(activeDoc?.id, currentPage) {
        val doc = activeDoc ?: return@LaunchedEffect
        onPageChanged(doc.id, currentPage)
        if (!recentPages.contains(currentPage)) {
            recentPages.add(0, currentPage)
            if (recentPages.size > 15) recentPages.removeAt(recentPages.lastIndex)
        }
    }

    LaunchedEffect(activeDoc?.id) {
        while (true) {
            delay(15_000L)
            onTrackStudySeconds(15L)
        }
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportPdf(uri) { imported ->
                activePdfId = imported.id
                currentPage = 1
                zoomScale = 1f
                panOffset = Offset.Zero
            }
        }
    }

    val currentBookmark = remember(pdfBookmarks, activeDoc?.id, currentPage) {
        pdfBookmarks.firstOrNull { it.pdfId == activeDoc?.id && it.pageNumber == currentPage }
    }

    val totalPages = (activeDoc?.totalPages ?: 1).coerceAtLeast(1)

    Scaffold(
        topBar = {
            if (!isFullScreen) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = activeDoc?.title ?: "PDF Reader",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1
                            )
                            Text(
                                text = "${biText(language, "পৃষ্ঠা", "Page")} $currentPage / $totalPages",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("pdf_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showSearchDialog = true },
                            modifier = Modifier.testTag("pdf_search_btn")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search PDF")
                        }
                        IconButton(
                            onClick = {
                                activeDoc?.let { doc ->
                                    onToggleBookmark(doc.id, currentPage, currentBookmark, false)
                                }
                            },
                            modifier = Modifier.testTag("pdf_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (currentBookmark != null) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark Page",
                                tint = if (currentBookmark != null) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = {
                                activeDoc?.let { doc ->
                                    onToggleBookmark(doc.id, currentPage, currentBookmark, true)
                                }
                            },
                            modifier = Modifier.testTag("pdf_favorite_btn")
                        ) {
                            Icon(
                                imageVector = if (currentBookmark?.isFavorite == true) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Favorite Page",
                                tint = if (currentBookmark?.isFavorite == true) Color(0xFFF59E0B)
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { showLibrarySheet = true },
                            modifier = Modifier.testTag("pdf_library_btn")
                        ) {
                            Icon(Icons.Default.History, contentDescription = "Recent & PDFs")
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!isFullScreen) {
                Surface(
                    tonalElevation = 3.dp,
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        if (totalPages > 1) {
                            Slider(
                                value = currentPage.toFloat(),
                                onValueChange = {
                                    currentPage = it.roundToInt().coerceIn(1, totalPages)
                                    zoomScale = 1f
                                    panOffset = Offset.Zero
                                },
                                valueRange = 1f..totalPages.toFloat(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilledTonalIconButton(
                                    onClick = {
                                        if (currentPage > 1) {
                                            currentPage--
                                            zoomScale = 1f
                                            panOffset = Offset.Zero
                                        }
                                    },
                                    enabled = currentPage > 1,
                                    modifier = Modifier.testTag("pdf_prev_page")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "Previous Page")
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        if (currentPage < totalPages) {
                                            currentPage++
                                            zoomScale = 1f
                                            panOffset = Offset.Zero
                                        }
                                    },
                                    enabled = currentPage < totalPages,
                                    modifier = Modifier.testTag("pdf_next_page")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Next Page")
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        zoomScale = (zoomScale - 0.5f).coerceAtLeast(1f)
                                        if (zoomScale == 1f) panOffset = Offset.Zero
                                    }
                                ) {
                                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out")
                                }
                                Text(
                                    text = "${(zoomScale * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                IconButton(
                                    onClick = { zoomScale = (zoomScale + 0.5f).coerceAtMost(4f) }
                                ) {
                                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In")
                                }
                                IconButton(
                                    onClick = { isFullScreen = true },
                                    modifier = Modifier.testTag("pdf_fullscreen_btn")
                                ) {
                                    Icon(Icons.Default.Fullscreen, contentDescription = "Full Screen")
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF0F172A)),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val targetPxWidth = with(density) {
                val base = maxWidth.toPx().toInt().coerceAtLeast(720)
                val multiplier = if (highQualityPdf) 2.2f else 1.5f
                (base * multiplier).toInt().coerceAtMost(2400)
            }

            val renderedBitmap by produceState<Bitmap?>(
                initialValue = null,
                key1 = activeDoc?.localPath,
                key2 = currentPage,
                key3 = targetPxWidth
            ) {
                val doc = activeDoc ?: return@produceState
                value = withContext(Dispatchers.IO) {
                    renderPdfPageBitmap(File(doc.localPath), currentPage - 1, targetPxWidth)
                }
            }

            val bmp = renderedBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "PDF Page $currentPage",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (zoomScale * zoom).coerceIn(1f, 4f)
                                zoomScale = newScale
                                if (newScale > 1f) {
                                    panOffset += pan
                                } else {
                                    panOffset = Offset.Zero
                                }
                            }
                        }
                        .graphicsLayer {
                            scaleX = zoomScale
                            scaleY = zoomScale
                            translationX = panOffset.x
                            translationY = panOffset.y
                        }
                )
            } else {
                CircularProgressIndicator(color = Color.White)
            }

            if (isFullScreen) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$currentPage/$totalPages",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                        IconButton(onClick = { isFullScreen = false }) {
                            Icon(
                                Icons.Default.FullscreenExit,
                                contentDescription = "Exit Full Screen",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSearchDialog) {
        var searchQuery by remember { mutableStateOf("") }
        val pageJump = searchQuery.trim().toIntOrNull()
        val matchingLessons = remember(searchQuery, allLessons) {
            val q = searchQuery.trim()
            if (q.isEmpty()) allLessons.take(8)
            else allLessons.filter {
                it.titleBn.contains(q, true) ||
                    it.titleEn.contains(q, true) ||
                    it.technicalTerms.contains(q, true) ||
                    it.pdfPageNumber.toString() == q
            }
        }
        AlertDialog(
            onDismissRequest = { showSearchDialog = false },
            title = { Text(biText(language, "PDF পেজ / টপিক খুঁজুন", "Search PDF Page or Topic")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text(biText(language, "পেজ নম্বর বা শব্দ লিখুন", "Enter page # or keyword")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pageJump != null && pageJump in 1..totalPages) {
                        Button(
                            onClick = {
                                currentPage = pageJump
                                zoomScale = 1f
                                panOffset = Offset.Zero
                                showSearchDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(biText(language, "পেজ $pageJump-এ যান", "Jump to Page $pageJump"))
                        }
                    }
                    LazyColumn(modifier = Modifier.height(220.dp)) {
                        items(matchingLessons, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentPage = item.pdfPageNumber.coerceIn(1, totalPages)
                                        zoomScale = 1f
                                        panOffset = Offset.Zero
                                        showSearchDialog = false
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = biText(language, item.titleBn, item.titleEn),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "p.${item.pdfPageNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSearchDialog = false }) {
                    Text(biText(language, "বন্ধ করুন", "Close"))
                }
            }
        )
    }

    if (showLibrarySheet) {
        ModalBottomSheet(onDismissRequest = { showLibrarySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = biText(language, "PDF ও বুকমার্ক", "PDF Files & Bookmarks"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.testTag("pdf_import_button")
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(biText(language, "PDF ইমপোর্ট", "Import PDF"))
                    }
                }

                pdfDocuments.forEach { doc ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                activePdfId = doc.id
                                currentPage = doc.lastOpenedPage.coerceIn(1, doc.totalPages.coerceAtLeast(1))
                                showLibrarySheet = false
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (doc.id == activeDoc?.id) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${doc.totalPages} ${biText(language, "পৃষ্ঠা", "pages")} • ${doc.fileName}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                if (recentPages.isNotEmpty()) {
                    Text(
                        text = biText(language, "সম্প্রতি দেখা পৃষ্ঠা", "Recent Pages"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentPages.take(6).forEach { pg ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.clickable {
                                    currentPage = pg.coerceIn(1, totalPages)
                                    showLibrarySheet = false
                                }
                            ) {
                                Text(
                                    text = "p.$pg",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                val docBookmarks = pdfBookmarks.filter { it.pdfId == activeDoc?.id }
                if (docBookmarks.isNotEmpty()) {
                    Text(
                        text = biText(language, "সেভ করা পেজ", "Saved Pages"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    docBookmarks.take(6).forEach { bm ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentPage = bm.pageNumber.coerceIn(1, totalPages)
                                    showLibrarySheet = false
                                }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(bm.label, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = if (bm.isFavorite) "★ p.${bm.pageNumber}" else "p.${bm.pageNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun renderPdfPageBitmap(file: File, pageIndex: Int, targetWidth: Int): Bitmap? {
    if (!file.exists()) return null
    return try {
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                if (pageIndex < 0 || pageIndex >= renderer.pageCount) return null
                renderer.openPage(pageIndex).use { page ->
                    val ratio = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                    val width = targetWidth.coerceAtLeast(400)
                    val height = (width * ratio).roundToInt().coerceAtLeast(400)
                    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(AndroidColor.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                }
            }
        }
    } catch (_: Exception) {
        null
    }
}
