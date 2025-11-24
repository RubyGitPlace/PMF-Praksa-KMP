package rs.digitaz.project.mbs.application.passages.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePassageScreen(
    bookName: String? = null,
    onBackClick: () -> Unit,
    onSubmit: (CreatePassageFormData) -> Unit = {}
) {
    var page by remember { mutableStateOf("") }
    var passageContent by remember { mutableStateOf("") }
    var userComment by remember { mutableStateOf("") }
    var idea by remember { mutableStateOf("") }
    var bookChapter by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }


    var pageError by remember { mutableStateOf<String?>(null) }
    var passageContentError by remember { mutableStateOf<String?>(null) }
    var bookChapterError by remember { mutableStateOf<String?>(null) }
    var userCommentError by remember { mutableStateOf<String?>(null) }
    var ideaError by remember { mutableStateOf<String?>(null) }


    fun validateForm(): Boolean {
        var isValid = true


        val pageValidationError = if (page.isBlank() || page.toIntOrNull() == null) {
            isValid = false
            "Page is required and must be a number"
        } else {
            null
        }
        pageError = pageValidationError


        val passageContentValidationError = if (passageContent.isBlank()) {
            isValid = false
            "Passage Content is required"
        } else {
            null
        }
        passageContentError = passageContentValidationError


        val bookChapterValidationError = if (bookChapter.isBlank()) {
            isValid = false
            "Book Chapter is required"
        } else {
            null
        }
        bookChapterError = bookChapterValidationError


        val userCommentValidationError = if (userComment.isBlank()) {
            isValid = false
            "User Comment is required"
        } else {
            null
        }
        userCommentError = userCommentValidationError


        val ideaValidationError = if (idea.isBlank()) {
            isValid = false
            "Idea is required"
        } else {
            null
        }
        ideaError = ideaValidationError

        return isValid
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        TopAppBar(
            title = { Text("Create Passage") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )


        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            if (!bookName.isNullOrBlank()) {
                Text(
                    text = bookName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }


            OutlinedTextField(
                value = page,
                onValueChange = {
                    page = it
                    if (pageError != null) {
                        pageError = null
                    }
                },
                label = { Text("Page *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = pageError != null,
                supportingText = pageError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )


            OutlinedTextField(
                value = passageContent,
                onValueChange = {
                    passageContent = it
                    if (passageContentError != null) {
                        passageContentError = null
                    }
                },
                label = { Text("Passage Content *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 10,
                isError = passageContentError != null,
                supportingText = passageContentError?.let { { Text(it) } }
            )


            OutlinedTextField(
                value = userComment,
                onValueChange = {
                    userComment = it
                    if (userCommentError != null) {
                        userCommentError = null
                    }
                },
                label = { Text("User Comment *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 5,
                isError = userCommentError != null,
                supportingText = userCommentError?.let { { Text(it) } }
            )


            OutlinedTextField(
                value = idea,
                onValueChange = {
                    idea = it
                    if (ideaError != null) ideaError = null
                },
                label = { Text("Idea *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 5,
                isError = ideaError != null,
                supportingText = ideaError?.let { { Text(it) } }
            )


            OutlinedTextField(
                value = bookChapter,
                onValueChange = {
                    bookChapter = it
                    if (bookChapterError != null) {
                        bookChapterError = null
                    }
                },
                label = { Text("Book Chapter *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = bookChapterError != null,
                supportingText = bookChapterError?.let { { Text(it) } }
            )


            OutlinedTextField(
                value = tags,
                onValueChange = { tags = it },
                label = { Text("Tags (comma-separated)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("tag1, tag2, tag3") }
            )

            Spacer(modifier = Modifier.height(16.dp))


            if (pageError != null || bookChapterError != null || userCommentError != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = "Please fill in all required fields",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))


            Button(
                onClick = {


                    val isValid = validateForm()


                    if (isValid) {
                        val formData = CreatePassageFormData(
                            page = page.toIntOrNull()!!,
                            passageContent = passageContent,
                            userComment = userComment,
                            idea = idea,
                            bookChapter = bookChapter,
                            tags = tags.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                .ifEmpty { emptyList() }
                        )
                        try {
                            onSubmit(formData)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    } else {
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Create Passage",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

data class CreatePassageFormData(
    val page: Int? = null,
    val passageContent: String,
    val userComment: String? = null,
    val idea: String,
    val bookChapter: String? = null,
    val tags: List<String> = emptyList()
)

