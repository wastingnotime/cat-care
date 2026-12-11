package org.wastingnotime.catcare

import android.content.Context
import android.app.LocaleManager
import android.os.Build

val Categories = listOf("Alimentação", "Higiene", "Medicação", "Veterinário", "Outro")
val RecordTypes = listOf("measurement", "feeding", "medication", "hygiene", "care", "observation")

fun careReminderPreferences(context: Context) = context.getSharedPreferences("reminders", 0)

internal fun requireCareCoat(id: String) {
    careRequire(id in setOf("orange-tabby", "brown-tabby", "gray", "black", "white", "tuxedo", "calico", "siamese"), CareIssue.COAT)
}

fun careLanguageChoice(context: Context): String =
        if (Build.VERSION.SDK_INT >= 33) {
            context
                .getSystemService(LocaleManager::class.java)
                .applicationLocales
                .toLanguageTags()
                .ifEmpty { "system" }
        } else
            context.getSharedPreferences("appearance", 0).getString("language", "system")
                ?: "system"

