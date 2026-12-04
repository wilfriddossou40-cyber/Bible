package com.example.bible.ui.ecrans

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bible.domain.model.Book
import com.example.bible.domain.model.Verse
import com.example.bible.ui.theme.DeepGreen
import com.example.bible.ui.theme.SoftGold

@Composable
fun SearchScreen(
    viewModel: SearchViewModel = viewModel(),
    onBookSelected: (Book, Int) -> Unit = { _, _ -> },
) {
    val query by viewModel.searchQuery.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    var selectedVerse by remember { mutableStateOf<Verse?>(null) }
    var bookForChapter by remember { mutableStateOf<Book?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Rechercher dans la Bible",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Recherchez un livre ou un mot-clé dans les Écritures.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Ex. Jean, amour, paix...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Rechercher")
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Effacer la recherche")
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {}),
            shape = RoundedCornerShape(14.dp),
        )

        // Mots-clés populaires / suggestions
        val popularKeywords = listOf("Jean", "Psaumes", "Amour", "Paix", "Foi", "Joie", "Grâce")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(popularKeywords) { keyword ->
                Surface(
                    onClick = { viewModel.onSearchQueryChange(keyword) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (query.equals(keyword, ignoreCase = true)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = keyword,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (query.equals(keyword, ignoreCase = true)) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        when {
            query.isBlank() -> SearchMessage(
                title = "Commencez votre recherche",
                message = "Tapez un livre ou un mot-clé ci-dessus.",
            )
            searchState.query != query || searchState.isLoading -> LoadingSearch()
            searchState.errorMessage != null -> SearchMessage(
                title = "Recherche impossible",
                message = searchState.errorMessage,
                isError = true,
            )
            searchState.verses.isEmpty() && searchState.matchingBooks.isEmpty() -> SearchMessage(
                title = "Aucun résultat",
                message = "Essayez un autre mot-clé ou nom de livre.",
            )
            else -> {
                val totalCount = searchState.verses.size + searchState.matchingBooks.size
                Text(
                    text = "$totalCount résultat${if (totalCount == 1) "" else "s"} trouvé${if (totalCount == 1) "" else "s"}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // 1. Livres correspondants
                    if (searchState.matchingBooks.isNotEmpty()) {
                        item {
                            Text(
                                text = "Livres bibliques",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        }
                        items(searchState.matchingBooks, key = { "book_${it.id}" }) { book ->
                            BookSearchResult(
                                book = book,
                                onClick = { bookForChapter = book },
                            )
                        }
                    }

                    // 2. Versets correspondants
                    if (searchState.verses.isNotEmpty()) {
                        item {
                            Text(
                                text = "Versets",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                            )
                        }
                        items(searchState.verses, key = { "verse_${it.id}" }) { verse ->
                            val bookName = searchState.bookNames[verse.bookId] ?: "Livre"
                            VerseSearchResult(
                                verse = verse,
                                reference = "$bookName ${verse.chapter}:${verse.verseNumber}",
                                onClick = { selectedVerse = verse },
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal de sélection de chapitre si un livre de la recherche est cliqué
    bookForChapter?.let { book ->
        AlertDialog(
            onDismissRequest = { bookForChapter = null },
            title = {
                Column {
                    Text(
                        text = book.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Sélectionnez un chapitre (1 à ${book.chapters})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                ) {
                    gridItems((1..book.chapters).toList()) { chapterNum ->
                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable {
                                    onBookSelected(book, chapterNum)
                                    bookForChapter = null
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            tonalElevation = 2.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = chapterNum.toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { bookForChapter = null }) {
                    Text("Fermer", color = MaterialTheme.colorScheme.primary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
        )
    }

    selectedVerse?.let { verse ->
        val reference = "${searchState.bookNames[verse.bookId] ?: "Livre"} ${verse.chapter}:${verse.verseNumber}"
        AlertDialog(
            onDismissRequest = { selectedVerse = null },
            title = { Text("Carte de verset") },
            text = {
                VerseImageCard(
                    verseText = verse.text,
                    reference = reference,
                )
            },
            confirmButton = {
                TextButton(onClick = { selectedVerse = null }) {
                    Text("Fermer")
                }
            },
        )
    }
}

@Composable
private fun SearchMessage(
    title: String,
    message: String?,
    isError: Boolean = false,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
        )
        message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LoadingSearch() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun BookSearchResult(
    book: Book,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Book,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
            )
            Column {
                Text(
                    text = book.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                    text = "${book.testament} • ${book.chapters} chapitres",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Composable
private fun VerseSearchResult(
    verse: Verse,
    reference: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = reference,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = verse.text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun VerseImageCard(
    verseText: String,
    reference: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepGreen, Color(0xFF526B51)),
                ),
            )
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = Icons.Default.FormatQuote,
            contentDescription = null,
            tint = SoftGold,
            modifier = Modifier.size(34.dp),
        )
        Text(
            text = verseText,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
        )
        HorizontalDivider(color = SoftGold.copy(alpha = 0.8f))
        Text(
            text = reference,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = SoftGold,
        )
    }
}
