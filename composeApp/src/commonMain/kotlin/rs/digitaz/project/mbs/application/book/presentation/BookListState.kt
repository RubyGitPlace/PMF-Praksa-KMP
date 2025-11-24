package rs.digitaz.project.mbs.application.book.presentation

import rs.digitaz.project.mbs.application.book.domain.Book
import rs.digitaz.project.mbs.application.book.domain.DictionaryLookup
import rs.digitaz.project.mbs.application.core.presentation.UiText
import rs.digitaz.project.mbs.application.passages.domain.Passage

data class BookListState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<Book> = emptyList(),
    val favoriteBooks: List<Book> = emptyList(),
    val selectedCard: BookListCard = BookListCard.SearchBooks,
    val selectedBook: Book? = null,
    val passages: List<Passage> = emptyList(),
    val showPassagesList: Boolean = false,
    val passagesBookName: String? = null,
    val passagesBookId: Long? = null,
    val showCreatePassageForm: Boolean = false,
    val errorMessage: UiText? = null,
    val dictionaryResult: DictionaryLookup? = null,
    val dictionaryRawJson: String? = null,
    val isDictionaryLoading: Boolean = false
)

enum class BookListCard {
    SearchBooks,
    MyFavorites
}

