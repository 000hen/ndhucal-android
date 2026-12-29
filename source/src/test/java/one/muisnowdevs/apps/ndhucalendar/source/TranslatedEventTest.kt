package one.muisnowdevs.apps.ndhucalendar.source

import org.junit.Assert.assertEquals
import org.junit.Test
import uniffi.ndhucal.CalendarDate
import uniffi.ndhucal.Category
import uniffi.ndhucal.Event
import uniffi.ndhucal.Subcategory

class TranslatedEventTest {
    private fun event(title: String, day: Int, category: Category = Category.OTHER) = Event(
        title = title,
        start = CalendarDate(2026, 12.toUInt(), day.toUInt()),
        end = CalendarDate(2026, 12.toUInt(), day.toUInt()),
        category = category,
        subcategory = Subcategory.OTHER,
        source = "校務"
    )

    @Test
    fun englishPageOnlyContributesTitles() {
        val chinese = listOf(event("行憲紀念日", 25, Category.HOLIDAY), event("期末評量", 28))
        val english = listOf(event("Constitution Day", 25), event("Final exams", 28))

        val translated = translate(chinese, english)

        assertEquals(chinese, translated.map { it.event })
        assertEquals(listOf("Constitution Day", "Final exams"), translated.map { it.englishTitle })
    }

    @Test
    fun pagesThatDisagreeKeepChineseTitles() {
        val chinese = listOf(event("行憲紀念日", 25), event("期末評量", 28))

        val missingEvent = translate(chinese, listOf(event("Final exams", 28)))
        val movedEvent = translate(chinese, listOf(event("Constitution Day", 25), event("Final exams", 29)))

        assertEquals(listOf("行憲紀念日", "期末評量"), missingEvent.map { it.englishTitle })
        assertEquals(listOf("行憲紀念日", "期末評量"), movedEvent.map { it.englishTitle })
    }
}
