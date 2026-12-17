package org.sfcivictech.android.shared.resourcebinder.directory.snapshot

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Reads the shared fixture. Gradle runs host tests from the module directory. */
fun loadFixtureSnapshotJson(): String {
    val file = File("../fixtures/directory-snapshot.json")
    check(file.exists()) { "Directory fixture not found at ${file.absolutePath}" }
    return file.readText()
}

class FixtureSnapshotTest {
    private val snapshot = parseDirectorySnapshot(loadFixtureSnapshotJson())

    @Test
    fun fixtureParses() {
        assertEquals(1, snapshot.formatVersion)
        assertTrue(snapshot.services.size >= 10, "expected >= 10 services, got ${snapshot.services.size}")
        assertTrue(snapshot.taxonomyTerms.any { it.taxonomy == "eligibilities" })
    }

    @Test
    fun fixtureIsInternallyConsistent() {
        val orgIds = snapshot.organizations.map { it.id }.toSet()
        val serviceIds = snapshot.services.map { it.id }.toSet()
        val locationIds = snapshot.locations.map { it.id }.toSet()
        val termIds = snapshot.taxonomyTerms.map { it.id }.toSet()

        snapshot.services.forEach {
            assertTrue(it.organizationId in orgIds, "service ${it.id} has unknown organizationId ${it.organizationId}")
        }
        snapshot.serviceTerms.forEach {
            assertTrue(it.serviceId in serviceIds, "serviceTerm has unknown serviceId ${it.serviceId}")
            assertTrue(it.termId in termIds, "serviceTerm has unknown termId ${it.termId}")
        }
        snapshot.serviceAtLocations.forEach {
            assertTrue(it.serviceId in serviceIds, "serviceAtLocation has unknown serviceId ${it.serviceId}")
            assertTrue(it.locationId in locationIds, "serviceAtLocation has unknown locationId ${it.locationId}")
        }
        snapshot.addresses.forEach {
            assertTrue(it.locationId in locationIds, "address has unknown locationId ${it.locationId}")
        }
        snapshot.phones.forEach {
            assertTrue(it.serviceId != null || it.organizationId != null, "phone ${it.id} has neither serviceId nor organizationId")
            it.serviceId?.let { id -> assertTrue(id in serviceIds, "phone ${it.id} has unknown serviceId $id") }
            it.organizationId?.let { id -> assertTrue(id in orgIds, "phone ${it.id} has unknown organizationId $id") }
        }
        snapshot.schedules.forEach {
            assertTrue(it.serviceId != null || it.locationId != null, "schedule ${it.id} has neither serviceId nor locationId")
            it.serviceId?.let { id -> assertTrue(id in serviceIds, "schedule ${it.id} has unknown serviceId $id") }
            it.locationId?.let { id -> assertTrue(id in locationIds, "schedule ${it.id} has unknown locationId $id") }
        }
        snapshot.taxonomyTerms.forEach { term ->
            term.parentId?.let {
                assertTrue(it in termIds, "term ${term.id} has unknown parentId $it")
            }
        }
    }

    @Test
    fun fixtureIdsAreUnique() {
        fun assertUnique(label: String, ids: List<String>) {
            val dupes = ids.groupBy { it }.filterValues { it.size > 1 }.keys
            assertTrue(dupes.isEmpty(), "duplicate $label ids: $dupes")
        }
        assertUnique("organization", snapshot.organizations.map { it.id })
        assertUnique("service", snapshot.services.map { it.id })
        assertUnique("location", snapshot.locations.map { it.id })
        assertUnique("phone", snapshot.phones.map { it.id })
        assertUnique("schedule", snapshot.schedules.map { it.id })
        assertUnique("term", snapshot.taxonomyTerms.map { it.id })
    }
}
