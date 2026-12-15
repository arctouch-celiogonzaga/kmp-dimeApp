//
//  CategoryCharacterizationTests.swift
//  dimeTests
//
//  Pins the category rules the Android port shares: the add check, colour allocation and suggestions.
//  With DIME_EXPORT_FIXTURES set to the repository's fixtures folder, each case is also written as a JSON
//  fixture (fixtures/README.md); without it the tests only assert.
//

import CoreData
@testable import dime
import SwiftUI
import XCTest

/// Writes characterization fixtures for the Kotlin port when DIME_EXPORT_FIXTURES is set.
enum FixtureExporter {
    static func write(area: String, file: String, description: String, context: [String: Any] = [:],
                      input: Any, expected: Any) throws {
        guard let root = ProcessInfo.processInfo.environment["DIME_EXPORT_FIXTURES"], !root.isEmpty else {
            return
        }
        let folder = URL(fileURLWithPath: root).appendingPathComponent(area)
        try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
        let fixture: [String: Any] = [
            "description": description,
            "context": context,
            "input": input,
            "expected": expected
        ]
        var data = try JSONSerialization.data(withJSONObject: fixture, options: [.prettyPrinted, .sortedKeys, .withoutEscapingSlashes])
        data.append(contentsOf: [0x0A])
        try data.write(to: folder.appendingPathComponent("\(file).json"))
    }
}

final class CategoryCharacterizationTests: XCTestCase {
    private let dataController = DataController.shared

    private func existingCategories() -> [[String: Any]] {
        (dataController.getAllCategories(income: false) + dataController.getAllCategories(income: true)).map {
            ["name": $0.wrappedName, "emoji": $0.wrappedEmoji, "income": $0.income, "order": $0.order]
        }
    }

    private func errorName(_ error: CategoryError) -> String {
        switch error {
        case .none: return "none"
        case .incomplete: return "incomplete"
        case .missingEmoji: return "missingEmoji"
        case .missingName: return "missingName"
        case .duplicate: return "duplicate"
        case .duplicateEmoji: return "duplicateEmoji"
        case .duplicateName: return "duplicateName"
        }
    }

    func testAddCheckRejectsIncompleteAndDuplicateCategoriesAndOrdersNewOnesLast() throws {
        let expense = try XCTUnwrap(dataController.getAllCategories(income: false).first)
        let income = try XCTUnwrap(dataController.getAllCategories(income: true).first)
        let existing = existingCategories()

        // Case-insensitive names (owner decision 3) differ from iOS on purpose, so they are not exported.
        let cases: [(file: String, description: String, name: String, emoji: String, income: Bool, error: CategoryError)] = [
            ("add-incomplete", "Neither a name nor an emoji is incomplete", "", "", false, .incomplete),
            ("add-blank-name", "A name of only spaces is a missing name", "   ", "🧾", false, .missingName),
            ("add-missing-emoji", "A name without an emoji is a missing emoji", "Coffee", "", false, .missingEmoji),
            ("add-duplicate", "An existing name and emoji of the same kind is a duplicate", expense.wrappedName, expense.wrappedEmoji, false, .duplicate),
            ("add-duplicate-emoji", "An existing emoji of the same kind is a duplicate emoji", "Snacks", expense.wrappedEmoji, false, .duplicateEmoji),
            ("add-duplicate-name", "An existing name of the same kind is a duplicate name", expense.wrappedName, "🧾", false, .duplicateName),
            ("add-new-expense", "A new expense category goes after the last expense category", "Coffee", "☕️", false, .none),
            ("add-other-kind", "An expense category's name and emoji are free for an income category", expense.wrappedName, expense.wrappedEmoji, true, .none),
            ("add-duplicate-income", "An existing income name and emoji is a duplicate", income.wrappedName, income.wrappedEmoji, true, .duplicate)
        ]

        for entry in cases {
            let result = dataController.categoryCheck(name: entry.name, emoji: entry.emoji, income: entry.income)
            XCTAssertEqual(result.error, entry.error, entry.file)
            try FixtureExporter.write(
                area: "categories",
                file: entry.file,
                description: entry.description,
                input: ["existing": existing, "name": entry.name, "emoji": entry.emoji, "income": entry.income],
                expected: ["error": errorName(result.error), "order": result.order]
            )
        }
    }

    func testNextExpenseColourTakesTheFirstUnusedPaletteColourThenRepeats() throws {
        let palette = Color.colorArray
        let cases: [(file: String, description: String, used: [String])] = [
            ("colour-none-used", "With no colour used, the first palette colour", []),
            ("colour-first-three-used", "The first palette colour not in use", Array(palette.prefix(3))),
            ("colour-custom-used", "A custom colour does not use up a palette colour", ["#123456"]),
            ("colour-all-used", "With every palette colour used, colours repeat from the start", palette),
            ("colour-all-used-plus-two", "Repeats continue by the number of colours in use", palette + ["#123456", "#654321"])
        ]

        for entry in cases {
            let colour = Color.nextExpenseColour(used: entry.used)
            XCTAssertTrue(palette.contains(colour), entry.file)
            try FixtureExporter.write(
                area: "categories",
                file: entry.file,
                description: entry.description,
                input: ["palette": palette, "used": entry.used],
                expected: ["colour": colour]
            )
        }
    }

    func testSavedNamesAreTrimmedOfSpacesAndCapitalised() throws {
        // The same expression CategoryView applies before saving a name.
        let names = [
            "coffee", "  iced coffee  ", "PART-TIME job", "o'neil's", "élan vital", "x2 pass", "tab\there", "\nnew line\n",
            "a/b", "dr.who", "(food)", "2nd hand", "rock&roll", "x_y", "gym+spa", "pay—day", "çé ÿö", "ßtraße",
            "it’s mine", "l’été", "'tis", "3d"
        ]
        try FixtureExporter.write(
            area: "categories",
            file: "name-normalisation",
            description: "Saved names are trimmed of spaces (not newlines) and capitalised word by word",
            input: ["names": names],
            expected: ["names": names.map { $0.trimmingCharacters(in: .whitespaces).capitalized }]
        )
    }

    func testSuggestedCategoriesKeepTheirOrder() throws {
        let expenses = SuggestedCategory.expenses
        let incomes = SuggestedCategory.incomes
        XCTAssertEqual(expenses.count, 12)
        XCTAssertEqual(incomes.count, 6)
        try FixtureExporter.write(
            area: "categories",
            file: "suggestions",
            description: "Suggested expense and income categories, in the order they are offered",
            input: [:] as [String: Any],
            expected: [
                "expenses": expenses.map { ["name": $0.name, "emoji": $0.emoji] },
                "incomes": incomes.map { ["name": $0.name, "emoji": $0.emoji] }
            ]
        )
    }
}
