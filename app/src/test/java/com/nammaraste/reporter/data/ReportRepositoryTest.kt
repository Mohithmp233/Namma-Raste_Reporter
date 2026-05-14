package com.nammaraste.reporter.data

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ReportRepositoryTest {
    @Test
    fun createReport_retriesWhenGeneratedTicketAlreadyExists() = runTest {
        val dao = FakeReportDao(existingTickets = mutableSetOf("NRR-20260425-101530-DUPE"))
        val generator = object : TicketIdGenerator() {
            private val ids = ArrayDeque(
                listOf("NRR-20260425-101530-DUPE", "NRR-20260425-101531-OKAY")
            )

            override fun generate(): String = ids.removeFirst()
        }
        val repository = ReportRepository(dao, generator)

        val report = repository.createReport(
            issueType = IssueType.Pothole,
            severity = Severity.High,
            latitude = 12.9716,
            longitude = 77.5946,
            imageUri = "content://report.jpg",
            profile = UserProfile(name = "Asha", phone = "9876543210"),
            nowMillis = 1_776_000_000_000
        )

        assertThat(report.ticketId).isEqualTo("NRR-20260425-101531-OKAY")
        assertThat(dao.inserted.single().ticketId).isEqualTo("NRR-20260425-101531-OKAY")
    }
}

private class FakeReportDao(
    private val existingTickets: MutableSet<String> = mutableSetOf()
) : ReportDao {
    val inserted = mutableListOf<InfrastructureReport>()
    private var profile: UserProfile? = null

    override fun observeUserProfile(): Flow<UserProfile?> = flowOf(profile)

    override suspend fun saveUserProfile(profile: UserProfile) {
        this.profile = profile
    }

    override fun observeReports(): Flow<List<InfrastructureReport>> = flowOf(inserted)

    override suspend fun findReport(ticketId: String): InfrastructureReport? =
        inserted.firstOrNull { it.ticketId == ticketId }

    override suspend fun ticketExists(ticketId: String): Boolean = ticketId in existingTickets

    override suspend fun insertReport(report: InfrastructureReport) {
        existingTickets += report.ticketId
        inserted += report
    }

    override suspend fun updateReport(report: InfrastructureReport) {
        val index = inserted.indexOfFirst { it.ticketId == report.ticketId }
        if (index != -1) {
            inserted[index] = report
        }
    }

    override fun observePendingReports(): Flow<List<InfrastructureReport>> = 
        flowOf(inserted.filter { it.status == ReportStatus.Submitted })

    override fun observeReportsByAuthority(authorityType: AuthorityType): Flow<List<InfrastructureReport>> = 
        flowOf(inserted.filter { it.assignedAuthority == authorityType })

    override suspend fun getAllActiveAuthorities(): List<AuthorityContact> = emptyList()

    override suspend fun getAuthorityByType(type: AuthorityType): AuthorityContact? = null

    override suspend fun saveAuthorityContact(authority: AuthorityContact) { }

    override fun observeReportActions(ticketId: String): Flow<List<ReportAction>> = flowOf(emptyList())

    override suspend fun insertReportAction(action: ReportAction) { }

    override fun observeEscalatedReports(): Flow<List<InfrastructureReport>> = 
        flowOf(inserted.filter { it.escalationLevel > 0 })
}
