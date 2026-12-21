package com.dnfapps.arrmatey.ui.calendar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dnfapps.arrmatey.arr.api.model.ArrAlbum
import com.dnfapps.arrmatey.arr.api.model.ArrMovie
import com.dnfapps.arrmatey.arr.api.model.Audiobook
import com.dnfapps.arrmatey.arr.api.model.Book
import com.dnfapps.arrmatey.arr.api.model.CalendarItem
import com.dnfapps.arrmatey.arr.api.model.Episode
import com.dnfapps.arrmatey.arr.api.model.EpisodeGroup
import com.dnfapps.arrmatey.instances.model.Instance
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.utils.mokoString
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
fun CalendarDaySection(
    date: LocalDate,
    items: List<CalendarItem>,
    instances: List<Instance>,
    useFullColorCards: Boolean = false,
    onItemClick: (CalendarItem, Long?) -> Unit,
) {
    val today =
        remember {
            Clock.System
                .now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
        }
    val isToday = date == today
    val relativeDate =
        when {
            isToday -> mokoString(MR.strings.today)
            date == today.plus(1, DateTimeUnit.DAY) -> mokoString(MR.strings.tomorrow)
            date == today.minus(1, DateTimeUnit.DAY) -> mokoString(MR.strings.yesterday)
            else -> null
        }

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text =
                    relativeDate ?: localizedWeekdayName(date.dayOfWeek.name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                    mokoString(
                        MR.strings.calendar_date_format,
                        localizedMonthName(date.month.name),
                        date.day,
                        date.year,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (items.isNotEmpty()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = items.size.toString(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }

        items.forEach { item ->
            val onNavigate: (Long?) -> Unit = { instanceId ->
                onItemClick(item, instanceId)
            }

            when (item) {
                is ArrMovie ->
                    MovieCalendarItem(
                        date = date,
                        movie = item,
                        instances = instances,
                        useFullColorCards = useFullColorCards,
                        onNavigate = onNavigate,
                    )

                is EpisodeGroup ->
                    EpisodeCalendarItem(
                        episode = item.first,
                        additional = item.additional,
                        instances = instances,
                        useFullColorCards = useFullColorCards,
                        onNavigate = onNavigate,
                    )

                is Episode ->
                    EpisodeCalendarItem(
                        episode = item,
                        instances = instances,
                        useFullColorCards = useFullColorCards,
                        onNavigate = onNavigate,
                    )

                is ArrAlbum ->
                    AlbumCalendarItem(
                        album = item,
                        instances = instances,
                        useFullColorCards = useFullColorCards,
                        onNavigate = onNavigate,
                    )

                is Book ->
                    BookCalendarItem(
                        book = item,
                        instances = instances,
                        useFullColorCards = useFullColorCards,
                        onNavigate = onNavigate,
                    )

                is Audiobook ->
                    AudiobookCalendarItem(
                        audiobook = item,
                        instances = instances,
                        useFullColorCards = useFullColorCards,
                        onNavigate = onNavigate,
                    )
            }
        }
    }
}

@Composable
private fun localizedWeekdayName(dayName: String): String =
    mokoString(
        when (dayName) {
            "MONDAY" -> MR.strings.weekday_monday
            "TUESDAY" -> MR.strings.weekday_tuesday
            "WEDNESDAY" -> MR.strings.weekday_wednesday
            "THURSDAY" -> MR.strings.weekday_thursday
            "FRIDAY" -> MR.strings.weekday_friday
            "SATURDAY" -> MR.strings.weekday_saturday
            else -> MR.strings.weekday_sunday
        },
    )

@Composable
internal fun localizedMonthName(monthName: String): String =
    mokoString(
        when (monthName) {
            "JANUARY" -> MR.strings.month_january
            "FEBRUARY" -> MR.strings.month_february
            "MARCH" -> MR.strings.month_march
            "APRIL" -> MR.strings.month_april
            "MAY" -> MR.strings.month_may
            "JUNE" -> MR.strings.month_june
            "JULY" -> MR.strings.month_july
            "AUGUST" -> MR.strings.month_august
            "SEPTEMBER" -> MR.strings.month_september
            "OCTOBER" -> MR.strings.month_october
            "NOVEMBER" -> MR.strings.month_november
            else -> MR.strings.month_december
        },
    )
