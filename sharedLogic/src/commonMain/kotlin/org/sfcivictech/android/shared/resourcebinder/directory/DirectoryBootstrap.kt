package org.sfcivictech.android.shared.resourcebinder.directory

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.parseDirectorySnapshot

/** Makes sure the on-device directory is populated, loading the bundled snapshot on first launch. */
class DirectoryBootstrap(
    private val repository: DirectoryRepository,
    private val loader: DirectorySnapshotLoader,
    private val readBundledSnapshot: () -> String,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    /** Returns the existing sync state, or loads the bundled snapshot and returns the new state. */
    suspend fun ensureLoaded(): SyncState {
        repository.syncState()?.let { return it }
        withContext(dispatcher) {
            loader.replaceWith(parseDirectorySnapshot(readBundledSnapshot()))
        }
        return checkNotNull(repository.syncState()) { "Directory sync state missing after load" }
    }
}
