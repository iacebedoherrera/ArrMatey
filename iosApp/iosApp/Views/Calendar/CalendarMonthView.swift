//
//  CalendarMonthView.swift
//  iosApp
//

import Shared
import SwiftUI

struct CalendarMonthView: View {
    let state: CalendarState
    let instances: [Instance]
    var useFullColorCards: Bool = false
    let onItemClick: (CalendarItem, Int64?) -> Void
    let onLoadMore: () -> Void

    @State private var currentMonth: Date
    @State private var selectedDate: LocalDate

    private var isCurrentMonth: Bool {
        Calendar.current.isDate(currentMonth, equalTo: Date(), toGranularity: .month)
    }

    init(
        state: CalendarState,
        instances: [Instance],
        useFullColorCards: Bool = false,
        onItemClick: @escaping (CalendarItem, Int64?) -> Void,
        onLoadMore: @escaping () -> Void
    ) {
        self.state = state
        self.instances = instances
        self.useFullColorCards = useFullColorCards
        self.onItemClick = onItemClick
        self.onLoadMore = onLoadMore
        let today = Date()
        _currentMonth = State(initialValue: today)
        _selectedDate = State(initialValue: state.today)
    }

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Button(action: previousMonth) {
                    Image(systemName: "chevron.left")
                        .font(.title3)
                }

                Spacer()

                Button(action: {
                    if !isCurrentMonth {
                        currentMonth = Date()
                    }
                }) {
                    Text(monthYearString)
                        .font(.title2)
                        .fontWeight(.semibold)
                        .foregroundColor(isCurrentMonth ? .themePrimary : .primary)
                }

                Spacer()

                Button(action: nextMonth) {
                    Image(systemName: "chevron.right")
                        .font(.title3)
                }
            }
            .padding()

            CalendarMonthGrid(currentMonth: currentMonth, selectedDate: selectedDate, onDateSelected: { date in
                selectedDate = date
            }, state: state)

            Divider().padding(.vertical, 8)

            if isDateInCurrentMonth(selectedDate) {
                ScrollView {
                    CalendarDaySection(
                        date: selectedDate,
                        items: state.items[selectedDate] ?? [],
                        isToday: selectedDate == state.today,
                        instances: instances,
                        useFullColorCards: useFullColorCards,
                        onItemClick: onItemClick
                    )
                        .padding()
                }
            } else {
                Spacer()
            }
        }
        .onChange(of: currentMonth) { _, _ in
            if isCurrentMonth {
                selectedDate = state.today
            } else {
                let components = Calendar.current.dateComponents([.year, .month], from: currentMonth)
                selectedDate = LocalDate(year: Int32(components.year ?? 2024), month: Int32(components.month ?? 1), day: 1)
            }
            checkLoadMore()
        }
        .onAppear {
            checkLoadMore()
        }
    }

    private func checkLoadMore() {
        guard let monthStart = Calendar.current.date(from: Calendar.current.dateComponents([.year, .month], from: currentMonth)),
              let monthRange = Calendar.current.range(of: .day, in: .month, for: monthStart),
              let lastDayOfMonth = Calendar.current.date(byAdding: .day, value: monthRange.count - 1, to: monthStart) else {
            return
        }

        let components = Calendar.current.dateComponents([.year, .month, .day], from: lastDayOfMonth)
        let kotlinLastDay = LocalDate(
            year: Int32(components.year ?? 2024),
            month: Int32(components.month ?? 1),
            day: Int32(components.day ?? 1)
        )

        if let lastLoadedDate = state.dates.last, kotlinLastDay.compareTo(other: lastLoadedDate) > 0 {
            onLoadMore()
        }
    }

    private var monthYearString: String {
        let components = Calendar.current.dateComponents([.month, .year], from: currentMonth)
        let monthName: String
        switch components.month ?? 1 {
        case 1: monthName = MR.strings().month_january.localized()
        case 2: monthName = MR.strings().month_february.localized()
        case 3: monthName = MR.strings().month_march.localized()
        case 4: monthName = MR.strings().month_april.localized()
        case 5: monthName = MR.strings().month_may.localized()
        case 6: monthName = MR.strings().month_june.localized()
        case 7: monthName = MR.strings().month_july.localized()
        case 8: monthName = MR.strings().month_august.localized()
        case 9: monthName = MR.strings().month_september.localized()
        case 10: monthName = MR.strings().month_october.localized()
        case 11: monthName = MR.strings().month_november.localized()
        default: monthName = MR.strings().month_december.localized()
        }
        return MR.strings().calendar_month_year_format.formatted(args: [monthName, components.year ?? 2024])
    }

    private func isDateInCurrentMonth(_ date: LocalDate) -> Bool {
        let components = Calendar.current.dateComponents([.year, .month], from: currentMonth)
        return Int(date.year) == components.year && Int(date.month.number()) == components.month
    }

    private func previousMonth() {
        if let newMonth = Calendar.current.date(byAdding: .month, value: -1, to: currentMonth) {
            currentMonth = newMonth
        }
    }

    private func nextMonth() {
        if let newMonth = Calendar.current.date(byAdding: .month, value: 1, to: currentMonth) {
            currentMonth = newMonth
        }
    }
}
