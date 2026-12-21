//
//  Moko.swift
//  iosApp
//
//  Created by Owen LeJeune on 2026-02-06.
//

import Observation
import Shared

/// Observable revision used to invalidate SwiftUI bodies that resolve MOKO resources.
///
/// MOKO returns plain strings, so SwiftUI cannot infer that a rendered string depends on
/// `StringDesc.localeType`. Reading this state from each helper registers that dependency
/// while SwiftUI evaluates a view body, without changing the identity of the view tree.
@Observable
final class AppLocalizationState {
    static let shared = AppLocalizationState()

    private(set) var language: AppLanguage = .system
    private(set) var revision: UInt64 = 0

    func didApply(language: AppLanguage) {
        self.language = language
        revision &+= 1
    }
}

private func observeAppLocalization() {
    _ = AppLocalizationState.shared.revision
}

extension StringResource {
    func localized() -> String {
        observeAppLocalization()
        return StringDescCompanion().Resource(stringRes: self).localized()
    }

    func formatted(args: [Any]) -> String {
        observeAppLocalization()
        return StringDescCompanion().ResourceFormatted(stringRes: self, args: args).localized()
    }
}

extension PluralsResource {
    func localized(_ quantity: Int) -> String {
        observeAppLocalization()
        return StringDescCompanion().PluralFormatted(pluralsRes: self, number: Int32(quantity), args: [quantity]).localized()
    }

    func formatted(_ quantity: Int, _ args: [Any]) -> String {
        observeAppLocalization()
        return StringDescCompanion().PluralFormatted(pluralsRes: self, number: Int32(quantity), args: args).localized()
    }

    func localized(_ quantity: Int32) -> String {
        observeAppLocalization()
        return StringDescCompanion().PluralFormatted(pluralsRes: self, number: quantity, args: [quantity]).localized()
    }

    func formatted(_ quantity: Int32, _ args: [Any]) -> String {
        observeAppLocalization()
        return StringDescCompanion().PluralFormatted(pluralsRes: self, number: quantity, args: args).localized()
    }

    func localized(_ quantity: Int64) -> String {
        observeAppLocalization()
        return StringDescCompanion().PluralFormatted(pluralsRes: self, number: Int32(quantity), args: [quantity]).localized()
    }

    func formatted(_ quantity: Int64, _ args: [Any]) -> String {
        observeAppLocalization()
        return StringDescCompanion().PluralFormatted(pluralsRes: self, number: Int32(quantity), args: args).localized()
    }
}

func appDateLocale() -> Locale {
    switch AppLocalizationState.shared.language {
    case .spanishEs:
        return Locale(identifier: "es-ES")
    case .english:
        return Locale(identifier: "en")
    default:
        return Locale.current
    }
}
