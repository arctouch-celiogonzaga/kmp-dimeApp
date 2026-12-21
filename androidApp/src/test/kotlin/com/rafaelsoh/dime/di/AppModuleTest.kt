package com.rafaelsoh.dime.di

import android.content.Context
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

class AppModuleTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun everyDefinitionCanBeResolved() {
        // Function0 is the id generator the category use cases receive inline, not from the graph.
        appModule.verify(extraTypes = listOf(Context::class, Function0::class))
    }
}
