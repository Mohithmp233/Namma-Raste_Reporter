package com.nammaraste.reporter

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.nammaraste.reporter.data.*

@SuppressLint("MissingPermission", "NotificationPermission")
class NotificationService(private val context: Context) {
    
    companion object {
        private const val CHANNEL_ID = "namma_raste_notifications"
        private const val CHANNEL_NAME = "Namma Raste Reporter"
        private const val CHANNEL_DESCRIPTION = "Infrastructure report notifications"
    }
    
    init {
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun notifyNewReport(report: InfrastructureReport) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("ticket_id", report.ticketId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, 
            report.ticketId.hashCode(), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("New Infrastructure Report")
            .setContentText("${report.issueType.label} reported by ${report.reporterName}")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Ticket: ${report.ticketId}\n" +
                        "Issue: ${report.issueType.label}\n" +
                        "Severity: ${report.severity.label}\n" +
                        "Location: ${report.latitude}, ${report.longitude}"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                android.R.drawable.ic_menu_send,
                "Assign",
                createAssignIntent(report.ticketId)
            )
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify(report.ticketId.hashCode(), notification)
        }
    }
    
    fun notifyStatusUpdate(report: InfrastructureReport, newStatus: ReportStatus) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("ticket_id", report.ticketId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, 
            report.ticketId.hashCode(), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Report Status Updated")
            .setContentText("${report.ticketId} is now ${newStatus.label}")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Ticket: ${report.ticketId}\n" +
                        "New Status: ${newStatus.label}\n" +
                        "Issue: ${report.issueType.label}\n" +
                        "Reporter: ${report.reporterName}"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify("status_${report.ticketId}".hashCode(), notification)
        }
    }
    
    fun notifyEscalation(report: InfrastructureReport, escalationReason: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("ticket_id", report.ticketId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, 
            report.ticketId.hashCode(), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Report Escalated")
            .setContentText("${report.ticketId} escalated to level ${report.escalationLevel}")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Ticket: ${report.ticketId}\n" +
                        "Escalated to Level: ${report.escalationLevel}\n" +
                        "Reason: $escalationReason\n" +
                        "Issue: ${report.issueType.label}\n" +
                        "Priority: ${report.priority.label}"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify("escalation_${report.ticketId}".hashCode(), notification)
        }
    }
    
    fun notifyCitizenFeedback(report: InfrastructureReport, feedback: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle("Citizen Feedback Received")
            .setContentText("New feedback for ${report.ticketId}")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Ticket: ${report.ticketId}\n" +
                        "Feedback: $feedback\n" +
                        "From: ${report.reporterName}\n" +
                        "Issue: ${report.issueType.label}"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify("feedback_${report.ticketId}".hashCode(), notification)
        }
    }
    
    fun notifyResolution(report: InfrastructureReport) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("ticket_id", report.ticketId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, 
            report.ticketId.hashCode(), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_save)
            .setContentTitle("Issue Resolved!")
            .setContentText("${report.ticketId} has been marked as resolved")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Ticket: ${report.ticketId}\n" +
                        "Status: Resolved ✅\n" +
                        "Issue: ${report.issueType.label}\n" +
                        "Reporter: ${report.reporterName}\n" +
                        "Thank you for your patience!"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                android.R.drawable.ic_menu_edit,
                "Provide Feedback",
                createFeedbackIntent(report.ticketId)
            )
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify("resolved_${report.ticketId}".hashCode(), notification)
        }
    }
    
    fun notifyDailySummary(pendingCount: Int, resolvedCount: Int, escalatedCount: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Daily Report Summary")
            .setContentText("$pendingCount pending, $resolvedCount resolved, $escalatedCount escalated")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("📊 Daily Summary:\n" +
                        "📝 Pending Reports: $pendingCount\n" +
                        "✅ Resolved Today: $resolvedCount\n" +
                        "🚨 Escalated: $escalatedCount\n" +
                        "\nTap to view authority dashboard"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(createDashboardIntent())
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify("daily_summary".hashCode(), notification)
        }
    }
    
    private fun createAssignIntent(ticketId: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("action", "assign")
            putExtra("ticket_id", ticketId)
        }
        
        return PendingIntent.getActivity(
            context, 
            "assign_$ticketId".hashCode(), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
    
    private fun createFeedbackIntent(ticketId: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("action", "feedback")
            putExtra("ticket_id", ticketId)
        }
        
        return PendingIntent.getActivity(
            context, 
            "feedback_$ticketId".hashCode(), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
    
    private fun createDashboardIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("action", "authority_dashboard")
        }
        
        return PendingIntent.getActivity(
            context, 
            "dashboard".hashCode(), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
