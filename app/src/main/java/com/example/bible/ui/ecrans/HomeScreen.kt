package com.example.bible.ui.ecrans

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bible.domain.model.Book

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onBookSelected: (Book, Int) -> Unit = { _, _ -> },
) {
    val books by viewModel.books.collectAsState()
    val selectedTestament by viewModel.selectedTestament.collectAsState()
    var selectedBookForChapter by remember { mutableStateOf<Book?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        // En-tête
        Text(
            text = "📖 La Sainte Bible",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Traduction Louis Segond 1910",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Onglets de filtre par Testament
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedTestament == "TOUS",
                onClick = { viewModel.selectTestament("TOUS") },
                label = { Text("Tous (66)") },
            )
            FilterChip(
                selected = selectedTestament == "AT",
                onClick = { viewModel.selectTestament("AT") },
                label = { Text("Ancien Testament") },
            )
            FilterChip(
                selected = selectedTestament == "NT",
                onClick = { viewModel.selectTestament("NT") },
                label = { Text("Nouveau Testament") },
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Liste / Grille des livres
        if (books.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(books) { book ->
                    BookCard(
                        book = book,
                        onClick = { selectedBookForChapter = book },
                    )
                }
            }
        }
    }

    // Dialog de sélection du chapitre
    selectedBookForChapter?.let { book ->
        AlertDialog(
            onDismissRequest = { selectedBookForChapter = null },
            title = { Text(text = "${book.name} - Choisir le chapitre") },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                ) {
                    items(book.chapters) { chapterIndex ->
                        val chapterNum = chapterIndex + 1
                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable {
                                    onBookSelected(book, chapterNum)
                                    selectedBookForChapter = null
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$chapterNum",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedBookForChapter = null }) {
                    Text("Fermer")
                }
            },
        )
    }
}

@Composable
fun BookCard(
    book: Book,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
        ) {
            Text(
                text = book.name,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${book.chapters} chapitres",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = book.testament,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
