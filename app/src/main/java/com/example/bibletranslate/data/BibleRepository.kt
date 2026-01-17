
package com.example.bibletranslate.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class BibleRepository(private val context: Context) {

    fun getVerses(): List<Verse> {
        val json = context.assets.open("sblgnt_web_john.json").bufferedReader().use { it.readText() }
        val verseListType = object : TypeToken<List<Verse>>() {}.type
        val verses: List<Verse> = Gson().fromJson(json, verseListType)

        return verses.map { verse ->
            val words = verse.greekText.split(" ").map {
                GreekWord(it, null)
            }
            verse.copy(greekWords = words)
        }
    }
}
