package com.example.flashcardapp

import java.util.UUID

data class Flashcard(
    val id: String = UUID.randomUUID().toString(),
    val question: String,
    val answer: String
)
