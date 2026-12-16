package org.sfcivictech.android.shared.resourcebinder.db

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DirectorySchemaTest {
    @Test
    fun schemaCreatesAndCountsEmpty() {
        val db = inMemoryDatabase()
        assertEquals(0L, db.directoryQueries.countServices().executeAsOne())
        assertNull(db.directoryQueries.selectSyncState().executeAsOneOrNull())
    }
}
