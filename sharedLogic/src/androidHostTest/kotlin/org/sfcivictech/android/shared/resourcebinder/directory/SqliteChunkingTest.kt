package org.sfcivictech.android.shared.resourcebinder.directory

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SqliteChunkingTest {
    @Test
    fun chunksNeverExceedLimitAndCoverEveryIdOnce() {
        val ids = (1..1_234).map { "id-$it" }.toSet()
        val chunks = ids.chunkedForSqlite()
        assertTrue(chunks.all { it.size in 1..SQLITE_MAX_IDS_PER_STATEMENT })
        assertTrue(SQLITE_MAX_IDS_PER_STATEMENT <= 400)
        assertEquals(ids.toList(), chunks.flatten())
    }

    @Test
    fun emptyInputYieldsNoChunks() {
        assertEquals(emptyList(), emptySet<String>().chunkedForSqlite())
    }

    @Test
    fun smallInputIsOneChunk() {
        assertEquals(1, listOf("a", "b").chunkedForSqlite().size)
    }
}
