package com.example.bibletranslate.data

data class Verse(
    val reference: String,
    val englishText: String,
    val greekText: String,
    val footnotes: List<Footnote>,
    val greekWords: List<GreekWord> = emptyList() // Will be populated in the repository
)
