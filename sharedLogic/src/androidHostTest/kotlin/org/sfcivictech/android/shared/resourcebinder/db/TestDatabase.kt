package org.sfcivictech.android.shared.resourcebinder.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver

fun inMemoryDatabase(): ResourceBinderDatabase {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    ResourceBinderDatabase.Schema.create(driver)
    return ResourceBinderDatabase(driver)
}
