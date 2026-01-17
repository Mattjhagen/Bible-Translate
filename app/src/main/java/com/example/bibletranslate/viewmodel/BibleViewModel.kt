
package com.example.bibletranslate.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import com.example.bibletranslate.data.BibleRepository
import com.example.bibletranslate.data.Note
import com.example.bibletranslate.data.Verse

class BibleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BibleRepository(application)

    val verses: List<Verse> = repository.getVerses()
    val notes = mutableStateMapOf<String, Note>()

    fun addNote(verseReference: String, content: String) {
        notes[verseReference] = Note(verseReference, content)
    }
}
