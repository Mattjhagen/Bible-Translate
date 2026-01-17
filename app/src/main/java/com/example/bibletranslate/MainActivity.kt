
package com.example.bibletranslate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibletranslate.data.Footnote
import com.example.bibletranslate.data.GreekWord
import com.example.bibletranslate.data.LexiconEntry
import com.example.bibletranslate.data.Note
import com.example.bibletranslate.data.Verse
import com.example.bibletranslate.ui.theme.BibleTranslateTheme
import com.example.bibletranslate.viewmodel.BibleViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: BibleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BibleTranslateTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    BibleScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleScreen(viewModel: BibleViewModel) {
    var selectedLexiconEntry by remember { mutableStateOf<LexiconEntry?>(null) }
    var verseForNote by remember { mutableStateOf<Verse?>(null) }
    var verseForFootnotes by remember { mutableStateOf<Verse?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // English Pane
        Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
            Text("English", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
            LazyColumn {
                items(viewModel.verses) { verse ->
                    EnglishVerseItem(verse, viewModel.notes[verse.reference], onAddNoteClick = {
                        verseForNote = verse
                    }, onFootnoteClick = {
                        verseForFootnotes = verse
                    })
                    Divider()
                }
            }
        }

        Divider(thickness = 2.dp)

        // Greek Pane
        Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
            Text("Greek", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
            LazyColumn {
                items(viewModel.verses) { verse ->
                    GreekVerseItem(verse) { lexiconEntry ->
                        selectedLexiconEntry = lexiconEntry
                    }
                    Divider()
                }
            }
        }
    }

    selectedLexiconEntry?.let {
        LexiconDialog(entry = it, onDismiss = { selectedLexiconEntry = null })
    }

    verseForNote?.let {
        val note = viewModel.notes[it.reference]
        NoteTakingDialog(
            verseReference = it.reference,
            initialNote = note,
            onSave = { text ->
                viewModel.addNote(it.reference, text)
                verseForNote = null
            },
            onDismiss = { verseForNote = null }
        )
    }

    verseForFootnotes?.let {
        FootnoteDialog(footnotes = it.footnotes, onDismiss = { verseForFootnotes = null })
    }
}

@Composable
fun LexiconDialog(entry: LexiconEntry, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = entry.lemma) },
        text = {
            Column {
                Text(text = "Parsing: ${entry.parsing}")
                Text(text = "Gloss: ${entry.gloss}")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteTakingDialog(verseReference: String, initialNote: Note?, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(initialNote?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Note for $verseReference") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Your note") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(text) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun FootnoteDialog(footnotes: List<Footnote>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Footnotes") },
        text = {
            LazyColumn {
                items(footnotes) { footnote ->
                    Text("${footnote.reference}: ${footnote.text}")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun EnglishVerseItem(verse: Verse, note: Note?, onAddNoteClick: () -> Unit, onFootnoteClick: () -> Unit) {
    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${verse.reference} ${verse.englishText}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            if (verse.footnotes.isNotEmpty()) {
                TextButton(onClick = onFootnoteClick) {
                    Text(text = "Footnotes")
                }
            }
            TextButton(onClick = onAddNoteClick) {
                Text(text = if (note == null) "Add Note" else "Edit Note")
            }
        }
        note?.let {
            Text(
                text = "Note: ${it.content}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun GreekVerseItem(verse: Verse, onWordClick: (LexiconEntry) -> Unit) {
    val annotatedString = buildAnnotatedString {
        append("${verse.reference} ")
        verse.greekWords.forEachIndexed { index, word ->
            val lexiconEntry = word.lexiconEntry
            if (lexiconEntry != null) {
                pushStringAnnotation("lexicon", index.toString())
                withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                    append(word.text)
                }
                pop()
            } else {
                append(word.text)
            }
            append(" ")
        }
    }

    ClickableText(
        text = annotatedString,
        modifier = Modifier.padding(16.dp).fillMaxWidth(),
        style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onBackground),
        onClick = { offset ->
            annotatedString.getStringAnnotations("lexicon", offset, offset).firstOrNull()?.let { annotation ->
                verse.greekWords[annotation.item.toInt()].lexiconEntry?.let(onWordClick)
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    BibleTranslateTheme {
        BibleScreen(viewModel = viewModel())
    }
}
