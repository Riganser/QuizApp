package com.example.quizapp

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// Одне питання: текст питання, текст відповіді (обидва зі strings.xml) і чи правда це
class Question(val textId: Int, val answerId: Int, val isTrue: Boolean)

class MainActivity : AppCompatActivity() {

    // Пункт 8: база з 10 питань
    private val bank = listOf(
        Question(R.string.q1, R.string.a1, true),
        Question(R.string.q2, R.string.a2, false),
        Question(R.string.q3, R.string.a3, true),
        Question(R.string.q4, R.string.a4, false),
        Question(R.string.q5, R.string.a5, true),
        Question(R.string.q6, R.string.a6, false),
        Question(R.string.q7, R.string.a7, true),
        Question(R.string.q8, R.string.a8, false),
        Question(R.string.q9, R.string.a9, true),
        Question(R.string.q10, R.string.a10, false)
    )
    private val quizSize = 5                    // скільки питань показувати

    private var quiz = listOf<Question>()       // вибрані питання
    private var answered = BooleanArray(0)      // на які вже відповіли
    private var index = 0                       // номер поточного питання
    private var score = 0                       // бали
    private var finished = false                // чи показано результат

    private lateinit var questionText: TextView
    private lateinit var scoreText: TextView
    private lateinit var yesButton: ImageButton
    private lateinit var noButton: ImageButton
    private lateinit var prevButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        questionText = findViewById(R.id.question_text)
        scoreText = findViewById(R.id.score_text)
        yesButton = findViewById(R.id.yes_button)
        noButton = findViewById(R.id.no_button)
        prevButton = findViewById(R.id.prev_button)
        val nextButton: ImageButton = findViewById(R.id.next_button)

        yesButton.setOnClickListener { checkAnswer(true) }
        noButton.setOnClickListener { checkAnswer(false) }
        prevButton.setOnClickListener { move(-1) }
        nextButton.setOnClickListener { if (finished) startQuiz() else move(1) }

        startQuiz()
    }

    // Пункт 8: перемішати базу і взяти лише 5 питань
    private fun startQuiz() {
        quiz = bank.shuffled().take(quizSize)
        answered = BooleanArray(quiz.size)
        index = 0
        score = 0
        finished = false
        prevButton.isEnabled = true
        showQuestion()
    }

    private fun showQuestion() {
        questionText.setTextColor(Color.BLACK)
        questionText.setText(quiz[index].textId)
        setAnswerButtons(true)
        showScore()
    }

    private fun checkAnswer(userAnswer: Boolean) {
        val question = quiz[index]
        val correct = userAnswer == question.isTrue
        answered[index] = true
        if (correct) score++                    // пункт 7: підрахунок балів

        // Пункт 3: замість питання показуємо відповідь, зелену або червону
        questionText.setText(question.answerId)
        questionText.setTextColor(Color.parseColor(if (correct) "#2E7D32" else "#C62828"))
        setAnswerButtons(false)
        showScore()

        // Пункт 2: спливаюче повідомлення вгорі екрана
        val message = if (correct) R.string.correct else R.string.incorrect
        val toast = Toast.makeText(this, message, Toast.LENGTH_SHORT)
        toast.setGravity(Gravity.TOP, 0, 150)
        toast.show()
    }

    // Пункт 7: гортання пропускає питання, на які вже є відповідь
    private fun move(step: Int) {
        if (answered.all { it }) {
            showResult()
            return
        }
        do {
            index = (index + step + quiz.size) % quiz.size
        } while (answered[index])
        showQuestion()
    }

    private fun showResult() {
        finished = true
        prevButton.isEnabled = false
        questionText.setTextColor(Color.BLACK)
        questionText.text = getString(R.string.result, score, quiz.size)
    }

    private fun showScore() {
        scoreText.text = getString(R.string.score, score, answered.count { it }, quiz.size)
    }

    private fun setAnswerButtons(enabled: Boolean) {
        yesButton.isEnabled = enabled
        noButton.isEnabled = enabled
    }
}
