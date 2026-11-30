package com.bigcash.app.data.model

import com.bigcash.core.model.AppNotificationConfig
import com.bigcash.core.model.ParsingConfig
import com.bigcash.core.model.ThemeMode

/** Which edge the checkpoint rail is threaded on. */
enum class RailSide {
    LEFT,
    RIGHT;

    companion object {
        fun fromKey(key: String?): RailSide = entries.firstOrNull { it.name.equals(key, true) } ?: LEFT
    }
}

/** Aggregated view of every configurable parameter, exposed to the whole app. */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val successTemplate: String = "",
    val failureTemplate: String = "",
    val parsing: ParsingConfig = ParsingConfig(),
    val appNotification: AppNotificationConfig = AppNotificationConfig(),
    val railSide: RailSide = RailSide.LEFT,
)
