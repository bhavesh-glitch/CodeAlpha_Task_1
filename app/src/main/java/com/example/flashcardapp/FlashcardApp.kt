package com.example.flashcardapp

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel

enum class Screen { QUIZ, MANAGE }

val PrimaryColor = Color(0xFF6C63FF)
val SecondaryColor = Color(0xFF48CAE4)
val BackgroundColor = Color(0xFFF5F5FF)
val DarkTextColor = Color(0xFF1A1A2E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardApp(viewModel: FlashcardViewModel = viewModel()) {
    var currentScreen by remember { mutableStateOf(Screen.QUIZ) }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var cardToEdit by remember { mutableStateOf<Flashcard?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<Flashcard?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "✦ FlashCards",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor),
                actions = {
                    IconButton(onClick = {
                        currentScreen = if (currentScreen == Screen.QUIZ) Screen.MANAGE else Screen.QUIZ
                    }) {
                        Icon(
                            if (currentScreen == Screen.QUIZ) Icons.AutoMirrored.Filled.List else Icons.Default.ArrowBack,
                            contentDescription = "Toggle View",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { cardToEdit = null; showAddEditDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Card", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundColor)
        ) {
            when (currentScreen) {
                Screen.QUIZ -> QuizScreen(
                    viewModel = viewModel,
                    onEditCard = { card -> cardToEdit = card; showAddEditDialog = true },
                    onDeleteCard = { card -> showDeleteConfirm = card }
                )
                Screen.MANAGE -> ManageScreen(
                    viewModel = viewModel,
                    onEditCard = { card -> cardToEdit = card; showAddEditDialog = true },
                    onDeleteCard = { card -> showDeleteConfirm = card }
                )
            }
        }
    }

    if (showAddEditDialog) {
        AddEditDialog(
            existingCard = cardToEdit,
            onDismiss = { showAddEditDialog = false; cardToEdit = null },
            onSave = { question, answer ->
                if (cardToEdit == null) viewModel.addFlashcard(question, answer)
                else viewModel.updateFlashcard(cardToEdit!!.id, question, answer)
                showAddEditDialog = false
                cardToEdit = null
            }
        )
    }

    showDeleteConfirm?.let { card ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Delete Flashcard") },
            text = { Text("Are you sure you want to delete this card?\n\n\"${card.question}\"") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteFlashcard(card.id); showDeleteConfirm = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun QuizScreen(
    viewModel: FlashcardViewModel,
    onEditCard: (Flashcard) -> Unit,
    onDeleteCard: (Flashcard) -> Unit
) {
    val card = viewModel.currentCard

    if (card == null) {
        EmptyState()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))

        Text(
            "Card ${viewModel.currentIndex.value + 1} of ${viewModel.totalCards}",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { (viewModel.currentIndex.value + 1).toFloat() / viewModel.totalCards.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = PrimaryColor,
            trackColor = PrimaryColor.copy(alpha = 0.2f)
        )

        Spacer(Modifier.height(24.dp))
        @Suppress("UnusedContentLambdaTargetStateParameter")
        AnimatedContent(
            targetState = card.id,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
            label = "card_animation"
        ) {
            FlashcardView(
                card = card,
                isAnswerVisible = viewModel.isAnswerVisible.value,
                onShowAnswer = { viewModel.showAnswer() },
                onEdit = { onEditCard(card) },
                onDelete = { onDeleteCard(card) }
            )
        }

        Spacer(Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = { viewModel.previousCard() },
                enabled = viewModel.currentIndex.value > 0,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Previous")
            }

            Spacer(Modifier.width(16.dp))

            Button(
                onClick = { viewModel.nextCard() },
                enabled = viewModel.currentIndex.value < viewModel.totalCards - 1,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                modifier = Modifier.weight(1f)
            ) {
                Text("Next")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Dot indicators
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            val dotsToShow = minOf(viewModel.totalCards, 10)
            val startIndex = if (viewModel.totalCards > 10)
                (viewModel.currentIndex.value - 4).coerceIn(0, viewModel.totalCards - 10) else 0

            repeat(dotsToShow) { i ->
                val isSelected = (startIndex + i) == viewModel.currentIndex.value
                Box(
                    modifier = Modifier
                        .padding(3.dp)
                        .size(if (isSelected) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) PrimaryColor else PrimaryColor.copy(alpha = 0.3f))
                )
            }
        }
    }
}

@Composable
fun FlashcardView(
    card: Flashcard,
    isAnswerVisible: Boolean,
    onShowAnswer: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 280.dp)
            .shadow(8.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(PrimaryColor, SecondaryColor)))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    if (!isAnswerVisible) "QUESTION" else "ANSWER",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = card.question,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = DarkTextColor,
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedContent(
                targetState = isAnswerVisible,
                transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) },
                label = "answer_animation"
            ) { visible ->
                if (visible) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(color = PrimaryColor.copy(alpha = 0.2f), thickness = 1.dp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = card.answer,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = PrimaryColor,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = onShowAnswer,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                        ) {
                            Text("Show Answer", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFE57373), modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun ManageScreen(
    viewModel: FlashcardViewModel,
    onEditCard: (Flashcard) -> Unit,
    onDeleteCard: (Flashcard) -> Unit
) {
    if (viewModel.flashcards.isEmpty()) {
        EmptyState()
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(viewModel.flashcards, key = { _, card -> card.id }) { index, card ->
            Card(
                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(PrimaryColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${index + 1}", color = PrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = card.question,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = DarkTextColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = card.answer,
                            fontSize = 13.sp,
                            color = PrimaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row {
                        IconButton(onClick = { onEditCard(card) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDeleteCard(card) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFE57373), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📚", fontSize = 64.sp)
            Spacer(Modifier.height(16.dp))
            Text("No flashcards yet!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkTextColor)
            Spacer(Modifier.height(8.dp))
            Text("Tap + to add your first flashcard", fontSize = 15.sp, color = Color.Gray)
        }
    }
}

@Composable
fun AddEditDialog(
    existingCard: Flashcard?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var question by remember { mutableStateOf(existingCard?.question ?: "") }
    var answer by remember { mutableStateOf(existingCard?.answer ?: "") }
    var questionError by remember { mutableStateOf(false) }
    var answerError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    if (existingCard == null) "Add New Flashcard" else "Edit Flashcard",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = DarkTextColor
                )

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it; questionError = false },
                    label = { Text("Question") },
                    placeholder = { Text("Enter your question...") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = questionError,
                    supportingText = if (questionError) {{ Text("Question cannot be empty") }} else null,
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it; answerError = false },
                    label = { Text("Answer") },
                    placeholder = { Text("Enter the answer...") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = answerError,
                    supportingText = if (answerError) {{ Text("Answer cannot be empty") }} else null,
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            questionError = question.isBlank()
                            answerError = answer.isBlank()
                            if (!questionError && !answerError) onSave(question, answer)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                    ) {
                        Text(if (existingCard == null) "Add Card" else "Save")
                    }
                }
            }
        }
    }
}
