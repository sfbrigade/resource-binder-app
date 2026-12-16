package org.sfcivictech.android.shared.resourcebinder.directory

import kotlin.time.ExperimentalTime
import kotlin.time.Instant

data class ServiceDetail(
    val id: String,
    val organizationId: String,
    val organizationName: String,
    val name: String,
    val description: String?,
    val url: String?,
    val email: String?,
    val eligibilityDescription: String?,
    val feesDescription: String?,
    val applicationProcess: String?,
    val waitTime: String?,
    val requiredDocuments: List<String>,
    val termIds: Set<String>,
    val phones: List<PhoneInfo>,
    val schedules: List<ScheduleEntry>,
    val locations: List<LocationDetail>,
)

data class LocationDetail(
    val id: String,
    val name: String?,
    val latitude: Double?,
    val longitude: Double?,
    val address: AddressInfo?,
    val schedules: List<ScheduleEntry>,
)

data class AddressInfo(val address1: String, val address2: String?, val city: String, val postalCode: String)

data class PhoneInfo(val number: String, val extension: String?, val type: String?, val languages: List<String>)

data class ScheduleEntry(
    val byday: String?,
    val opensAt: String?,
    val closesAt: String?,
    val description: String?,
    val notes: String?,
)

@OptIn(ExperimentalTime::class)
data class SyncState(val version: String, val generatedAt: String, val loadedAt: Instant)
