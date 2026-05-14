package com.nammaraste.reporter.data

import kotlinx.coroutines.flow.Flow

class ReportRepository(
    private val dao: ReportDao,
    private val ticketIdGenerator: TicketIdGenerator = TicketIdGenerator()
) {
    fun observeUserProfile(): Flow<UserProfile?> = dao.observeUserProfile()

    fun observeReports(): Flow<List<InfrastructureReport>> = dao.observeReports()

    suspend fun saveUserProfile(name: String, phone: String) {
        dao.saveUserProfile(UserProfile(name = name.trim(), phone = phone.trim()))
    }

    suspend fun findReport(ticketId: String): InfrastructureReport? =
        dao.findReport(ticketId.trim().uppercase())

    suspend fun createReport(
        issueType: IssueType,
        severity: Severity,
        latitude: Double,
        longitude: Double,
        imageUri: String,
        profile: UserProfile,
        nowMillis: Long = System.currentTimeMillis()
    ): InfrastructureReport {
        val ticketId = nextUniqueTicketId()
        val report = InfrastructureReport(
            ticketId = ticketId,
            issueType = issueType,
            severity = severity,
            latitude = latitude,
            longitude = longitude,
            timestampMillis = nowMillis,
            imageUri = imageUri,
            status = ReportStatus.Submitted,
            reporterName = profile.name,
            reporterPhone = profile.phone
        )
        dao.insertReport(report)
        return report
    }

    private suspend fun nextUniqueTicketId(): String {
        repeat(10) {
            val candidate = ticketIdGenerator.generate()
            if (!dao.ticketExists(candidate)) return candidate
        }
        error("Unable to generate a unique Ticket ID")
    }
}
