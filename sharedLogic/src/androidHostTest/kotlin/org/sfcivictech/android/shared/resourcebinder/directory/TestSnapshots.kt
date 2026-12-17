package org.sfcivictech.android.shared.resourcebinder.directory

import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.DirectorySnapshot
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.SnapshotAddress
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.SnapshotLocation
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.SnapshotOrganization
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.SnapshotPhone
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.SnapshotSchedule
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.SnapshotService
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.SnapshotServiceAtLocation
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.SnapshotServiceTerm
import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.SnapshotTaxonomyTerm

/** Small hand-built snapshots shared by loader and repository tests. */
object TestSnapshots {
    fun small(): DirectorySnapshot = DirectorySnapshot(
        formatVersion = 1,
        version = "v-small-1",
        generatedAt = "2026-01-01T00:00:00Z",
        organizations = listOf(
            SnapshotOrganization(id = "org-1", name = "Helping Hands", website = "https://helpinghands.example"),
            SnapshotOrganization(id = "org-2", name = "Community Kitchen"),
        ),
        // Names sort differently from ids: svc-c < svc-b < svc-a.
        services = listOf(
            SnapshotService(
                id = "svc-a",
                organizationId = "org-1",
                name = "Food Pantry",
                description = "Free groceries",
                requiredDocuments = listOf("Photo ID", "Proof of address"),
                lastModified = "2026-01-01T00:00:00Z",
            ),
            SnapshotService(
                id = "svc-b",
                organizationId = "org-2",
                name = "Community Meals",
                lastModified = "2026-01-01T00:00:00Z",
            ),
            SnapshotService(
                id = "svc-c",
                organizationId = "org-1",
                name = "Advice Clinic",
                lastModified = "2026-01-01T00:00:00Z",
            ),
        ),
        locations = listOf(
            SnapshotLocation(id = "loc-1", name = "Main Site", latitude = 37.78, longitude = -122.41),
            SnapshotLocation(id = "loc-2", name = "Mobile Van"),
        ),
        addresses = listOf(
            SnapshotAddress(locationId = "loc-1", address1 = "1 Market St", city = "San Francisco", postalCode = "94103"),
        ),
        serviceAtLocations = listOf(
            SnapshotServiceAtLocation(serviceId = "svc-a", locationId = "loc-1"),
            SnapshotServiceAtLocation(serviceId = "svc-a", locationId = "loc-2"),
        ),
        phones = listOf(
            SnapshotPhone(
                id = "phone-org-2",
                organizationId = "org-2",
                number = "415-555-0100",
                type = "voice",
                languages = listOf("Spanish", "Cantonese"),
            ),
        ),
        schedules = listOf(
            SnapshotSchedule(id = "sched-b", serviceId = "svc-b", byday = null, description = "Hours unknown"),
        ),
        taxonomyTerms = listOf(
            SnapshotTaxonomyTerm(id = "term-food", name = "Food", taxonomy = "categories"),
            SnapshotTaxonomyTerm(id = "term-veterans", name = "Veterans", taxonomy = "eligibilities"),
            SnapshotTaxonomyTerm(id = "term-legal", name = "Legal", taxonomy = "categories"),
        ),
        serviceTerms = listOf(
            SnapshotServiceTerm(serviceId = "svc-a", termId = "term-food"),
            SnapshotServiceTerm(serviceId = "svc-a", termId = "term-veterans"),
            SnapshotServiceTerm(serviceId = "svc-b", termId = "term-food"),
            SnapshotServiceTerm(serviceId = "svc-c", termId = "term-legal"),
        ),
    )
}
