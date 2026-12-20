package org.wastingnotime.catcare

internal enum class StorybookMoment {
    WELCOME, TODAY, CATS, NOTES, HISTORY, FEEDING, HYGIENE, MEASUREMENT, MEDICATION, CARE, OBSERVATION, COMPLETION;

    companion object {
        fun forRecord(type: String): StorybookMoment? = when (type) {
            "feeding" -> FEEDING
            "hygiene" -> HYGIENE
            "measurement" -> MEASUREMENT
            "medication" -> MEDICATION
            "care" -> CARE
            "observation" -> OBSERVATION
            else -> null
        }

        fun forTab(route: String): StorybookMoment? = when (route) {
            "cats" -> CATS
            "notes" -> NOTES
            "history" -> HISTORY
            else -> null
        }
    }
}
