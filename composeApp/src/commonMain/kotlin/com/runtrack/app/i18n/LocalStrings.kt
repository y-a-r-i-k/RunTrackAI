package com.runtrack.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.runtrack.i18n.Language

/** when без else: язык без перевода не скомпилируется. */
internal fun stringsFor(language: Language): Strings = when (language) {
    Language.ENGLISH -> EnglishStrings
    Language.RUSSIAN -> RussianStrings
    Language.SPANISH -> SpanishStrings
    Language.PORTUGUESE -> PortugueseStrings
    Language.FRENCH -> FrenchStrings
    Language.GERMAN -> GermanStrings
    Language.ITALIAN -> ItalianStrings
    Language.POLISH -> PolishStrings
    Language.UKRAINIAN -> UkrainianStrings
    Language.TURKISH -> TurkishStrings
    Language.DUTCH -> DutchStrings
    Language.INDONESIAN -> IndonesianStrings
}

/**
 * CompositionLocal это значение, доступное всем экранам ниже без передачи параметром.
 * Когда язык меняется, Compose сам перерисовывает экраны, которые его читали.
 */
internal val LocalStrings = staticCompositionLocalOf { stringsFor(Language.DEFAULT) }

/** Слова на выбранном языке: `Text(strings.save)`. */
internal val strings: Strings
    @Composable @ReadOnlyComposable get() = LocalStrings.current
