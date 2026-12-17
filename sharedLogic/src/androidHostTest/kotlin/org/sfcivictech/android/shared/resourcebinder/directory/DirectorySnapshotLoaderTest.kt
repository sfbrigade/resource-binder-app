package org.sfcivictech.android.shared.resourcebinder.directory

import org.sfcivictech.android.shared.resourcebinder.db.inMemoryDatabase
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.loadFixtureSnapshotJson
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.parseDirectorySnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class DirectorySnapshotLoaderTest {
    private val database = inMemoryDatabase()
    private val queries = database.directoryQueries
    private val clock = object : Clock {
        override fun now(): Instant = Instant.fromEpochMilliseconds(1_000)
    }
    private val loader = DirectorySnapshotLoader(database, clock)

    @Test
    fun loadsAllRecords() {
        val snapshot = TestSnapshots.small()
        loader.replaceWith(snapshot)

        assertEquals(3L, queries.countServices().executeAsOne())
        val state = queries.selectSyncState().executeAsOne()
        assertEquals(snapshot.version, state.version)
        assertEquals(snapshot.generatedAt, state.generated_at)
        assertEquals(1000L, state.loaded_at_epoch_ms)
    }

    @Test
    fun reloadDoesNotDuplicate() {
        loader.replaceWith(TestSnapshots.small())
        loader.replaceWith(TestSnapshots.small())
        assertEquals(3L, queries.countServices().executeAsOne())
    }

    @Test
    fun reloadRemovesDeletedServices() {
        val full = TestSnapshots.small()
        loader.replaceWith(full)
        loader.replaceWith(
            full.copy(
                version = "v-small-2",
                services = full.services.filter { it.id != "svc-c" },
                serviceTerms = full.serviceTerms.filter { it.serviceId != "svc-c" },
            ),
        )

        assertEquals(2L, queries.countServices().executeAsOne())
        assertTrue(queries.serviceIdsByTermIds(listOf("term-legal")).executeAsList().isEmpty())
    }

    @Test
    fun locationWithoutCoordinatesIsKept() {
        loader.replaceWith(TestSnapshots.small())
        val rows = queries.locationsForServices(listOf("svc-a")).executeAsList()
        val noCoords = rows.single { it.location_id == "loc-2" }
        assertNull(noCoords.latitude)
        assertNull(noCoords.longitude)
    }

    @Test
    fun failedLoadKeepsPreviousDirectory() {
        val first = TestSnapshots.small()
        loader.replaceWith(first)
        val dupe = first.copy(
            version = "v-bad",
            services = first.services + first.services.first(),
        )

        assertFailsWith<Exception> { loader.replaceWith(dupe) }

        assertEquals(3L, queries.countServices().executeAsOne())
        assertEquals(first.version, queries.selectSyncState().executeAsOne().version)
    }

    @Test
    fun loadsFixture() {
        val snapshot = parseDirectorySnapshot(loadFixtureSnapshotJson())
        loader.replaceWith(snapshot)
        assertEquals(snapshot.services.size.toLong(), queries.countServices().executeAsOne())
    }
}
