@file:OptIn(kotlinx.coroutines.FlowPreview::class)

package rs.digitaz.project.mbs.application.book.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import rs.digitaz.project.mbs.application.book.domain.BookRepository
import rs.digitaz.project.mbs.application.book.domain.Book
import rs.digitaz.project.mbs.application.book.domain.matchesFavorite
import rs.digitaz.project.mbs.application.core.domain.Result
import rs.digitaz.project.mbs.application.core.domain.onError
import rs.digitaz.project.mbs.application.core.domain.onSuccess
import rs.digitaz.project.mbs.application.core.presentation.toUiText
import rs.digitaz.project.mbs.application.passages.domain.PassageRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookListViewModel(
    private val bookRepository: BookRepository,
    private val passageRepository: PassageRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BookListState())
    val state: StateFlow<BookListState> = _state.asStateFlow()

    private var searchJob: Job? = null
    private var hasPerformedInitialSearch = false

    companion object {
        private val RANDOM_SEARCH_QUERIES = listOf(
            "Programming", "Beauty", "Fashion", "Cars", "Machines", "Lifestyle",
            "Philosophy", "Mathematics", "Engineering", "Architecture", "Science",
            "Medicine", "History", "Hobbit"
        )

        fun getRandomSearchQuery(): String {
            return RANDOM_SEARCH_QUERIES.random()
        }
    }

    init {

        observeSearchQuery()
    }

    private fun performRandomSearch() {
        if (hasPerformedInitialSearch) {
            return
        }
        hasPerformedInitialSearch = true

        viewModelScope.launch {
            val randomQuery = getRandomSearchQuery()
            _state.update {
                it.copy(
                    searchQuery = randomQuery,
                    isLoading = true,
                    errorMessage = null
                )
            }
            searchJob?.cancel()
            searchJob = searchBooks(randomQuery)
        }
    }

    fun onAction(action: BookListAction) {
        when (action) {
            is BookListAction.OnSearchQueryChange -> {
                _state.update {
                    it.copy(searchQuery = action.query)
                }
            }
            is BookListAction.OnCardSelected -> {
                _state.update {
                    it.copy(selectedCard = action.card)
                }

                if (action.card == BookListCard.MyFavorites) {
                    loadFavoriteBooks()
                }
            }
            is BookListAction.OnBookClick -> {

                _state.update {
                    it.copy(selectedBook = action.book)
                }

                if (_state.value.favoriteBooks.isEmpty()) {
                    loadFavoriteBooks()
                }
            }
            is BookListAction.PerformRandomSearch -> {
                performRandomSearch()
            }
            is BookListAction.LoadFavoriteBooks -> {
                loadFavoriteBooks()
            }
            is BookListAction.OnBackFromDetail -> {
                _state.update {
                    it.copy(selectedBook = null)
                }
            }
            is BookListAction.AddFavoriteBook -> {
                addFavoriteBook(action.book)
            }
            is BookListAction.RemoveFavoriteBook -> {
                removeFavoriteBook(action.bookId)
            }
            is BookListAction.LoadPassages -> {
                loadPassages(action.bookId, action.bookName)
            }
            is BookListAction.OnBackFromPassagesList -> {
                _state.update {
                    it.copy(
                        showPassagesList = false,
                        passagesBookName = null,
                        passagesBookId = null,
                        passages = emptyList()
                    )
                }
            }
            is BookListAction.ShowCreatePassageForm -> {
                _state.update {
                    it.copy(showCreatePassageForm = true)
                }
            }
            is BookListAction.OnBackFromCreatePassageForm -> {
                _state.update {
                    it.copy(showCreatePassageForm = false)
                }
            }
            is BookListAction.CreatePassage -> {
                createPassage(action.formData)
            }
            is BookListAction.DeletePassage -> {
                deletePassage(action.passageId)
            }
            is BookListAction.SearchDictionary -> {
                searchDictionary(action.query)
            }
        }
    }

    private fun addFavoriteBook(book: Book) {
        viewModelScope.launch {

            _state.update { it.copy(isLoading = true) }

            bookRepository.addFavoriteBook(book)
                .onSuccess { addedBook ->


                    _state.update { currentState ->
                        val updatedFavorites = if (currentState.favoriteBooks.none { favorite -> addedBook.matchesFavorite(favorite) }) {
                            currentState.favoriteBooks + addedBook
                        } else {
                            currentState.favoriteBooks
                        }
                        currentState.copy(
                            favoriteBooks = updatedFavorites,
                            isLoading = false
                        )
                    }

                    loadFavoriteBooks()
                }
                .onError { error ->


                    _state.update { currentState ->
                        currentState.copy(
                            errorMessage = error.toUiText(),
                            isLoading = false
                        )
                    }
                }
        }
    }

    private fun removeFavoriteBook(bookId: Long) {
        viewModelScope.launch {

            _state.update { it.copy(isLoading = true) }

            bookRepository.removeFavoriteBook(bookId)
                .onSuccess {

                    _state.update { currentState ->
                        val updatedFavorites = currentState.favoriteBooks.filter { it.bookId != bookId }
                        currentState.copy(
                            favoriteBooks = updatedFavorites,
                            isLoading = false
                        )
                    }

                    loadFavoriteBooks()
                }
                .onError { error ->


                    _state.update { currentState ->
                        currentState.copy(
                            errorMessage = error.toUiText(),
                            isLoading = false
                        )
                    }
                }
        }
    }

    private fun loadFavoriteBooks() {
        viewModelScope.launch {
            _state.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            bookRepository.getFavoriteBooks()
                .onSuccess { favorites ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            favoriteBooks = favorites
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            favoriteBooks = emptyList(),
                            isLoading = false,
                            errorMessage = error.toUiText()
                        )
                    }
                }
        }
    }

    private fun loadPassages(bookId: Long, bookName: String?) {
        viewModelScope.launch {
            _state.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            passageRepository.getPassagesFromBook(bookId)
                .onSuccess { passages ->
                    val passagesWithBookName = passages.map { passage ->
                        passage.copy(bookName = bookName)
                    }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            passages = passagesWithBookName,
                            showPassagesList = true,
                            passagesBookName = bookName,
                            passagesBookId = bookId
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            passages = emptyList(),
                            isLoading = false,
                            errorMessage = error.toUiText()
                        )
                    }
                }
        }
    }

    private fun createPassage(formData: rs.digitaz.project.mbs.application.passages.presentation.CreatePassageFormData) {
        val bookId = _state.value.passagesBookId
        if (bookId == null) {
            _state.update {
                it.copy(
                    errorMessage = rs.digitaz.project.mbs.application.core.presentation.UiText.DynamicString("Book ID not found")
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(isLoading = true, errorMessage = null)
            }


            val passage = rs.digitaz.project.mbs.application.passages.domain.Passage(
                passageId = null,
                page = formData.page,
                passageContent = formData.passageContent,
                userComment = formData.userComment,
                idea = formData.idea,
                bookChapter = formData.bookChapter,
                tags = formData.tags,
                bookName = null
            )




            passageRepository.createPassage(bookId, passage)
                .onSuccess { createdPassage ->


                    _state.update {
                        it.copy(
                            isLoading = true,
                            errorMessage = null,
                            showCreatePassageForm = false
                        )
                    }


                    loadPassages(bookId, _state.value.passagesBookName)
                }
                .onError { error ->

                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.toUiText(),
                            showCreatePassageForm = false
                        )
                    }
                }
        }
    }

    private fun deletePassage(passageId: Long) {
        val bookId = _state.value.passagesBookId
        if (bookId == null) {
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            passageRepository.deletePassage(passageId)
                .onSuccess {

                    loadPassages(bookId, _state.value.passagesBookName)
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.toUiText()
                        )
                    }
                }
        }
    }

    private fun searchDictionary(query: String) {
        if (query.isBlank()) {
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(isDictionaryLoading = true, dictionaryResult = null, errorMessage = null)
            }

            bookRepository.searchDictionary(query)
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            isDictionaryLoading = false,
                            dictionaryResult = result
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isDictionaryLoading = false,
                            dictionaryResult = null,
                            errorMessage = error.toUiText()
                        )
                    }
                }
        }
    }

    private fun observeSearchQuery() {
        state
            .map { it.searchQuery }
            .distinctUntilChanged()
            .debounce(500L)
            .onEach { query ->
                when {
                    query.isBlank() -> {

                        _state.update {
                            it.copy(
                                errorMessage = null,
                                searchResults = emptyList()
                            )
                        }
                    }
                    query.length >= 2 -> {
                        searchJob?.cancel()
                        searchJob = searchBooks(query)
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun searchBooks(query: String) = viewModelScope.launch {
        _state.update {
            it.copy(isLoading = true, errorMessage = null)
        }

        bookRepository.searchBooks(query)
            .onSuccess { results ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        searchResults = results
                    )
                }
            }
            .onError { error ->
                _state.update {
                    it.copy(
                        searchResults = emptyList(),
                        isLoading = false,
                        errorMessage = error.toUiText()
                    )
                }
            }
    }
}

