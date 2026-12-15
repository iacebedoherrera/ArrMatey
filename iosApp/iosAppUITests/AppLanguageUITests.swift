import XCTest

final class AppLanguageUITests: XCTestCase {
    private enum Language: String {
        case system = "System default"
        case spanish = "Español (España)"
        case english = "English"
    }

    override func setUpWithError() throws {
        continueAfterFailure = false
    }

    @MainActor
    func testLanguageChangesKeepNavigationAndFormValue() throws {
        let app = launchWithSpanishSystemLanguage()
        let picker = openInterfaceSettings(in: app)
        select(.system, using: picker, in: app)

        let startWeekOnMonday = app.switches["start-week-on-monday"]
        XCTAssertTrue(startWeekOnMonday.waitForExistence(timeout: 10))
        let initialValue = try XCTUnwrap(startWeekOnMonday.value as? String)
        let changedValue = initialValue == "0" ? "1" : "0"
        startWeekOnMonday.tap()
        assertValue(changedValue, of: startWeekOnMonday)

        let interfaceNavigationBar = app.navigationBars["User Interface"]
        for language in [Language.english, .spanish, .system] {
            select(language, using: picker, in: app)
            // Changing the binding dismisses the Picker and SwiftUI updates the
            // accessibility snapshot asynchronously. Wait for the settings route
            // to return before asserting that navigation was preserved.
            XCTAssertTrue(interfaceNavigationBar.waitForExistence(timeout: 10))
            assertValue(changedValue, of: startWeekOnMonday)
        }

        startWeekOnMonday.tap()
        assertValue(initialValue, of: startWeekOnMonday)
        interfaceNavigationBar.buttons.firstMatch.tap()
        XCTAssertTrue(app.navigationBars["Settings"].waitForExistence(timeout: 10))
    }

    @MainActor
    func testSpanishSelectionWithSpanishSystemLanguageSurvivesRelaunch() {
        let app = launchWithSpanishSystemLanguage()
        let picker = openInterfaceSettings(in: app)
        select(.english, using: picker, in: app)
        select(.spanish, using: picker, in: app)
        XCTAssertTrue(app.navigationBars["User Interface"].exists)

        app.terminate()
        app.launch()

        let relaunchedPicker = openInterfaceSettings(in: app)
        assertValue(Language.spanish.rawValue, of: relaunchedPicker)
        XCTAssertTrue(app.navigationBars["User Interface"].exists)
        select(.system, using: relaunchedPicker, in: app)
    }

    @MainActor
    private func launchWithSpanishSystemLanguage() -> XCUIApplication {
        let app = XCUIApplication()
        app.launchArguments += ["-AppleLanguages", "(es-ES)", "-AppleLocale", "es_ES"]
        app.launch()
        return app
    }

    @MainActor
    private func openInterfaceSettings(in app: XCUIApplication) -> XCUIElement {
        let drawer = app.buttons["open-app-drawer"]
        let entry = app.buttons.matching(
            NSPredicate(format: "identifier == %@ OR label == %@", "open-app-drawer", "Skip")
        ).firstMatch
        XCTAssertTrue(entry.waitForExistence(timeout: 20))
        if entry.label == "Skip" {
            entry.tap()
        }

        XCTAssertTrue(drawer.waitForExistence(timeout: 15))
        drawer.tap()
        let settings = app.buttons["open-app-settings"]
        XCTAssertTrue(settings.waitForExistence(timeout: 10))
        settings.tap()
        let interfaceSettings = app.descendants(matching: .any).matching(identifier: "open-interface-settings").firstMatch
        XCTAssertTrue(interfaceSettings.waitForExistence(timeout: 10))
        interfaceSettings.tap()

        let picker = app.descendants(matching: .any).matching(identifier: "app-language-picker").firstMatch
        XCTAssertTrue(picker.waitForExistence(timeout: 10))
        return picker
    }

    @MainActor
    private func select(_ language: Language, using picker: XCUIElement, in app: XCUIApplication) {
        if picker.value as? String != language.rawValue {
            picker.tap()
            let option = app.buttons[language.rawValue]
            XCTAssertTrue(option.waitForExistence(timeout: 10))
            option.tap()
        }
        assertValue(language.rawValue, of: picker)
    }

    @MainActor
    private func assertValue(
        _ value: String,
        of element: XCUIElement,
        file: StaticString = #filePath,
        line: UInt = #line
    ) {
        let expectation = XCTNSPredicateExpectation(
            predicate: NSPredicate(format: "exists == true AND value == %@", value),
            object: element
        )
        XCTAssertEqual(XCTWaiter.wait(for: [expectation], timeout: 10), .completed, file: file, line: line)
    }
}
