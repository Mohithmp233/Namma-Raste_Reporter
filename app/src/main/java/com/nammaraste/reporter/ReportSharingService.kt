package com.nammaraste.reporter

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.nammaraste.reporter.data.InfrastructureReport
import com.nammaraste.reporter.data.ReportStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReportSharingService(private val context: Context) {
    
    fun shareReportWithAuthority(
        report: InfrastructureReport,
        authorityEmail: String? = null,
        authorityPhone: String? = null
    ) {
        val shareText = buildReportShareText(report)
        
        when {
            authorityEmail != null -> shareViaEmail(report, shareText, authorityEmail)
            authorityPhone != null -> shareViaSMS(report, shareText, authorityPhone)
            else -> shareGeneric(report, shareText)
        }
    }
    
    fun shareReportWithCitizens(
        report: InfrastructureReport,
        message: String = "Help us get this issue resolved!"
    ) {
        val shareText = """
            🚨 INFRASTRUCTURE ISSUE REPORTED 🚨
            
            $message
            
            📋 Ticket ID: ${report.ticketId}
            🎯 Issue: ${report.issueType.label}
            ⚠️ Severity: ${report.severity.label}
            📍 Location: ${report.latitude}, ${report.longitude}
            
            Reported by: ${report.reporterName}
            Status: ${report.status.label}
            
            #NammaRasteReporter #CivicTech #Infrastructure
        """.trimIndent()
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, "Infrastructure Issue: ${report.ticketId}")
        }
        
        context.startActivity(Intent.createChooser(shareIntent, "Share Report"))
    }
    
    fun escalateReportToHigherAuthority(
        report: InfrastructureReport,
        escalationReason: String,
        higherAuthorityContact: String
    ) {
        val escalationText = """
            🚨 ESCALATED INFRASTRUCTURE REPORT 🚨
            
            Original Ticket: ${report.ticketId}
            Issue Type: ${report.issueType.label}
            Severity: ${report.severity.label}
            Priority: ${report.priority.label}
            Escalation Level: ${report.escalationLevel + 1}
            
            Location: ${report.latitude}, ${report.longitude}
            Reported: ${report.timestampMillis}
            
            Escalation Reason: $escalationReason
            
            Previous Status: ${report.status.label}
            Assigned Authority: ${report.assignedAuthority?.label ?: "None"}
            
            Action Required: Immediate attention and resolution
        """.trimIndent()
        
        val emailIntent = Intent().apply {
            action = Intent.ACTION_SENDTO
            data = Uri.parse("mailto:$higherAuthorityContact")
            putExtra(Intent.EXTRA_SUBJECT, "ESCALATED: Infrastructure Report ${report.ticketId}")
            putExtra(Intent.EXTRA_TEXT, escalationText)
        }
        
        context.startActivity(Intent.createChooser(emailIntent, "Escalate Report"))
    }
    
    fun sendCitizenFeedback(
        report: InfrastructureReport,
        feedback: String,
        authorityContact: String? = null
    ) {
        val feedbackText = """
            📝 CITIZEN FEEDBACK RECEIVED 📝
            
            Ticket ID: ${report.ticketId}
            Issue: ${report.issueType.label}
            Status: ${report.status.label}
            
            Citizen Feedback:
            "$feedback"
            
            Reported by: ${report.reporterName}
            Contact: ${report.reporterPhone}
            
            Date: ${System.currentTimeMillis()}
        """.trimIndent()
        
        when {
            authorityContact != null -> {
                val emailIntent = Intent().apply {
                    action = Intent.ACTION_SENDTO
                    data = Uri.parse("mailto:$authorityContact")
                    putExtra(Intent.EXTRA_SUBJECT, "Citizen Feedback: ${report.ticketId}")
                    putExtra(Intent.EXTRA_TEXT, feedbackText)
                }
                context.startActivity(Intent.createChooser(emailIntent, "Send Feedback"))
            }
            else -> {
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, feedbackText)
                    putExtra(Intent.EXTRA_SUBJECT, "Feedback: ${report.ticketId}")
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Feedback"))
            }
        }
    }
    
    fun generateReportSummary(
        reports: List<InfrastructureReport>
    ): String {
        val pendingCount = reports.count { it.status == ReportStatus.Submitted }
        val inProgressCount = reports.count { it.status == ReportStatus.InProgress }
        val resolvedCount = reports.count { it.status == ReportStatus.Resolved }
        val escalatedCount = reports.count { it.status == ReportStatus.Escalated }
        
        return """
            📊 NAMMA RASTE REPORTER - DAILY SUMMARY 📊
            
            📈 Statistics:
            • Pending Reports: $pendingCount
            • In Progress: $inProgressCount
            • Resolved Today: $resolvedCount
            • Escalated: $escalatedCount
            • Total Reports: ${reports.size}
            
            🎯 Issue Breakdown:
            ${reports.groupBy { it.issueType }
                .map { (type, typeReports) -> 
                    "• ${type.label}: ${typeReports.size} reports"
                }
                .joinToString("\n")}
            
            ⚠️ Priority Breakdown:
            ${reports.groupBy { it.priority }
                .map { (priority, priorityReports) -> 
                    "• ${priority.label}: ${priorityReports.size} reports"
                }
                .joinToString("\n")}
            
            📍 Geographic Distribution:
            ${reports.groupBy { 
                    val lat = it.latitude.toInt()
                    val lon = it.longitude.toInt()
                    "Area ($lat°, $lon°)"
                }
                .map { (area, areaReports) -> 
                    "• $area: ${areaReports.size} reports"
                }
                .joinToString("\n")}
            
            Generated: ${System.currentTimeMillis()}
            #NammaRasteReporter #SmartCity #CivicTech
        """.trimIndent()
    }
    
    private fun buildReportShareText(report: InfrastructureReport): String {
        return """
            🚨 NEW INFRASTRUCTURE REPORT 🚨
            
            Ticket ID: ${report.ticketId}
            Issue Type: ${report.issueType.label}
            Severity: ${report.severity.label}
            Priority: ${report.priority.label}
            
            📍 Location Details:
            Latitude: ${report.latitude}
            Longitude: ${report.longitude}
            
            📝 Report Details:
            Reported by: ${report.reporterName}
            Contact: ${report.reporterPhone}
            Date: ${report.timestampMillis}
            
            📸 Image: Available
            Status: ${report.status.label}
            
            Action Required: Please review and assign appropriate authority
        """.trimIndent()
    }
    
    private fun shareViaEmail(
        report: InfrastructureReport,
        shareText: String,
        email: String
    ) {
        val emailIntent = Intent().apply {
            action = Intent.ACTION_SENDTO
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, "Infrastructure Report: ${report.ticketId}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        
        // Attach image if available
        try {
            val imageUri = Uri.parse(report.imageUri)
            emailIntent.putExtra(Intent.EXTRA_STREAM, imageUri)
            emailIntent.type = "image/*"
        } catch (e: Exception) {
            // Image attachment failed, continue without it
        }
        
        context.startActivity(Intent.createChooser(emailIntent, "Send Report to Authority"))
    }
    
    private fun shareViaSMS(
        report: InfrastructureReport,
        shareText: String,
        phone: String
    ) {
        val smsIntent = Intent().apply {
            action = Intent.ACTION_SENDTO
            data = Uri.parse("smsto:$phone")
            putExtra("sms_body", shareText)
        }
        
        context.startActivity(Intent.createChooser(smsIntent, "Send Report via SMS"))
    }
    
    private fun shareGeneric(
        report: InfrastructureReport,
        shareText: String
    ) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, "Infrastructure Report: ${report.ticketId}")
        }
        
        context.startActivity(Intent.createChooser(shareIntent, "Share Report"))
    }
}
