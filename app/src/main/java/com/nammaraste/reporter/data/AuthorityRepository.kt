package com.nammaraste.reporter.data

import kotlinx.coroutines.flow.Flow

class AuthorityRepository(
    private val dao: ReportDao
) {
    fun observePendingReports(): Flow<List<InfrastructureReport>> = dao.observePendingReports()
    
    fun observeReportsByAuthority(authorityType: AuthorityType): Flow<List<InfrastructureReport>> = 
        dao.observeReportsByAuthority(authorityType)
    
    fun observeEscalatedReports(): Flow<List<InfrastructureReport>> = dao.observeEscalatedReports()
    
    suspend fun getAllAuthorities(): List<AuthorityContact> = dao.getAllActiveAuthorities()
    
    suspend fun getAuthorityByType(type: AuthorityType): AuthorityContact? = dao.getAuthorityByType(type)
    
    suspend fun assignReportToAuthority(
        ticketId: String,
        authorityType: AuthorityType,
        assignedBy: String
    ): Boolean {
        return try {
            val report = dao.findReport(ticketId)
            if (report != null) {
                val updatedReport = report.copy(
                    assignedAuthority = authorityType,
                    authorityAssignedAt = System.currentTimeMillis(),
                    status = ReportStatus.Assigned,
                    estimatedResolutionDate = calculateEstimatedResolutionDate(report.priority)
                )
                dao.updateReport(updatedReport)
                
                // Log the assignment action
                val action = ReportAction(
                    id = "${ticketId}_${System.currentTimeMillis()}",
                    ticketId = ticketId,
                    actionType = ActionType.AuthorityAssigned,
                    performedBy = assignedBy,
                    timestampMillis = System.currentTimeMillis(),
                    description = "Report assigned to ${authorityType.label}"
                )
                dao.insertReportAction(action)
                
                // Notify authority (in real implementation, this would send email/SMS)
                notifyAuthority(report, authorityType)
                
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun updateReportStatus(
        ticketId: String,
        status: ReportStatus,
        authorityNotes: String? = null,
        performedBy: String
    ): Boolean {
        return try {
            val report = dao.findReport(ticketId)
            if (report != null) {
                val updatedReport = report.copy(
                    status = status,
                    authorityNotes = authorityNotes,
                    actualResolutionDate = if (status == ReportStatus.Resolved) System.currentTimeMillis() else null
                )
                dao.updateReport(updatedReport)
                
                // Log the status update action
                val action = ReportAction(
                    id = "${ticketId}_${System.currentTimeMillis()}",
                    ticketId = ticketId,
                    actionType = when (status) {
                        ReportStatus.InProgress -> ActionType.WorkStarted
                        ReportStatus.Resolved -> ActionType.WorkCompleted
                        ReportStatus.UnderReview -> ActionType.InspectionScheduled
                        ReportStatus.Escalated -> ActionType.Escalated
                        else -> ActionType.AuthorityAssigned
                    },
                    performedBy = performedBy,
                    timestampMillis = System.currentTimeMillis(),
                    description = "Status updated to ${status.label}${authorityNotes?.let { ": $it" } ?: ""}"
                )
                dao.insertReportAction(action)
                
                // Notify citizen about status update
                notifyCitizen(report, status)
                
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun escalateReport(
        ticketId: String,
        reason: String,
        escalatedBy: String
    ): Boolean {
        return try {
            val report = dao.findReport(ticketId)
            if (report != null) {
                val updatedReport = report.copy(
                    status = ReportStatus.Escalated,
                    escalationLevel = report.escalationLevel + 1,
                    priority = if (report.priority.level < Priority.Critical.level) {
                        Priority.values().find { it.level == report.priority.level + 1 } ?: report.priority
                    } else report.priority
                )
                dao.updateReport(updatedReport)
                
                // Log the escalation action
                val action = ReportAction(
                    id = "${ticketId}_${System.currentTimeMillis()}",
                    ticketId = ticketId,
                    actionType = ActionType.Escalated,
                    performedBy = escalatedBy,
                    timestampMillis = System.currentTimeMillis(),
                    description = "Report escalated: $reason"
                )
                dao.insertReportAction(action)
                
                // Notify higher authority
                notifyHigherAuthority(report, reason)
                
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun addCitizenFeedback(
        ticketId: String,
        feedback: String
    ): Boolean {
        return try {
            val report = dao.findReport(ticketId)
            if (report != null) {
                val updatedReport = report.copy(
                    citizenFeedback = feedback
                )
                dao.updateReport(updatedReport)
                
                // Log the feedback action
                val action = ReportAction(
                    id = "${ticketId}_${System.currentTimeMillis()}",
                    ticketId = ticketId,
                    actionType = ActionType.CitizenFeedback,
                    performedBy = report.reporterName,
                    timestampMillis = System.currentTimeMillis(),
                    description = "Citizen feedback: $feedback"
                )
                dao.insertReportAction(action)
                
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
    
    fun observeReportActions(ticketId: String): Flow<List<ReportAction>> = 
        dao.observeReportActions(ticketId)
    
    private fun calculateEstimatedResolutionDate(priority: Priority): Long {
        val days = when (priority) {
            Priority.Low -> 14L
            Priority.Medium -> 7L
            Priority.High -> 3L
            Priority.Critical -> 1L
        }
        return System.currentTimeMillis() + (days * 24 * 60 * 60 * 1000)
    }
    
    private suspend fun notifyAuthority(report: InfrastructureReport, authorityType: AuthorityType) {
        // In real implementation, this would send email/SMS to authority
        val authority = dao.getAuthorityByType(authorityType)
        // Send notification logic here
    }
    
    private suspend fun notifyCitizen(report: InfrastructureReport, status: ReportStatus) {
        // In real implementation, this would send SMS/push notification to citizen
        // Send notification logic here
    }
    
    private suspend fun notifyHigherAuthority(report: InfrastructureReport, reason: String) {
        // In real implementation, this would notify higher authority
        // Send escalation notification logic here
    }
}
