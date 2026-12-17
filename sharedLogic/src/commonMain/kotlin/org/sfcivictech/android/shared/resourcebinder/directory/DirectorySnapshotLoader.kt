package org.sfcivictech.android.shared.resourcebinder.directory

import org.sfcivictech.android.shared.resourcebinder.db.ResourceBinderDatabase
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.DirectorySnapshot
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** Replaces the on-device directory copy with a parsed snapshot, atomically. */
@OptIn(ExperimentalTime::class)
class DirectorySnapshotLoader(
    private val database: ResourceBinderDatabase,
    private val clock: Clock = Clock.System,
) {
    /**
     * Deletes the current directory and inserts [snapshot] in one transaction; any failure rolls back.
     *
     * Blocking: this does disk I/O for the whole snapshot, so call it off the main thread
     * (e.g. from `Dispatchers.IO` / `Dispatchers.Default`).
     */
    fun replaceWith(snapshot: DirectorySnapshot) {
        val q = database.directoryQueries
        database.transaction {
            q.deleteAllOrganization()
            q.deleteAllService()
            q.deleteAllLocation()
            q.deleteAllAddress()
            q.deleteAllServiceAtLocation()
            q.deleteAllPhone()
            q.deleteAllSchedule()
            q.deleteAllTaxonomyTerm()
            q.deleteAllServiceTerm()

            snapshot.organizations.forEach { q.insertOrganization(it.id, it.name, it.website) }
            snapshot.services.forEach {
                q.insertService(
                    it.id, it.organizationId, it.name, it.description, it.url, it.email,
                    it.eligibilityDescription, it.feesDescription, it.applicationProcess, it.waitTime,
                    it.requiredDocuments.joinToString("\n"), it.lastModified,
                )
            }
            snapshot.locations.forEach {
                q.insertLocation(it.id, it.name, it.latitude, it.longitude, it.transportation)
            }
            snapshot.addresses.forEach {
                q.insertAddress(it.locationId, it.address1, it.address2, it.city, it.postalCode)
            }
            snapshot.serviceAtLocations.forEach { q.insertServiceAtLocation(it.serviceId, it.locationId) }
            snapshot.phones.forEach {
                q.insertPhone(
                    it.id, it.serviceId, it.organizationId, it.number, it.extension, it.type,
                    it.languages.joinToString(", "),
                )
            }
            snapshot.schedules.forEach {
                q.insertSchedule(
                    it.id, it.serviceId, it.locationId, it.byday, it.opensAt, it.closesAt,
                    it.description, it.notes,
                )
            }
            snapshot.taxonomyTerms.forEach { q.insertTaxonomyTerm(it.id, it.name, it.parentId, it.taxonomy) }
            snapshot.serviceTerms.forEach { q.insertServiceTerm(it.serviceId, it.termId) }

            q.upsertSyncState(snapshot.version, snapshot.generatedAt, clock.now().toEpochMilliseconds())
        }
    }
}
