package org.fossify.messages.helpers

import android.content.Context
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import org.fossify.commons.extensions.getProperBackgroundColor
import org.fossify.messages.extensions.config

/**
 * Colors of the conversation screen for the selected chat style.
 *
 * Aire (default) follows the app's light/dark theme; Noche is always dark; Tinta is always
 * warm and light.
 */
data class ChatPalette(
    val isDark: Boolean,
    val background: Int,
    val bar: Int,
    val divider: Int,
    val sentTop: Int,
    val sentBottom: Int,
    val sentText: Int,
    val received: Int,
    val receivedText: Int,
    val meta: Int,
    val accent: Int,
    val composerStroke: Int,
    val composerFill: Int,
    val composerText: Int,
    val composerHint: Int,
    val roundButton: Int,
    val roundButtonIcon: Int,
    val sendTop: Int,
    val sendBottom: Int,
    val sendGlow: Boolean,
    val serifTitle: Boolean,
)

private fun c(hex: String) = Color.parseColor(hex)

private val AIRE_LIGHT = ChatPalette(
    isDark = false,
    background = c("#FFFFFF"), bar = c("#F7F7FA"), divider = c("#14000000"),
    sentTop = c("#4C95FF"), sentBottom = c("#1F6BF2"), sentText = Color.WHITE,
    received = c("#EEEEF3"), receivedText = c("#111114"), meta = c("#8A8A93"), accent = c("#1F6BF2"),
    composerStroke = c("#DCDCE2"), composerFill = c("#FFFFFF"), composerText = c("#111114"), composerHint = c("#9A9AA3"),
    roundButton = c("#EEEEF3"), roundButtonIcon = c("#5E5E68"),
    sendTop = c("#4C95FF"), sendBottom = c("#1F6BF2"), sendGlow = false, serifTitle = false,
)

private val AIRE_DARK = AIRE_LIGHT.copy(
    isDark = true,
    background = c("#000000"), bar = c("#121214"), divider = c("#1AFFFFFF"),
    received = c("#26262B"), receivedText = c("#F2F2F7"), meta = c("#8E8E96"), accent = c("#4C95FF"),
    composerStroke = c("#2E2E34"), composerFill = c("#121214"), composerText = c("#F2F2F7"), composerHint = c("#7C7C86"),
    roundButton = c("#26262B"), roundButtonIcon = c("#C8C8D0"),
)

private val NOCHE = ChatPalette(
    isDark = true,
    background = c("#09090D"), bar = c("#101016"), divider = c("#14FFFFFF"),
    sentTop = c("#8B6CFF"), sentBottom = c("#4B6BFF"), sentText = Color.WHITE,
    received = c("#1E1E27"), receivedText = c("#F2F2F7"), meta = c("#8E8E9C"), accent = c("#9C8BFF"),
    composerStroke = c("#2C2C38"), composerFill = c("#121219"), composerText = c("#F2F2F7"), composerHint = c("#7A7A8A"),
    roundButton = c("#1E1E27"), roundButtonIcon = c("#B8B8C6"),
    sendTop = c("#8B6CFF"), sendBottom = c("#4B6BFF"), sendGlow = true, serifTitle = false,
)

private val TINTA = ChatPalette(
    isDark = false,
    background = c("#F5F2EC"), bar = c("#F5F2EC"), divider = c("#143C2814"),
    sentTop = c("#1C1B1A"), sentBottom = c("#1C1B1A"), sentText = c("#FAF8F4"),
    received = c("#FFFFFF"), receivedText = c("#1C1B1A"), meta = c("#8C857B"), accent = c("#E8572F"),
    composerStroke = c("#E2DCD2"), composerFill = c("#FFFFFF"), composerText = c("#1C1B1A"), composerHint = c("#9C958A"),
    roundButton = c("#FFFFFF"), roundButtonIcon = c("#5B554D"),
    sendTop = c("#E8572F"), sendBottom = c("#E8572F"), sendGlow = false, serifTitle = true,
)

fun Context.chatPalette(): ChatPalette = when (config.chatStyle) {
    CHAT_STYLE_NOCHE -> NOCHE
    CHAT_STYLE_TINTA -> TINTA
    else -> if (ColorUtils.calculateLuminance(getProperBackgroundColor()) < 0.5) AIRE_DARK else AIRE_LIGHT
}
