package com.rafaelsoh.dime.ui.category

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.rafaelsoh.dime.data.db.DimeDatabase
import com.rafaelsoh.dime.data.db.RoomCategoryRepository
import com.rafaelsoh.dime.data.db.buildDimeDatabase
import com.rafaelsoh.dime.domain.category.usecase.AddSuggestedCategoryUseCase
import com.rafaelsoh.dime.domain.category.usecase.DeleteCategoryUseCase
import com.rafaelsoh.dime.domain.category.usecase.MoveCategoryUseCase
import com.rafaelsoh.dime.domain.category.usecase.SaveCategoryUseCase
import com.rafaelsoh.dime.settings.DimeSettings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import okio.FileSystem
import org.robolectric.RuntimeEnvironment
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Instant

/** The real Categories stack on an in-memory database and a temporary settings file, wired as AppModule does. */
class CategoriesTestApp(
    dispatcher: CoroutineDispatcher,
    settingsScope: CoroutineScope,
) {
    val database: DimeDatabase =
        Room
            .inMemoryDatabaseBuilder<DimeDatabase>(RuntimeEnvironment.getApplication())
            .buildDimeDatabase(dispatcher, AndroidSQLiteDriver())
    val categories = RoomCategoryRepository(database.categoryDao())
    val settings =
        DimeSettings(
            PreferenceDataStoreFactory.createWithPath(
                scope = settingsScope,
                produceFile = { FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "categories-${Random.nextLong()}.preferences_pb" },
            ),
        )
    private var nextId = 0
    private val clock =
        object : Clock {
            override fun now(): Instant = Instant.fromEpochMilliseconds(1_765_900_000_000)
        }

    fun viewModel(): CategoriesViewModel = CategoriesViewModel(
        repository = categories,
        settings = settings,
        saveCategory = SaveCategoryUseCase(categories, clock) { "c-${nextId++}" },
        addSuggestedCategory = AddSuggestedCategoryUseCase(categories, clock) { "c-${nextId++}" },
        moveCategory = MoveCategoryUseCase(categories),
        deleteCategory = DeleteCategoryUseCase(categories),
    )
}
