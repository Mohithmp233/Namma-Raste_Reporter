package com.nammaraste.reporter.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class IssueType(val label: String) {
    Pothole("Pothole"),
    BrokenStreetlight("Broken Streetlight")
}

enum class Severity(val label: String) {
    Low("Low"),
    Medium("Medium"),
    High("High")
}

enum class ReportStatus(val label: String) {
    Submitted("Submitted"),
    UnderReview("Under Review"),
    Assigned("Assigned"),
    InProgress("In Progress"),
    Resolved("Resolved"),
    Escalated("Escalated"),
    Rejected("Rejected")
}

enum class AuthorityType(val label: String) {
    Municipal("Municipal Corporation"),
    PWD("Public Works Department"),
    Electricity("Electricity Department"),
    Water("Water Department"),
    Traffic("Traffic Police")
}

enum class Priority(val label: String, val level: Int) {
    Low("Low", 1),
    Medium("Medium", 2),
    High("High", 3),
    Critical("Critical", 4)
}

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val phone: String
)

@Entity(tableName = "infrastructure_reports")
data class InfrastructureReport(
    @PrimaryKey val ticketId: String,
    val issueType: IssueType,
    val severity: Severity,
    val priority: Priority = Priority.Medium,
    val latitude: Double,
    val longitude: Double,
    val timestampMillis: Long,
    val imageUri: String,
    val status: ReportStatus,
    val reporterName: String,
    val reporterPhone: String,
    val assignedAuthority: AuthorityType? = null,
    val authorityAssignedAt: Long? = null,
    val estimatedResolutionDate: Long? = null,
    val actualResolutionDate: Long? = null,
    val authorityNotes: String? = null,
    val citizenFeedback: String? = null,
    val escalationLevel: Int = 0
)

@Entity(tableName = "authority_contacts")
data class AuthorityContact(
    @PrimaryKey val id: Int,
    val authorityType: AuthorityType,
    val departmentName: String,
    val contactEmail: String,
    val contactPhone: String,
    val jurisdictionArea: String,
    val isActive: Boolean = true
)

@Entity(tableName = "report_actions")
data class ReportAction(
    @PrimaryKey val id: String,
    val ticketId: String,
    val actionType: ActionType,
    val performedBy: String, // Authority name or "System"
    val timestampMillis: Long,
    val description: String,
    val imageUri: String? = null
)

enum class ActionType(val label: String) {
    ReportSubmitted("Report Submitted"),
    AuthorityNotified("Authority Notified"),
    AuthorityAssigned("Authority Assigned"),
    WorkStarted("Work Started"),
    WorkCompleted("Work Completed"),
    InspectionScheduled("Inspection Scheduled"),
    Escalated("Escalated"),
    CitizenFeedback("Citizen Feedback Added")
}
