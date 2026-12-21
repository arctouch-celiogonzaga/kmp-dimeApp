//
//  DeleteCategoryTests.swift
//  dimeTests
//

import CoreData
@testable import dime
import XCTest

final class DeleteCategoryTests: XCTestCase {
    private let dataController = DataController.shared
    private var context: NSManagedObjectContext { dataController.container.viewContext }

    private var doomed: dime.Category!
    private var keeper: dime.Category!
    private var created: [NSManagedObject] = []

    override func setUpWithError() throws {
        doomed = makeCategory("Doomed")
        keeper = makeCategory("Keeper")
        try context.save()
    }

    override func tearDownWithError() throws {
        for object in created where object.managedObjectContext != nil && !object.isDeleted {
            context.delete(object)
        }
        try context.save()
        created = []
    }

    func testMovingToAnotherCategoryKeepsTransactionsAndTemplates() throws {
        let first = makeTransaction(in: doomed)
        let second = makeTransaction(in: doomed)
        let template = makeTemplate(in: doomed)
        try context.save()

        dataController.deleteCategory(doomed, fate: .move(to: keeper))

        XCTAssertTrue(doomed.isDeleted || doomed.managedObjectContext == nil)
        let kept: [NSManagedObject] = [first, second, template]
        for object in kept {
            XCTAssertNotNil(object.managedObjectContext)
            XCTAssertFalse(object.isDeleted)
        }
        XCTAssertEqual(first.category, keeper)
        XCTAssertEqual(second.category, keeper)
        XCTAssertEqual(template.category, keeper)
        XCTAssertEqual(keeper.transactionCount, 2)

        try export(
            file: "delete-move-to-another",
            description: "Moving to another category keeps the transactions and templates in that category",
            fate: ["move": "Keeper"],
            transactions: [("first", "Doomed", first), ("second", "Doomed", second)],
            templates: [("template", "Doomed", template)]
        )
    }

    func testMovingToNoCategoryLeavesTransactionsUncategorised() throws {
        let transaction = makeTransaction(in: doomed)
        let template = makeTemplate(in: doomed)
        try context.save()

        dataController.deleteCategory(doomed, fate: .move(to: nil))

        XCTAssertNotNil(transaction.managedObjectContext)
        XCTAssertNil(transaction.category)
        XCTAssertNotNil(template.managedObjectContext)
        XCTAssertNil(template.category)

        try export(
            file: "delete-move-to-none",
            description: "Moving to no category leaves the transactions and templates uncategorised",
            fate: ["move": NSNull()],
            transactions: [("transaction", "Doomed", transaction)],
            templates: [("template", "Doomed", template)]
        )
    }

    func testDeletingRemovesTransactionsAndTemplatesWithTheCategory() throws {
        let transaction = makeTransaction(in: doomed)
        let template = makeTemplate(in: doomed)
        let elsewhere = makeTransaction(in: keeper)
        try context.save()

        dataController.deleteCategory(doomed, fate: .delete)

        XCTAssertNil(transaction.managedObjectContext)
        XCTAssertNil(template.managedObjectContext)
        XCTAssertNotNil(elsewhere.managedObjectContext)
        XCTAssertEqual(elsewhere.category, keeper)

        try export(
            file: "delete-with-entries",
            description: "Deleting removes the category's transactions and templates and keeps other categories' entries",
            fate: ["delete": true],
            transactions: [("transaction", "Doomed", transaction), ("elsewhere", "Keeper", elsewhere)],
            templates: [("template", "Doomed", template)]
        )
    }

    // MARK: Helpers

    /// Writes the case as a fixture (only when DIME_EXPORT_FIXTURES is set). Entries are named by label;
    /// `expected` lists the ones that survive, each with the name of its category or null.
    private func export(file: String, description: String, fate: [String: Any],
                        transactions: [(label: String, category: String, object: Transaction)],
                        templates: [(label: String, category: String, object: TemplateTransaction)]) throws {
        func survivors(_ entries: [(label: String, category: String?)]) -> [[String: Any]] {
            entries.map { ["label": $0.label, "category": $0.category ?? NSNull()] }
        }
        let keptTransactions = transactions.filter { $0.object.managedObjectContext != nil && !$0.object.isDeleted }
        let keptTemplates = templates.filter { $0.object.managedObjectContext != nil && !$0.object.isDeleted }
        try FixtureExporter.write(
            area: "categories",
            file: file,
            description: description,
            input: [
                "categories": ["Doomed", "Keeper"],
                "delete": "Doomed",
                "fate": fate,
                "transactions": transactions.map { ["label": $0.label, "category": $0.category] },
                "templates": templates.map { ["label": $0.label, "category": $0.category] }
            ],
            expected: [
                "categories": [doomed, keeper].filter { $0.managedObjectContext != nil && !$0.isDeleted }.map(\.wrappedName),
                "transactions": survivors(keptTransactions.map { ($0.label, $0.object.category?.wrappedName) }),
                "templates": survivors(keptTemplates.map { ($0.label, $0.object.category?.wrappedName) })
            ]
        )
    }

    private func makeCategory(_ name: String) -> dime.Category {
        let category = Category(context: context)
        category.id = UUID()
        category.name = name
        category.emoji = "🧪"
        category.colour = "#279AF4"
        category.income = false
        category.order = 900
        category.dateCreated = .now
        created.append(category)
        return category
    }

    private func makeTransaction(in category: dime.Category) -> Transaction {
        let transaction = Transaction(context: context)
        transaction.id = UUID()
        transaction.note = "Test"
        transaction.amount = 5
        transaction.income = false
        transaction.category = category
        transaction.date = .now
        transaction.day = Calendar.current.startOfDay(for: .now)
        created.append(transaction)
        return transaction
    }

    private func makeTemplate(in category: dime.Category) -> TemplateTransaction {
        let template = TemplateTransaction(context: context)
        template.id = UUID()
        template.note = "Test"
        template.amount = 5
        template.income = false
        template.category = category
        template.order = 99
        created.append(template)
        return template
    }
}
