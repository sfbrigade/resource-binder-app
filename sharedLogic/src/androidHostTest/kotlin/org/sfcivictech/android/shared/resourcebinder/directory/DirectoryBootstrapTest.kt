package org.sfcivictech.android.shared.resourcebinder.directory

import kotlinx.coroutines.test.runTest
import org.sfcivictech.android.shared.resourcebinder.db.inMemoryDatabase
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.loadFixtureSnapshotJson
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.parseDirectorySnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class DirectoryBootstrapTest {
    private val database = inMemoryDatabase()
    private val repository = SqlDirectoryRepository(database)
    private val loader = DirectorySnapshotLoader(database)

    @Test
    fun loadsBundledSnapshotOnFirstRun() = runTest {
        val bootstrap = DirectoryBootstrap(repository, loader, { loadFixtureSnapshotJson() })

        val state = bootstrap.ensureLoaded()

        assertEquals(parseDirectorySnapshot(loadFixtureSnapshotJson()).version, state.version)
        assertNotNull(repository.syncState())
    }

    @Test
    fun skipsBundleWhenAlreadyLoaded() = runTest {
        val small = TestSnapshots.small()
        loader.replaceWith(small)
        val bootstrap = DirectoryBootstrap(repository, loader, { error("should not read") })

        assertEquals(small.version, bootstrap.ensureLoaded().version)
    }

    @Test
    fun invalidBundleLeavesDatabaseEmpty() = runTest {
        val bootstrap = DirectoryBootstrap(repository, loader, { "{" })

        assertFails { bootstrap.ensureLoaded() }
        assertNull(repository.syncState())
    }
}
