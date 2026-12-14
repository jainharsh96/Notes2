package com.harsh.notes.appfunction

import androidx.appfunctions.AppFunctionSerializable
import com.notes.shared.ui.uientity.NoteEntity
import com.notes.shared.utils.DateFormatter

/** The details needed to create a new note. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class CreateNoteParams(
    /** The title of the note. Optional if content is provided. */
    val title: String?,
    /** The body text of the note. Optional if title is provided. */
    val content: String?,
)

/** A note saved in the user's notes app. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class NoteAppFunction(
    /** The unique ID of the note. */
    val id: String,
    /** The title of the note. */
    val title: String,
    /** The body text of the note. */
    val content: String,
    /** When the note was created, in user readable string formate. */
    val createdAt: String,
)


fun NoteEntity.toNoteAppFunction() = NoteAppFunction(
    id = this.id.toString(),
    title = this.firstLineData(),
    content = this.secondLineData(),
    createdAt = this.createdDate ?: "Not Present",
)