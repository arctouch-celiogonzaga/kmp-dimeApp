package com.rafaelsoh.dime.fixtures

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import platform.posix.getenv

@OptIn(ExperimentalForeignApi::class)
internal actual fun fixturesDirectory(): String? = getenv("DIME_FIXTURES_DIR")?.toKString()
