package org.sfcivictech.android.shared.resourcebinder.db

import app.cash.sqldelight.db.SqlDriver

fun interface DriverFactory {
    fun create(): SqlDriver
}
