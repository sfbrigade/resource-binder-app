package org.sfcivictech.android.shared.resourcebinder.directory.snapshot

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

const val SUPPORTED_SNAPSHOT_FORMAT = 1

class UnsupportedSnapshotFormatException(val found: Int) :
    IllegalStateException(
        "Unsupported directory snapshot formatVersion $found; supported up to $SUPPORTED_SNAPSHOT_FORMAT",
    )

@Serializable
data class DirectorySnapshot(
    val formatVersion: Int,
    val version: String,
    val generatedAt: String,
    val organizations: List<SnapshotOrganization> = emptyList(),
    val services: List<SnapshotService> = emptyList(),
    val locations: List<SnapshotLocation> = emptyList(),
    val addresses: List<SnapshotAddress> = emptyList(),
    val serviceAtLocations: List<SnapshotServiceAtLocation> = emptyList(),
    val phones: List<SnapshotPhone> = emptyList(),
    val schedules: List<SnapshotSchedule> = emptyList(),
    val taxonomyTerms: List<SnapshotTaxonomyTerm> = emptyList(),
    val serviceTerms: List<SnapshotServiceTerm> = emptyList(),
)

@Serializable
data class SnapshotOrganization(
    val id: String,
    val name: String,
    val website: String? = null,
)

@Serializable
data class SnapshotService(
    val id: String,
    val organizationId: String,
    val name: String,
    val description: String? = null,
    val url: String? = null,
    val email: String? = null,
    val eligibilityDescription: String? = null,
    val feesDescription: String? = null,
    val applicationProcess: String? = null,
    val waitTime: String? = null,
    val requiredDocuments: List<String> = emptyList(),
    val lastModified: String,
)

@Serializable
data class SnapshotLocation(
    val id: String,
    val name: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val transportation: String? = null,
)

@Serializable
data class SnapshotAddress(
    val locationId: String,
    val address1: String,
    val address2: String? = null,
    val city: String,
    val postalCode: String,
)

@Serializable
data class SnapshotServiceAtLocation(
    val serviceId: String,
    val locationId: String,
)

@Serializable
data class SnapshotPhone(
    val id: String,
    val serviceId: String? = null,
    val organizationId: String? = null,
    val number: String,
    val extension: String? = null,
    val type: String? = null,
    val languages: List<String> = emptyList(),
)

@Serializable
data class SnapshotSchedule(
    val id: String,
    val serviceId: String? = null,
    val locationId: String? = null,
    val byday: String? = null,
    val opensAt: String? = null,
    val closesAt: String? = null,
    val description: String? = null,
    val notes: String? = null,
)

@Serializable
data class SnapshotTaxonomyTerm(
    val id: String,
    val name: String,
    val parentId: String? = null,
    /** `"categories"` or `"eligibilities"`. */
    val taxonomy: String,
)

@Serializable
data class SnapshotServiceTerm(
    val serviceId: String,
    val termId: String,
)

private val snapshotJson = Json { ignoreUnknownKeys = true }

/**
 * Parses a directory snapshot. Checks `formatVersion` first so a newer format fails with
 * [UnsupportedSnapshotFormatException] rather than a decoding error.
 */
fun parseDirectorySnapshot(json: String): DirectorySnapshot {
    val root: JsonObject = snapshotJson.parseToJsonElement(json).jsonObject
    val found = root["formatVersion"]?.jsonPrimitive?.int
        ?: throw IllegalArgumentException("Directory snapshot is missing formatVersion")
    if (found > SUPPORTED_SNAPSHOT_FORMAT) throw UnsupportedSnapshotFormatException(found)
    return snapshotJson.decodeFromJsonElement(DirectorySnapshot.serializer(), root)
}
