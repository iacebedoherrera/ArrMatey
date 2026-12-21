//
//  CalendarDaySection.swift
//  iosApp
//
//  Created by Owen LeJeune on 2026-02-09.
//

import Shared
import SwiftUI

struct CalendarDaySection: View {
    let date: LocalDate
    let items: [CalendarItem]
    let isToday: Bool
    let instances: [Instance]
    var useFullColorCards: Bool = false
    let onItemClick: (CalendarItem, Int64?) -> Void
    
    private var totalItems: Int {
        items.count(where: { !($0 is EpisodeGroup) })
    }
    
    private var dateString: String {
        let dayOfWeek: String
        switch date.dayOfWeek.name.uppercased() {
        case "MONDAY": dayOfWeek = MR.strings().weekday_monday.localized()
        case "TUESDAY": dayOfWeek = MR.strings().weekday_tuesday.localized()
        case "WEDNESDAY": dayOfWeek = MR.strings().weekday_wednesday.localized()
        case "THURSDAY": dayOfWeek = MR.strings().weekday_thursday.localized()
        case "FRIDAY": dayOfWeek = MR.strings().weekday_friday.localized()
        case "SATURDAY": dayOfWeek = MR.strings().weekday_saturday.localized()
        default: dayOfWeek = MR.strings().weekday_sunday.localized()
        }
        return isToday ? MR.strings().today.localized() : dayOfWeek
    }
    
    private var dateDetailString: String {
        let monthName: String
        switch date.month.name.uppercased() {
        case "JANUARY": monthName = MR.strings().month_january.localized()
        case "FEBRUARY": monthName = MR.strings().month_february.localized()
        case "MARCH": monthName = MR.strings().month_march.localized()
        case "APRIL": monthName = MR.strings().month_april.localized()
        case "MAY": monthName = MR.strings().month_may.localized()
        case "JUNE": monthName = MR.strings().month_june.localized()
        case "JULY": monthName = MR.strings().month_july.localized()
        case "AUGUST": monthName = MR.strings().month_august.localized()
        case "SEPTEMBER": monthName = MR.strings().month_september.localized()
        case "OCTOBER": monthName = MR.strings().month_october.localized()
        case "NOVEMBER": monthName = MR.strings().month_november.localized()
        default: monthName = MR.strings().month_december.localized()
        }
        return MR.strings().calendar_date_format.formatted(args: [monthName, date.day, date.year])
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                VStack(alignment: .leading, spacing: 4) {
                    Text(dateString)
                        .font(isToday ? .title2.bold() : .title2)
                        .foregroundColor(isToday ? .themePrimary : .primary)
                    
                    Text(dateDetailString)
                        .font(.subheadline)
                        .foregroundColor(.secondary)
                }
                
                Spacer()
                
                if totalItems > 0 {
                    Text("\(totalItems)")
                        .font(.caption.bold())
                        .foregroundColor(.white)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 6)
                        .background(.themePrimary)
                        .clipShape(Capsule())
                }
            }
            
            ForEach(items, id: \.calendarId) { item in
                let onNavigate: (Int64?) -> Void = { instanceId in
                    onItemClick(item, instanceId)
                }

                switch item {
                case let movie as ArrMovie:
                    MovieCalendarItem(
                        movie: movie,
                        date: date,
                        instances: instances,
                        useFullColorCards: useFullColorCards,
                        onNavigate: onNavigate
                    )
                case let epGroup as EpisodeGroup:
                    EpisodeCalendarItem(
                        episode: epGroup.first,
                        additional: epGroup.additional,
                        instances: instances,
                        useFullColorCards: useFullColorCards,
                        onNavigate: onNavigate
                    )
                case let episode as Episode:
                    EpisodeCalendarItem(
                        episode: episode,
                        additional: [],
                        instances: instances,
                        useFullColorCards: useFullColorCards,
                        onNavigate: onNavigate
                    )
                case let album as ArrAlbum:
                    AlbumCalendarItem(
                        album: album,
                        instances: instances,
                        useFullColorCards: useFullColorCards,
                        onNavigate: onNavigate
                    )
                case let book as Book:
                    BookCalendarItem(
                        book: book,
                        instances: instances,
                        useFullColorCards: useFullColorCards,
                        onNavigate: onNavigate
                    )
                case let audiobook as Audiobook:
                    AudiobookCalendarItem(
                        audiobook: audiobook,
                        instances: instances,
                        useFullColorCards: useFullColorCards,
                        onNavigate: onNavigate
                    )
                default: EmptyView()
                }
            }
        }
    }
}
