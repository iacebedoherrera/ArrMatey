//
//  iosAppTests.swift
//  iosAppTests
//
//  Created by Owen LeJeune on 2026-08-25.
//

import Foundation
import Observation
import SwiftUI
import Testing
import Shared
@testable import ArrMatey

struct iosAppTests {

    @Test func testInfoItem() async throws {
        let item = InfoItem(label: "Version", value: "1.0.0")
        #expect(item.label == "Version")
        #expect(item.value == "1.0.0")
        #expect(item.id == "Version-1.0.0")
    }

    @Test func testLocalDateComparison() async throws {
        let date1 = LocalDate(year: 2024, month: 1, day: 1)
        let date2 = LocalDate(year: 2024, month: 1, day: 1)
        let date3 = LocalDate(year: 2024, month: 1, day: 2)
        
        #expect(date1 == date2)
        #expect(date3.isOnOrAfter(date1))
        #expect(!date1.isOnOrAfter(date3))
    }

    @Test func testLocalDateToDateComponents() async throws {
        let kotlinDate = LocalDate(year: 2024, month: 8, day: 25)
        let components = kotlinDate.toDateComponents()
        
        #expect(components.year == 2024)
        #expect(components.month == 8)
        #expect(components.day == 25)
    }

    @Test func testLocalDateDaysBetween() async throws {
        let date1 = LocalDate(year: 2024, month: 1, day: 1)
        let date2 = LocalDate(year: 2024, month: 1, day: 10)
        
        #expect(date1.daysBetween(date2) == 9)
        #expect(date2.daysBetween(date1) == -9)
    }

    @Test func testAppLanguageKeepsBasePlaceholdersAndPluralResources() async throws {
        defer {
            AppLanguageLocalization.shared.apply(language: .system)
            AppLocalizationState.shared.didApply(language: .system)
        }

        AppLanguageLocalization.shared.apply(language: .english)
        AppLocalizationState.shared.didApply(language: .english)
        #expect(MR.strings().app_language.localized() == "App language")
        #expect(MR.strings().version_label.formatted(args: ["1.2.3"]) == "Version 1.2.3")
        #expect(MR.plurals().episodes.localized(2) == "2 episodes")
        #expect(MR.plurals().episodes.formatted(2, [2]) == "2 episodes")
        #expect(MR.plurals().episodes.localized(Int32(2)) == "2 episodes")
        #expect(MR.plurals().episodes.formatted(Int32(2), [2]) == "2 episodes")
        #expect(MR.plurals().episodes.localized(Int64(2)) == "2 episodes")
        #expect(MR.plurals().episodes.formatted(Int64(2), [2]) == "2 episodes")

        var invalidated = false
        withObservationTracking {
            _ = MR.strings().app_language.localized()
            _ = MR.strings().version_label.formatted(args: ["1.2.3"])
            _ = MR.plurals().episodes.localized(2)
            _ = MR.plurals().episodes.formatted(2, [2])
            _ = MR.plurals().episodes.localized(Int32(2))
            _ = MR.plurals().episodes.formatted(Int32(2), [2])
            _ = MR.plurals().episodes.localized(Int64(2))
            _ = MR.plurals().episodes.formatted(Int64(2), [2])
        } onChange: {
            invalidated = true
        }

        // AM-05 exposes Spanish as a preference but intentionally ships no partial catalog.
        AppLanguageLocalization.shared.apply(language: .spanishEs)
        AppLocalizationState.shared.didApply(language: .spanishEs)
        #expect(invalidated)
        #expect(MR.strings().app_language.localized() == "App language")
        #expect(MR.plurals().episodes.localized(1) == "1 episode")
        #expect(MR.plurals().episodes.localized(2) == "2 episodes")
    }

    @Test @MainActor func testAppLanguagePickerBindingForwardsSelection() async throws {
        var storedLanguage = AppLanguage.system
        var picker = AppLanguagePicker(selection: Binding(
            get: { storedLanguage },
            set: { storedLanguage = $0 }
        ))

        #expect(picker.selection == .system)
        picker.selection = .spanishEs
        #expect(storedLanguage == .spanishEs)

        picker.selection = .english
        #expect(storedLanguage == .english)
    }

}
