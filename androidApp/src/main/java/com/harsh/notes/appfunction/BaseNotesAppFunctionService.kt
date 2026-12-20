package com.harsh.notes.appfunction

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import com.notes.shared.db.NotesDatabaseDelegate
import com.notes.shared.repository.NotesRepository
import com.notes.shared.repository.NotesRepositoryImpl
import com.notes.shared.ui.uientity.NoteEntity
import com.notes.shared.utils.DateFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

@RequiresApi(Build.VERSION_CODES.BAKLAVA)
@AppFunctionServiceEntryPoint(
    serviceName = "NotesAppFunctionService",              // KSP generates this class
    appFunctionXmlFileName = "notes_app_function_service", // no .xml extension here
)
abstract class BaseNotesAppFunctionService : AppFunctionService() {

    private val notesRepo by lazy<NotesRepository> {
        NotesRepositoryImpl.getNotesRepo()
    }

    /**
     * Creates a new note in the user's notes app.
     *
     * Use this when the user asks to write down, save, or remember something.
     *
     * @param createNoteParams The title and content of the note. At least one
     *   of them is required.
     * @return The created note, including its ID.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun createNote(
        createNoteParams: CreateNoteParams,
    ): NoteAppFunction = withContext(Dispatchers.IO) {
        val title = createNoteParams.title?.trim().orEmpty()
        val content = createNoteParams.content?.trim().orEmpty()

        if (title.isEmpty() && content.isEmpty()) {
            throw AppFunctionInvalidArgumentException(
                "A note needs a title, content, or both."
            )
        }

        openDatabase()
        val currentDateTime = DateFormatter.currentDateTime()
        val noteEntity = NoteEntity(
            body = content,
            createdDate = currentDateTime,
            updatedDate = currentDateTime,
            state = NoteEntity.SAVED,
            isSecureNote = false
        )

        notesRepo.insertNote(
            noteEntity
        )
        return@withContext noteEntity.toNoteAppFunction()
    }

    /**
     * Searches the user's notes by keyword in the title or content.
     *
     * @param query The words to search for, for example "shopping list".
     * @return Notes that match the query, newest first.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun searchNotes(
        query: String,
    ): List<NoteAppFunction> = withContext(Dispatchers.IO) {
        if (query.isBlank()) {
            throw AppFunctionInvalidArgumentException("Search query must not be empty.")
        }

        openDatabase()
        val results = notesRepo.fetchAllNotes(NoteEntity.SAVED).firstOrNull()
            ?.filter { it.body?.contains(query, ignoreCase = true) == true }
            .orEmpty()

        if (results.isEmpty()) {
            throw AppFunctionElementNotFoundException("No notes found matching \"$query\".")
        }
        results.map { it.toNoteAppFunction() }
    }

    private suspend fun openDatabase(){   // todo find alternative
        NotesDatabaseDelegate.tryToOpenDatabase()
    }
}