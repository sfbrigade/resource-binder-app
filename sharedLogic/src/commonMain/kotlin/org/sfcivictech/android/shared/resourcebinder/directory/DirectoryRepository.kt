package org.sfcivictech.android.shared.resourcebinder.directory

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.sfcivictech.android.shared.resourcebinder.db.ResourceBinderDatabase
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Android API 24-29 bundle SQLite builds that cap a statement at 999 bound variables. Each id in an
 * `IN ?` list is one variable, so every id collection is split into chunks of at most this size.
 */
internal const val SQLITE_MAX_IDS_PER_STATEMENT = 400

internal fun <T> Collection<T>.chunkedForSqlite(): List<List<T>> = chunked(SQLITE_MAX_IDS_PER_STATEMENT)

/** Read side over the on-device directory. */
interface DirectoryRepository {
    suspend fun serviceIdsWithAnyTerm(termIds: Set<String>): Set<String>
    suspend fun serviceDetails(serviceIds: Set<String>): List<ServiceDetail>
    suspend fun syncState(): SyncState?
}

class SqlDirectoryRepository(
    private val database: ResourceBinderDatabase,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : DirectoryRepository {
    private val q get() = database.directoryQueries

    override suspend fun serviceIdsWithAnyTerm(termIds: Set<String>): Set<String> {
        if (termIds.isEmpty()) return emptySet()
        return withContext(dispatcher) {
            termIds.chunkedForSqlite().flatMapTo(mutableSetOf()) { q.serviceIdsByTermIds(it).executeAsList() }
        }
    }

    override suspend fun serviceDetails(serviceIds: Set<String>): List<ServiceDetail> {
        if (serviceIds.isEmpty()) return emptyList()
        return withContext(dispatcher) { loadDetails(serviceIds) }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun syncState(): SyncState? = withContext(dispatcher) {
        q.selectSyncState().executeAsOneOrNull()?.let {
            SyncState(it.version, it.generated_at, Instant.fromEpochMilliseconds(it.loaded_at_epoch_ms))
        }
    }

    // One transaction so a concurrent replaceWith can't leave us with a mix of old and new rows.
    private fun loadDetails(serviceIds: Set<String>): List<ServiceDetail> =
        database.transactionWithResult { loadDetailsInTransaction(serviceIds) }

    private fun loadDetailsInTransaction(serviceIds: Set<String>): List<ServiceDetail> {
        val services = serviceIds.chunkedForSqlite().flatMap { q.servicesByIds(it).executeAsList() }
        if (services.isEmpty()) return emptyList()
        val foundIds = services.map { it.id }
        val orgIds = services.map { it.organization_id }.toSet()

        val termsByService = foundIds.chunkedForSqlite().flatMap { q.termIdsForServices(it).executeAsList() }
            .groupBy({ it.service_id }, { it.term_id })

        // One row per address; keep the smallest address1 per (service, location).
        val locationRows = foundIds.chunkedForSqlite().flatMap { q.locationsForServices(it).executeAsList() }
        val locationsByService = locationRows.groupBy { it.service_id }
        val locationIds = locationRows.map { it.location_id }.toSet()

        // Two-list queries: chunk each list on its own with the other list empty (IN () matches
        // nothing), so no statement binds more than 400 ids. A row matches via exactly one list
        // (service_id IN ... OR service_id IS NULL AND other_id IN ...), so the union loses
        // nothing; distinctBy id guards against a row appearing in two chunks.
        val phones = (foundIds.chunkedForSqlite().flatMap {
            q.phonesForServicesOrOrganizations(it, emptyList()).executeAsList()
        } + orgIds.chunkedForSqlite().flatMap {
            q.phonesForServicesOrOrganizations(emptyList(), it).executeAsList()
        }).distinctBy { it.id }
        val phonesByService = phones.filter { it.service_id != null }.groupBy { it.service_id!! }
        val phonesByOrg = phones.filter { it.service_id == null && it.organization_id != null }
            .groupBy { it.organization_id!! }

        val schedules = (foundIds.chunkedForSqlite().flatMap {
            q.schedulesForServicesOrLocations(it, emptyList()).executeAsList()
        } + locationIds.chunkedForSqlite().flatMap {
            q.schedulesForServicesOrLocations(emptyList(), it).executeAsList()
        }).distinctBy { it.id }
        val schedulesByService = schedules.filter { it.service_id != null }.groupBy { it.service_id!! }
        val schedulesByLocation = schedules.filter { it.service_id == null && it.location_id != null }
            .groupBy { it.location_id!! }

        return services.map { s ->
            val locations = (locationsByService[s.id] ?: emptyList())
                .groupBy { it.location_id }
                .entries.sortedBy { it.key }
                .map { (locId, rows) ->
                    val first = rows.first()
                    val addr = rows.filter { it.address1 != null }.minByOrNull { it.address1!! }
                    LocationDetail(
                        id = locId,
                        name = first.name,
                        latitude = first.latitude,
                        longitude = first.longitude,
                        address = addr?.let {
                            AddressInfo(it.address1!!, it.address2, it.city!!, it.postal_code!!)
                        },
                        schedules = (schedulesByLocation[locId] ?: emptyList()).map { r ->
                            ScheduleEntry(r.byday, r.opens_at, r.closes_at, r.description, r.notes)
                        },
                    )
                }
            val ownPhones = phonesByService[s.id] ?: phonesByOrg[s.organization_id] ?: emptyList()
            ServiceDetail(
                id = s.id,
                organizationId = s.organization_id,
                organizationName = s.organization_name,
                name = s.name,
                description = s.description,
                url = s.url,
                email = s.email,
                eligibilityDescription = s.eligibility_description,
                feesDescription = s.fees_description,
                applicationProcess = s.application_process,
                waitTime = s.wait_time,
                requiredDocuments = if (s.required_documents.isEmpty()) emptyList()
                else s.required_documents.split("\n"),
                termIds = termsByService[s.id].orEmpty().toSet(),
                phones = ownPhones.map { p ->
                    PhoneInfo(
                        p.number, p.extension, p.type,
                        if (p.languages.isEmpty()) emptyList() else p.languages.split(", "),
                    )
                },
                schedules = (schedulesByService[s.id] ?: emptyList()).map { r ->
                    ScheduleEntry(r.byday, r.opens_at, r.closes_at, r.description, r.notes)
                },
                locations = locations,
            )
        }.sortedBy { it.name }
    }
}
