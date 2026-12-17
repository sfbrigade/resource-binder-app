package org.sfcivictech.android.shared.resourcebinder.directory

import kotlinx.coroutines.test.runTest
import org.sfcivictech.android.shared.resourcebinder.db.ResourceBinderDatabase
import org.sfcivictech.android.shared.resourcebinder.db.inMemoryDatabase

import org.sfcivictech.android.shared.resourcebinder.directory.snapshot.SnapshotServiceTerm
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SqlDirectoryRepositoryTest {
    private fun loaded(): ResourceBinderDatabase =
        inMemoryDatabase().also { DirectorySnapshotLoader(it).replaceWith(TestSnapshots.small()) }

    @Test
    fun findsServicesByAnyTerm() = runTest {
        val repo = SqlDirectoryRepository(loaded())
        assertEquals(setOf("svc-a", "svc-b"), repo.serviceIdsWithAnyTerm(setOf("term-food")))
        assertEquals(
            setOf("svc-a", "svc-b", "svc-c"),
            repo.serviceIdsWithAnyTerm(setOf("term-food", "term-legal")),
        )
        assertEquals(emptySet(), repo.serviceIdsWithAnyTerm(emptySet()))
    }

    @Test
    fun returnsFullServiceDetail() = runTest {
        val a = SqlDirectoryRepository(loaded()).serviceDetails(setOf("svc-a")).single()
        assertEquals("Helping Hands", a.organizationName)
        assertEquals("Food Pantry", a.name)
        assertEquals(setOf("term-food", "term-veterans"), a.termIds)
        assertEquals(listOf("Photo ID", "Proof of address"), a.requiredDocuments)
        assertEquals(2, a.locations.size)
        val main = a.locations.single { it.id == "loc-1" }
        assertEquals(AddressInfo("1 Market St", null, "San Francisco", "94103"), main.address)
        assertNull(a.locations.single { it.id == "loc-2" }.address)
        assertEquals(emptyList(), a.phones)
    }

    @Test
    fun fallsBackToOrganizationPhones() = runTest {
        val b = SqlDirectoryRepository(loaded()).serviceDetails(setOf("svc-b")).single()
        assertEquals(
            listOf(PhoneInfo("415-555-0100", null, "voice", listOf("Spanish", "Cantonese"))),
            b.phones,
        )
    }

    @Test
    fun unknownHoursScheduleIsReturned() = runTest {
        val b = SqlDirectoryRepository(loaded()).serviceDetails(setOf("svc-b")).single()
        val s = b.schedules.single()
        assertNull(s.byday)
        assertEquals("Hours unknown", s.description)
    }

    @Test
    fun skipsUnknownIdsAndSortsByName() = runTest {
        val ids = SqlDirectoryRepository(loaded()).serviceDetails(setOf("svc-c", "svc-a", "nope")).map { it.id }
        assertEquals(listOf("svc-c", "svc-a"), ids)
    }

    @Test
    fun syncStateIsNullBeforeFirstLoad() = runTest {
        val db = inMemoryDatabase()
        val repo = SqlDirectoryRepository(db)
        assertNull(repo.syncState())
        DirectorySnapshotLoader(db).replaceWith(TestSnapshots.small())
        assertEquals("v-small-1", assertNotNull(repo.syncState()).version)
    }

    @Test
    fun handlesMoreIdsThanOneSqliteStatementCanBind() = runTest {
        val base = TestSnapshots.small()
        val template = base.services.first { it.id == "svc-a" }
        val extra = (1..1_200).map { n ->
            template.copy(id = "bulk-%04d".format(n), name = "Bulk %04d".format(n))
        }
        val db = inMemoryDatabase()
        DirectorySnapshotLoader(db).replaceWith(
            base.copy(
                services = base.services + extra,
                serviceTerms = base.serviceTerms + extra.map { SnapshotServiceTerm(it.id, "term-food") },
            ),
        )
        val repo = SqlDirectoryRepository(db)
        val ids = repo.serviceIdsWithAnyTerm(setOf("term-food"))
        assertEquals(1_202, ids.size)
        val details = repo.serviceDetails(ids)
        assertEquals(1_202, details.size)
        assertEquals(details.map { it.name }.sorted(), details.map { it.name })
    }
}
