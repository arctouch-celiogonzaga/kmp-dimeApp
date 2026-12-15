package com.rafaelsoh.dime.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.rafaelsoh.dime.data.AccountRepository
import com.rafaelsoh.dime.data.BudgetRepository
import com.rafaelsoh.dime.data.CategoryRepository
import com.rafaelsoh.dime.data.MainBudgetRepository
import com.rafaelsoh.dime.data.TemplateTransactionRepository
import com.rafaelsoh.dime.data.TransactionRepository
import com.rafaelsoh.dime.data.db.DimeDatabase
import com.rafaelsoh.dime.data.db.RoomAccountRepository
import com.rafaelsoh.dime.data.db.RoomBudgetRepository
import com.rafaelsoh.dime.data.db.RoomCategoryRepository
import com.rafaelsoh.dime.data.db.RoomMainBudgetRepository
import com.rafaelsoh.dime.data.db.RoomTemplateTransactionRepository
import com.rafaelsoh.dime.data.db.RoomTransactionRepository
import com.rafaelsoh.dime.data.db.buildDimeDatabase
import com.rafaelsoh.dime.data.db.dimeDatabaseBuilder
import com.rafaelsoh.dime.domain.category.usecase.AddSuggestedCategoryUseCase
import com.rafaelsoh.dime.domain.category.usecase.DeleteCategoryUseCase
import com.rafaelsoh.dime.domain.category.usecase.MoveCategoryUseCase
import com.rafaelsoh.dime.domain.category.usecase.SaveCategoryUseCase
import com.rafaelsoh.dime.navigation.BudgetFinder
import com.rafaelsoh.dime.navigation.DimeNavigator
import com.rafaelsoh.dime.settings.DimeSettings
import com.rafaelsoh.dime.time.DispatcherProvider
import com.rafaelsoh.dime.ui.category.CategoriesViewModel
import okio.Path.Companion.toPath
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import kotlin.time.Clock
import kotlin.uuid.Uuid

val appModule =
    module {
        single { DispatcherProvider() }
        single<Clock> { Clock.System }

        single<DataStore<Preferences>> {
            val context: Context = get()
            PreferenceDataStoreFactory.createWithPath(
                produceFile = {
                    context.filesDir
                        .resolve("dime.preferences_pb")
                        .absolutePath
                        .toPath()
                },
            )
        }
        single { DimeSettings(get()) }

        single<DimeDatabase> { dimeDatabaseBuilder(get()).buildDimeDatabase(get<DispatcherProvider>().io) }
        single<AccountRepository> { RoomAccountRepository(get<DimeDatabase>().accountDao()) }
        single<CategoryRepository> { RoomCategoryRepository(get<DimeDatabase>().categoryDao()) }
        single<BudgetRepository> { RoomBudgetRepository(get<DimeDatabase>().budgetDao()) }
        single<MainBudgetRepository> { RoomMainBudgetRepository(get<DimeDatabase>().mainBudgetDao()) }
        single<TemplateTransactionRepository> {
            RoomTemplateTransactionRepository(get<DimeDatabase>().templateTransactionDao())
        }
        single<TransactionRepository> { RoomTransactionRepository(get<DimeDatabase>().transactionDao()) }

        factory { BudgetFinder(get(), get()) }
        viewModel { DimeNavigator(get()) }

        factory { SaveCategoryUseCase(get(), get()) { Uuid.random().toString() } }
        factory { AddSuggestedCategoryUseCase(get(), get()) { Uuid.random().toString() } }
        factory { MoveCategoryUseCase(get()) }
        factory { DeleteCategoryUseCase(get()) }
        viewModel { CategoriesViewModel(get(), get(), get(), get(), get(), get()) }
    }
