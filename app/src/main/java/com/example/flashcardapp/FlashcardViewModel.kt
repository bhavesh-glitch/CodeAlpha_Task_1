package com.example.flashcardapp

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class FlashcardViewModel : ViewModel() {

    private val _flashcards = mutableStateListOf(
        Flashcard(question = "What is the capital of France?", answer = "Paris"),
        Flashcard(question = "What is 2 + 2?", answer = "4"),
        Flashcard(question = "Who wrote 'Romeo and Juliet'?", answer = "William Shakespeare"),
        Flashcard(question = "What planet is known as the Red Planet?", answer = "Mars"),
        Flashcard(question = "What is the chemical symbol for water?", answer = "H₂O")
    )
    val flashcards: List<Flashcard> get() = _flashcards

    var currentIndex = mutableStateOf(0)
        private set

    var isAnswerVisible = mutableStateOf(false)
        private set

    val currentCard: Flashcard?
        get() = _flashcards.getOrNull(currentIndex.value)

    val totalCards: Int get() = _flashcards.size

    fun showAnswer() {
        isAnswerVisible.value = true
    }

    fun nextCard() {
        if (currentIndex.value < _flashcards.lastIndex) {
            currentIndex.value++
            isAnswerVisible.value = false
        }
    }

    fun previousCard() {
        if (currentIndex.value > 0) {
            currentIndex.value--
            isAnswerVisible.value = false
        }
    }

    fun addFlashcard(question: String, answer: String) {
        _flashcards.add(Flashcard(question = question.trim(), answer = answer.trim()))
        currentIndex.value = _flashcards.lastIndex
        isAnswerVisible.value = false
    }

    fun updateFlashcard(id: String, question: String, answer: String) {
        val index = _flashcards.indexOfFirst { it.id == id }
        if (index != -1) {
            _flashcards[index] = _flashcards[index].copy(
                question = question.trim(),
                answer = answer.trim()
            )
        }
        isAnswerVisible.value = false
    }

    fun deleteFlashcard(id: String) {
        val index = _flashcards.indexOfFirst { it.id == id }
        if (index != -1) {
            _flashcards.removeAt(index)
            if (_flashcards.isNotEmpty()) {
                currentIndex.value = currentIndex.value.coerceAtMost(_flashcards.lastIndex)
            } else {
                currentIndex.value = 0
            }
            isAnswerVisible.value = false
        }
    }
}
