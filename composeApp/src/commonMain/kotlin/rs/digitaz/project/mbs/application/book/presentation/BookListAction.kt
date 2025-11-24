package rs.digitaz.project.mbs.application.book.presentation

import rs.digitaz.project.mbs.application.book.domain.Book

sealed class BookListAction {
    data class OnSearchQueryChange(val query: String) : BookListAction()
    data class OnCardSelected(val card: BookListCard) : BookListAction()
    data class OnBookClick(val book: Book) : BookListAction()
    object PerformRandomSearch : BookListAction()
    object LoadFavoriteBooks : BookListAction()
    object OnBackFromDetail : BookListAction()
    data class AddFavoriteBook(val book: Book) : BookListAction()
    data class RemoveFavoriteBook(val bookId: Long) : BookListAction()
    data class LoadPassages(val bookId: Long, val bookName: String?) : BookListAction()
    object OnBackFromPassagesList : BookListAction()
    object ShowCreatePassageForm : BookListAction()
    object OnBackFromCreatePassageForm : BookListAction()
    data class CreatePassage(val formData: rs.digitaz.project.mbs.application.passages.presentation.CreatePassageFormData) : BookListAction()
    data class DeletePassage(val passageId: Long) : BookListAction()
    data class SearchDictionary(val query: String) : BookListAction()
}

