package org.sfcivictech.android.shared.resourcebinder.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

class IosDriverFactory : DriverFactory {
    override fun create(): SqlDriver =
        NativeSqliteDriver(ResourceBinderDatabase.Schema, "resourcebinder.db")
}
