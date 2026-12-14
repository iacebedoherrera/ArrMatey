# Design

## Context

See `proposal.md` for motivation and `specs/app-language/spec.md` for the behavior contract. The project already uses KMP with `shared`, Compose Android and SwiftUI iOS. `shared/src/commonMain/moko-resources/base` contains the English baseline (1,341 string entries and 44 plural quantity entries); no `en` or `es` catalog directory exists yet. The moko-resources plugin is version 0.27.1, with `iosBaseLocalizationRegion` set to `en`. Common `PreferencesStore` already persists global settings through DataStore. Android's `MainActivity` currently extends `ComponentActivity`, and the iOS app resolves many strings with MOKO's `.localized()`.

MOKO documents runtime selection through `StringDesc.LocaleType.Custom("<language>")` and `StringDesc.LocaleType.System`. Its iOS guidance requires complete localized catalogs because a missing key in a partial catalog can be displayed as a key; AM-05 therefore adds no partial Spanish catalog. The Android app language APIs can recreate the Activity and their backward-compatible picker path expects `AppCompatActivity`, which is not the current activity base. References: [moko-resources](https://github.com/icerockdev/moko-resources) and [Android per-app language preferences](https://developer.android.com/guide/topics/resources/app-languages).

## Goals / Non-Goals

**Goals:**

- Persist one shared app-language choice and apply it to resource resolution on Android and iOS.
- Preserve the English baseline, support the system default, and prepare Español (España) for the full catalog in AM-06.
- Make language changes visible without clearing current navigation or form state.
- Keep app UI language independent from metadata language, service language profiles and content region.
- Establish catalog checks for resource keys, placeholders and plural forms.

**Non-Goals:**

- Translate the full UI; AM-06 owns that work.
- Change languages sent to Seerr/TMDB, service settings, or provider requests.
- Localize dynamic titles, synopses, service-provided labels or downloaded media names.
- Add another localization library or migrate the Android Activity solely to use AndroidX locale APIs.

## Decisions

1. **Use a shared `AppLanguage` preference.** Store `System`, `SpanishEs` and `English` in the existing common DataStore-backed `PreferencesStore`. A missing or invalid value resolves to `System`, preserving existing installs. Keep the saved code canonical (`system`, `es-ES`, `en`) and map it at the resource boundary (`System` → system locale, `es-ES` → MOKO `es`, `en` → MOKO `en`). Do not reuse metadata-language or region fields.

2. **Use MOKO runtime localization as the KMP mechanism.** A single shared coordinator maps the preference to `StringDesc.LocaleType.System` or `Custom`. It applies the stored value before localized screens render and reapplies it on preference changes. Android Compose and the iOS `PreferencesViewModel` must observe the choice so the visible tree resolves its strings again while retaining navigation and form state. This keeps both platforms on the resource path already used by the app. A native Android picker was considered, but its compatibility route requires `AppCompatActivity`; the current `MainActivity` is a `ComponentActivity` and MOKO already exposes a common runtime selector.

3. **Keep the current English catalog as the source for explicit English.** Map English to the existing `base` catalog, using the configured English base localization, rather than copying all 1,341 strings into a duplicate `en` file. Add a regression check that explicit English resolves the baseline even when the device language is Spanish. If the current MOKO runtime does not resolve `Custom("en")` to the base on either platform, adapt the platform bridge without duplicating resource content.

4. **Do not ship an incomplete Spanish catalog.** AM-05 exposes and persists Español (España), mapping its language tag to the MOKO `es` locale. Until AM-06 supplies the full Spanish catalog, missing localization uses the existing English baseline. Add parity validation for every catalog included later: keys, format placeholders and plural quantities must be complete before that catalog is shipped. Add the supported locale to platform metadata with the complete catalog in AM-06, following MOKO's iOS bundle-localization requirements.

5. **Put the selector in existing language settings.** Add the three choices to the existing Android `UiSettingsScreen` and iOS `UiSettingsView`, and add their labels to the English baseline resources. Keep all other English resources unchanged. The selector controls display resources only.

## Risks / Trade-offs

- [Risk] MOKO's English custom locale may not resolve the current `base` resources identically on Android and iOS → test both platform bridges before relying on the mapping; preserve the current catalog as the fallback.
- [Risk] Runtime language is global to MOKO and an asynchronous DataStore read could briefly render the wrong language → apply it before displaying the main localized tree and propagate updates through the root state on both platforms.
- [Risk] A future partial Spanish catalog can expose missing keys on iOS → do not add it in AM-05; require key/placeholder/plural parity before AM-06 ships it.
- [Risk] Product language could accidentally affect API metadata queries → keep the new preference separate from provider request construction and test that changing it leaves metadata language and region intact.

## Migration Plan

No persisted data migration is needed. Add a new optional preference key; missing or invalid values default to `System`, and all existing keys and saved settings remain untouched. Rollback consists of removing the selector and new key/adapter; the English base catalog remains the active fallback.

## Open Questions

Ninguna. La traducción completa del catálogo español está asignada a AM-06.
