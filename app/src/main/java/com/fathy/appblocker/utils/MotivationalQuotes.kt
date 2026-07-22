package com.fathy.appblocker.utils

object MotivationalQuotes {
    private val quotes = listOf(
        "Don't trade your future for a few minutes of distraction.",
        "Success is built on what you do when you don't feel like it.",
        "Your future self will thank you for the work you do today.",
        "Focus is the bridge between goals and accomplishment.",
        "Is this app really worth your goals?",
        "One hour of deep work is worth five hours of distraction.",
        "Discipline is choosing between what you want now and what you want most.",
        "The best time to start was yesterday. The second best time is now.",
        "Stop scrolling. Start growing.",
        "Distraction is the enemy of greatness."
    )

    fun getRandomQuote(): String = quotes.random()
}
