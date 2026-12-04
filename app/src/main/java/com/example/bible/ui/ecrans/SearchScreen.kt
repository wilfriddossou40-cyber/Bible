package com.example.bible.ui.ecrans

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bible.domain.model.Verse
import com.example.bible.ui.theme.DeepGreen
import com.example.bible.ui.theme.SoftGold

@Composable
fun SearchScreen(viewModel: SearchViewModel = viewModel()) {
    val query by viewModel.searchQuery.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    var selectedVerse by remember { mutableStateOf<Verse?>(null) }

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
            text = "Entrez un mot ou une expression pour trouver les versets correspondants.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Ex. amour, paix, Éternel") },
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

        // La saisie courante est immédiate ; la recherche démarre après son délai anti-frappe.
        when {
            query.isBlank() -> SearchMessage(
                title = "Commencez votre recherche",
                message = "Les résultats apparaîtront ici.",
            )
            searchState.query != query || searchState.isLoading -> LoadingSearch()
            searchState.errorMessage != null -> SearchMessage(
                title = "Recherche impossible",
                message = searchState.errorMessage,
                isError = true,
            )
            searchState.verses.isEmpty() -> SearchMessage(
                title = "Aucun résultat",
                message = "Essayez un autre mot-clé.",
            )
            else -> {
                Text(
                    text = "${searchState.verses.size} résultat${if (searchState.verses.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(searchState.verses, key = { it.id }) { verse ->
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

    // Le clic ouvre une carte décorative avec le texte et la référence du verset choisi.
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
