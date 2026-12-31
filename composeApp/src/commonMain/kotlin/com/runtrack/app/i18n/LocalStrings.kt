package com.runtrack.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.i18n.Language

/** when без else: язык без перевода не скомпилируется. */
internal fun stringsFor(language: Language, unit: DistanceUnit): Strings = when (language) {
    Language.ENGLISH -> EnglishStrings(unit)
    Language.RUSSIAN -> RussianStrings(unit)
    Language.SPANISH -> SpanishStrings(unit)
    Language.PORTUGUESE -> PortugueseStrings(unit)
    Language.FRENCH -> FrenchStrings(unit)
    Language.GERMAN -> GermanStrings(unit)
    Language.ITALIAN -> ItalianStrings(unit)
    Language.POLISH -> PolishStrings(unit)
    Language.UKRAINIAN -> UkrainianStrings(unit)
    Language.TURKISH -> TurkishStrings(unit)
    Language.DUTCH -> DutchStrings(unit)
    Language.INDONESIAN -> IndonesianStrings(unit)
}

/**
 * CompositionLocal это значение, доступное всем экранам ниже без передачи параметром.
 * Когда язык или единицы меняются, Compose сам перерисовывает экраны, которые его читали.
 */
internal val LocalStrings = staticCompositionLocalOf { stringsFor(Language.DEFAULT, DistanceUnit.KILOMETERS) }

/** Слова на выбранном языке: `Text(strings.save)`. */
internal val strings: Strings
    @Composable @ReadOnlyComposable get() = LocalStrings.current
