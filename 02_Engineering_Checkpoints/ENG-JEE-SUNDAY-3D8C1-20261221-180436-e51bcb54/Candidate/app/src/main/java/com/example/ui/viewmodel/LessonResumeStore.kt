package com.example.ui.viewmodel

import android.content.Context
import java.security.MessageDigest

/** Only a local resume pointer, never a content entitlement or mastery record. */
internal class LessonResumeStore(context: Context) {
    private val prefs = context.getSharedPreferences("prepvia_lesson_resume_v1", Context.MODE_PRIVATE)

    private fun key(learner: String, exam: String): String? {
        if (learner.isBlank() || exam !in setOf("NEET", "JEE_MAIN", "JEE_ADVANCED")) return null
        val digest = MessageDigest.getInstance("SHA-256").digest(learner.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it.toInt() and 255) } + ":" + exam
    }

    fun read(learner: String, exam: String): String? = key(learner, exam)?.let { prefs.getString(it, null) }

    fun save(learner: String, exam: String, topic: String) {
        val k = key(learner, exam) ?: return
        if (topic.isNotBlank() && prefs.getString(k, null) != topic) prefs.edit().putString(k, topic).apply()
    }
}
