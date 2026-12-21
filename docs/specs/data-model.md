# Data model: Core Data v7 to Kotlin

Source: `app/dime/Data/MainModel.xcdatamodeld/MainModel 7.xcdatamodel/contents`.
Kotlin: `shared/src/commonMain/kotlin/com/rafaelsoh/dime/model/Entities.kt`. Rules in decision 0010.

Type mapping: `UUID` to `String` (lowercase UUID), `Date` to `kotlin.time.Instant`, `Double` to `Double`,
`Integer 64` to `Long`, `Integer 16` to `Int`, `Boolean` to `Boolean`, `String` to `String`.
"Swift optional" is the optionality of the generated Swift property: scalars are non-optional with the model default.

## Account

| v7 attribute | Type | Swift optional | Kotlin field | Default |
|---|---|---|---|---|
| dateCreated | Date | yes | `dateCreated: Instant?` | null |
| id | UUID | yes | `id: String` (non-null, decision 0010) | - |
| name | String | yes | `name: String?` | null |
| order | Integer 64 | no | `order: Long` | 0 |
| symbol | String | yes | `symbol: String?` | null |
| templates, transactions | to-many, Nullify | - | `TemplateTransaction.accountId`, `Transaction.accountId` | - |

## Category

| v7 attribute | Type | Swift optional | Kotlin field | Default |
|---|---|---|---|---|
| colour | String | yes | `colour: String?` | null |
| dateCreated | Date | yes | `dateCreated: Instant?` | null |
| emoji | String | yes | `emoji: String?` | null |
| id | UUID | yes | `id: String` | - |
| income | Boolean | no | `income: Boolean` | false |
| name | String | yes | `name: String?` | null |
| order | Integer 64 | no | `order: Long` | 0 |
| budget | to-one, **Cascade** | - | `Budget.categoryId` | - |
| templates | to-many, **Cascade** | - | `TemplateTransaction.categoryId` | - |
| transactions | to-many, **Cascade** | - | `Transaction.categoryId` | - |

## Budget

| v7 attribute | Type | Swift optional | Kotlin field | Default |
|---|---|---|---|---|
| accountScope | String | yes | `accountScope: String?` | null |
| amount | Double | no | `amount: Double` | 0.0 |
| dateCreated | Date | yes | `dateCreated: Instant?` | null |
| green | Boolean | no | `green: Boolean` | false |
| id | UUID | yes | `id: String` | - |
| rolloverAnchor | Date | yes | `rolloverAnchor: Instant?` | null |
| rolloverBalance | Double | no | `rolloverBalance: Double` | 0.0 |
| rolloverEnabled | Boolean | no | `rolloverEnabled: Boolean` | false |
| startDate | Date | yes | `startDate: Instant?` | null |
| type | Integer 16 | no | `type: Int` | 0 |
| category | to-one, Nullify | - | `categoryId: String?` | null |

## MainBudget

Same attributes as Budget without `id` and `category`. Single row, stored with the fixed key `main`.

## TemplateTransaction (quick-add template)

| v7 attribute | Type | Swift optional | Kotlin field | Default |
|---|---|---|---|---|
| amount | Double (non-optional in model) | no | `amount: Double` | 0.0 |
| currencyCode | String | yes | `currencyCode: String?` | null |
| id | UUID | yes | `id: String` | - |
| income | Boolean | no | `income: Boolean` | false |
| note | String | yes | `note: String?` | null |
| order | Integer 16 | no | `order: Int` | 0 |
| recurringCoefficient | Integer 16 | no | `recurringCoefficient: Int` | 0 |
| recurringType | Integer 16 | no | `recurringType: Int` | 0 |
| account | to-one, Nullify | - | `accountId: String?` | null |
| category | to-one, Nullify | - | `categoryId: String?` | null |

## Transaction

| v7 attribute | Type | Swift optional | Kotlin field | Default |
|---|---|---|---|---|
| amount | Double (non-optional in model) | no | `amount: Double` | 0.0 |
| currencyCode | String | yes | `currencyCode: String?` | null |
| date | Date | yes | `date: Instant?` | null |
| day | Date | yes | `day: Instant?` | null |
| id | UUID | yes | `id: String` | - |
| income | Boolean | no | `income: Boolean` | false |
| month | Date | yes | `month: Instant?` | null |
| note | String | yes | `note: String?` | null |
| onceRecurring | Boolean | no | `onceRecurring: Boolean` | false |
| recurringCoefficient | Integer 16 | no | `recurringCoefficient: Int` | 0 |
| recurringType | Integer 16 | no | `recurringType: Int` | 0 |
| transferID | UUID | yes | `transferId: String?` | null |
| account | to-one, Nullify | - | `accountId: String?` (null = Main account) | null |
| category | to-one, Nullify | - | `categoryId: String?` | null |

## Model history (from `app/dimeTests/StoreMigrationTests.swift`)

- v3 adds optional `Transaction.currencyCode`.
- v5 adds optional rollover fields to budgets.
- v6 adds accounts and transfers.
- v7 adds optional `Account.symbol` (icon).

Android starts at v7, so these steps matter only for importing older iOS backups (S8).
