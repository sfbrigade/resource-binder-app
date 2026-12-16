package org.sfcivictech.android.shared.resourcebinder.directory.snapshot

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class DirectorySnapshotTest {
    private fun snapshot(
        formatVersion: Int = 1,
        top: String = "",
        service: String = "",
        latitude: String = "37.78",
    ) = """
    {
      "formatVersion": $formatVersion,
      "version": "v1",
      "generatedAt": "2026-12-08T18:00:00.000Z",
      $top
      "organizations": [{ "id": "o1", "name": "Org", "website": null }],
      "services": [{
        "id": "s1", "organizationId": "o1", "name": "Svc",
        "description": null, "url": null, "email": null,
        "eligibilityDescription": null, "feesDescription": null,
        "applicationProcess": null, "waitTime": null,
        $service
        "requiredDocuments": ["Photo ID"],
        "lastModified": "2026-08-06T12:00:00.000Z"
      }],
      "locations": [{ "id": "l1", "name": null, "latitude": $latitude, "longitude": -122.41, "transportation": null }],
      "addresses": [{ "locationId": "l1", "address1": "1 Main", "address2": null, "city": "San Francisco", "postalCode": "94103" }],
      "serviceAtLocations": [{ "serviceId": "s1", "locationId": "l1" }],
      "phones": [{ "id": "p1", "serviceId": null, "organizationId": "o1", "number": "415-555-0100", "extension": null, "type": "voice", "languages": ["Spanish"] }],
      "schedules": [{ "id": "sc1", "serviceId": "s1", "locationId": null, "byday": "MO", "opensAt": "09:00", "closesAt": "17:00", "description": null, "notes": null }],
      "taxonomyTerms": [{ "id": "t1", "name": "Food", "parentId": null, "taxonomy": "categories" }],
      "serviceTerms": [{ "serviceId": "s1", "termId": "t1" }]
    }
    """.trimIndent()

    @Test
    fun parsesMinimalSnapshot() {
        val s = parseDirectorySnapshot(snapshot())
        assertEquals(listOf("Photo ID"), s.services.single().requiredDocuments)
        assertEquals(37.78, s.locations.single().latitude)
        assertEquals("categories", s.taxonomyTerms.single().taxonomy)
    }

    @Test
    fun parsesNullFields() {
        val s = parseDirectorySnapshot(snapshot(latitude = "null"))
        assertNull(s.locations.single().latitude)
    }

    @Test
    fun ignoresUnknownFields() {
        val s = parseDirectorySnapshot(snapshot(top = "\"newThing\": 1,", service = "\"newThing\": 1,"))
        assertEquals("s1", s.services.single().id)
    }

    @Test
    fun rejectsNewerFormatVersion() {
        val e = assertFailsWith<UnsupportedSnapshotFormatException> {
            parseDirectorySnapshot(snapshot(formatVersion = 2))
        }
        assertEquals(2, e.found)
    }
}
