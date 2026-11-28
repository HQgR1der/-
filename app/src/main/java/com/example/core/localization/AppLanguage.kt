package com.example.core.localization

import androidx.annotation.StringRes
import com.example.R

/**
 * Architectural foundation for multi-language support.
 * The default interface language is Russian; additional languages can be added
 * by expanding [AppLanguage] and supplying corresponding `values-<code >/strings.xml` resources.
 */
enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isSupportedInCurrentStage: Boolean,
) {
    RUSSIAN(code = "ru", nativeLabel = "Русский", isSupportedInCurrentStage = true),
    ENGLISH(code = "en", nativeLabel = "English", isSupportedInCurrentStage = true),
    SANSKRIT_TRANSLIT(code = "sa-Latn", nativeLabel = "Санскрит (транслит.)", isSupportedInCurrentStage = false),
}

data class TraditionLabels(
    @StringRes val nameRes: Int,
)

fun traditionLabelRes(traditionKey: String): Int = when (traditionKey) {
    "buddhism" -> R.string.tradition_buddhism
    "hinduism" -> R.string.tradition_hinduism
    else -> R.string.tradition_all
}
