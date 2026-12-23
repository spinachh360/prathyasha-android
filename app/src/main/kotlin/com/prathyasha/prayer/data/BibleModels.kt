package com.prathyasha.prayer.data

enum class BibleTestament(val code: String) {
    OLD("OT"),
    NEW("NT");

    companion object {
        fun fromCode(code: String): BibleTestament {
            return if (code == NEW.code) NEW else OLD
        }
    }
}

data class BibleBook(
    val id: Int,
    val code: String,
    val nameMl: String,
    val nameEn: String,
    val testament: BibleTestament,
    val chapterCount: Int,
    val order: Int
)

data class BibleVerse(
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val verseLabel: String,
    val text: String
)
