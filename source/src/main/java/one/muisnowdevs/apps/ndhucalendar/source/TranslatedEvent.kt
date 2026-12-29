package one.muisnowdevs.apps.ndhucalendar.source

import uniffi.ndhucal.Event

/** An event from the Chinese page, the only one its category can be read from. */
data class TranslatedEvent(val event: Event, val englishTitle: String)

/**
 * Pairs both pages by position, as they list the same events in the same order. If their dates
 * disagree the pages have drifted apart, and every event keeps its Chinese title.
 */
internal fun translate(chinese: List<Event>, english: List<Event>): List<TranslatedEvent> {
    val isAligned = chinese.map { it.start to it.end } == english.map { it.start to it.end }
    val titles = if (isAligned) english else chinese
    return chinese.zip(titles) { event, translation -> TranslatedEvent(event, translation.title) }
}
