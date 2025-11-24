package rs.digitaz.project.mbs.application.book.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.ImageLoader
import rs.digitaz.project.mbs.application.user.domain.User
import rs.digitaz.project.mbs.application.book.domain.Book
import rs.digitaz.project.mbs.application.book.domain.DictionaryLookup
import rs.digitaz.project.mbs.application.book.domain.matchesFavorite
import rs.digitaz.project.mbs.application.core.presentation.BookAppLoadingAnimation

@Composable
fun BookListScreen(
    viewModel: BookListViewModel,
    currentUser: User?,
    imageLoader: ImageLoader,
    onUserNameClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()


    var showSearchDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }


    if (state.showCreatePassageForm) {
        rs.digitaz.project.mbs.application.passages.presentation.CreatePassageScreen(
            bookName = state.passagesBookName,
            onBackClick = {
                viewModel.onAction(BookListAction.OnBackFromCreatePassageForm)
            },
            onSubmit = { formData ->
                viewModel.onAction(BookListAction.CreatePassage(formData))
            }
        )
        return
    }


    if (state.showPassagesList) {
        rs.digitaz.project.mbs.application.passages.presentation.PassagesListScreen(
            passages = state.passages,
            bookName = state.passagesBookName,
            bookId = state.passagesBookId,
            isLoading = state.isLoading,
            errorMessage = state.errorMessage?.let { error ->
                when (error) {
                    is rs.digitaz.project.mbs.application.core.presentation.UiText.DynamicString -> error.value
                    else -> "An error occurred"
                }
            },
            onBackClick = {
                viewModel.onAction(BookListAction.OnBackFromPassagesList)
            },
            onPassageClick = { passage ->

            },
            onAddPassageClick = {
                viewModel.onAction(BookListAction.ShowCreatePassageForm)
            },
            onLoadPassages = { bookId ->

                viewModel.onAction(BookListAction.LoadPassages(bookId, state.passagesBookName))
            },
            onDeletePassage = { passageId ->
                viewModel.onAction(BookListAction.DeletePassage(passageId))
            }
        )
        return
    }


    state.selectedBook?.let { book ->
        SingleBookScreen(
            book = book,
            imageLoader = imageLoader,
            favoriteBooks = state.favoriteBooks,
            onBackClick = {
                viewModel.onAction(BookListAction.OnBackFromDetail)
            },
            onPassagesClick = {
                book.bookId?.let { bookId ->
                    viewModel.onAction(BookListAction.LoadPassages(bookId, book.title))
                }
            },
            onFavoriteClick = {

                val isFavorite = state.favoriteBooks.any { favorite -> book.matchesFavorite(favorite) }

                if (!isFavorite) {

                    viewModel.onAction(BookListAction.AddFavoriteBook(book))
                } else {

                    val favoriteBook = state.favoriteBooks.firstOrNull { favorite -> book.matchesFavorite(favorite) }
                    if (favoriteBook?.bookId != null) {
                        viewModel.onAction(BookListAction.RemoveFavoriteBook(favoriteBook.bookId))
                    }
                }
            }
        )
        return
    }


    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            viewModel.onAction(BookListAction.PerformRandomSearch)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        currentUser?.let { user ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .clickable(onClick = onUserNameClick)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8D5FF)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Welcome, ",
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = user.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "View Profile",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }


        Text(
            text = "Books",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabButton(
                text = "Find books",
                isSelected = state.selectedCard == BookListCard.SearchBooks,
                onClick = {
                    viewModel.onAction(BookListAction.OnCardSelected(BookListCard.SearchBooks))
                },
                modifier = Modifier.weight(1f)
            )


            IconButton(
                onClick = {
                    showSearchDialog = true
                },
                modifier = Modifier.size(56.dp)
            ) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = Color(0xFFE1BEE7)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            TabButton(
                text = "My Favorites",
                isSelected = state.selectedCard == BookListCard.MyFavorites,
                onClick = {
                    viewModel.onAction(BookListAction.OnCardSelected(BookListCard.MyFavorites))
                },
                modifier = Modifier.weight(1f)
            )
        }


        if (showSearchDialog) {
            AlertDialog(
                onDismissRequest = {
                    showSearchDialog = false
                    searchQuery = ""
                },
                title = {
                    Text("Dictionary Search")
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                label = { Text("Enter word...") }
                            )
                            IconButton(
                                onClick = {
                                    if (searchQuery.isNotBlank()) {
                                        viewModel.onAction(BookListAction.SearchDictionary(searchQuery))
                                    } else {
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }


                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp)
                            ) {
                                when {
                                    state.isDictionaryLoading -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator()
                                        }
                                    }
                                    state.dictionaryResult != null -> {
                                        val result = state.dictionaryResult!!
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(rememberScrollState())
                                                .padding(8.dp)
                                        ) {
                                            val formattedText = formatDictionaryLookup(result, MaterialTheme.colorScheme.primary)
                                            Text(
                                                text = formattedText,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                lineHeight = 20.sp
                                            )
                                        }
                                    }
                                    state.errorMessage != null -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (val error = state.errorMessage) {
                                                    is rs.digitaz.project.mbs.application.core.presentation.UiText.DynamicString -> error.value
                                                    else -> "An error occurred"
                                                },
                                                color = MaterialTheme.colorScheme.error,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }
                                    else -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Enter a word and click search",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                                fontSize = 14.sp,
                                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        showSearchDialog = false
                        searchQuery = ""
                    }) {
                        Text("Close")
                    }
                }
            )
        }


        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp)
        ) {
            when (state.selectedCard) {
                BookListCard.SearchBooks -> {
                    SearchBooksContent(
                        state = state,
                        imageLoader = imageLoader,
                        onSearchQueryChange = { query ->
                            viewModel.onAction(BookListAction.OnSearchQueryChange(query))
                        },
                        onBookClick = { book ->
                            viewModel.onAction(BookListAction.OnBookClick(book))
                        }
                    )
                }
                BookListCard.MyFavorites -> {
                    FavoriteBooksContent(
                        state = state,
                        imageLoader = imageLoader,
                        onBookClick = { book ->
                            viewModel.onAction(BookListAction.OnBookClick(book))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBooksContent(
    state: BookListState,
    imageLoader: ImageLoader,
    onSearchQueryChange: (String) -> Unit,
    onBookClick: (Book) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            label = { Text("Search for books...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true
        )


        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> {
                    BookAppLoadingAnimation(message = "Searching...")
                }
                state.errorMessage != null -> {
                    val error = state.errorMessage!!
                    Text(
                        text = when (error) {
                            is rs.digitaz.project.mbs.application.core.presentation.UiText.DynamicString -> error.value
                            is rs.digitaz.project.mbs.application.core.presentation.UiText.StringResourceId -> "Error occurred"
                        },
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
                state.searchResults.isEmpty() && state.searchQuery.isNotBlank() -> {
                    Text(
                        text = "No books found",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                state.searchResults.isEmpty() -> {
                    Text(
                        text = "Enter a search query to find books",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                            items(state.searchResults) { book ->
                                BookListItem(
                                    book = book,
                                    imageLoader = imageLoader,
                                    onClick = { onBookClick(book) }
                                )
                            }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            contentColor = if (isSelected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun FavoriteBooksContent(
    state: BookListState,
    imageLoader: ImageLoader,
    onBookClick: (Book) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            state.isLoading -> {
                BookAppLoadingAnimation(message = "Loading favorites...")
            }
            state.errorMessage != null -> {
                val error = state.errorMessage!!
                Text(
                    text = when (error) {
                        is rs.digitaz.project.mbs.application.core.presentation.UiText.DynamicString -> error.value
                        is rs.digitaz.project.mbs.application.core.presentation.UiText.StringResourceId -> "Error occurred"
                    },
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
            state.favoriteBooks.isEmpty() -> {
                Text(
                    text = "No favorite books yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.favoriteBooks) { book ->
                        BookListItem(
                            book = book,
                            imageLoader = imageLoader,
                            onClick = { onBookClick(book) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NoImagePlaceholder() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ImageNotSupported,
            contentDescription = "No image available",
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "No image",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BookListItem(
    book: Book,
    imageLoader: ImageLoader,
    onClick: () -> Unit
) {
    BookListElement(
        book = book,
        imageLoader = imageLoader,
        onClick = onClick
    )
}

@Composable
private fun BookListElement(
    book: Book,
    imageLoader: ImageLoader,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Column(
                modifier = Modifier.width(120.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    val thumbnail = book.thumbnail

                    if (!thumbnail.isNullOrBlank() && thumbnail != "null") {
                        AsyncImage(
                            model = thumbnail,
                            imageLoader = imageLoader,
                            contentDescription = "Book cover: ${book.title ?: "Unknown"}",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {

                        NoImagePlaceholder()
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = book.title ?: "Unknown Title",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )


                if (!book.authors.isNullOrEmpty()) {
                    Text(
                        text = "By: ${book.authors.joinToString(", ")}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }


                val summary = book.summary
                if (!summary.isNullOrBlank()) {
                    Text(
                        text = summary,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        lineHeight = 18.sp
                    )
                } else {
                    Text(
                        text = "No summary found",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
}

private fun formatDictionaryLookup(lookup: DictionaryLookup, highlightColor: Color): AnnotatedString {
    return buildAnnotatedString {
        var hasContent = false


        if (lookup.word.isNotBlank()) {
            hasContent = true
            withStyle(style = SpanStyle(
                fontWeight = FontWeight.Bold,
                color = highlightColor
            )) {
                append("Word: ")
            }
            withStyle(style = SpanStyle(
                fontWeight = FontWeight.Bold,
                color = highlightColor
            )) {
                append(lookup.word)
            }
            append("\n\n")
        }


        if (lookup.definitions.isNotEmpty()) {
            hasContent = true


            val firstDef = lookup.definitions[0]
            withStyle(style = SpanStyle(
                fontWeight = FontWeight.Bold,
                color = highlightColor
            )) {
                append("Definition: ")
            }
            withStyle(style = SpanStyle(
                fontWeight = FontWeight.Bold,
                color = highlightColor
            )) {
                append(firstDef.definition)
            }
            append("\n\n")


            val useCaseExamples = lookup.definitions
                .mapNotNull { it.useCaseExample }
                .filter { it.isNotBlank() }
                .take(3)

            if (useCaseExamples.isNotEmpty()) {
                withStyle(style = SpanStyle(
                    fontWeight = FontWeight.Bold,
                    color = highlightColor
                )) {
                    append("Use case examples: ")
                }
                append("\n")

                useCaseExamples.forEachIndexed { index, useCase ->
                    withStyle(style = SpanStyle(
                        fontWeight = FontWeight.Bold,
                        color = highlightColor
                    )) {
                        append("${index + 1}. $useCase")
                    }
                    if (index < useCaseExamples.size - 1) {
                        append("\n")
                    }
                }
            }
        }


        if (!hasContent) {
            append("No data available in dictionary lookup result.")
        }
    }
}


