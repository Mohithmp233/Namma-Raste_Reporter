package com.nammaraste.reporter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nammaraste.reporter.data.*
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import coil.compose.rememberAsyncImagePainter
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorityDashboardScreen(
    authorityId: String,
    onBack: () -> Unit,
    onReportClick: (String) -> Unit
) {
    val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as NammaRasteApplication
    val viewModel: AuthorityViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = AuthorityViewModelFactory(app.authorityRepository)
    )
    
    val pendingReports by viewModel.pendingReports.collectAsStateWithLifecycle()
    val escalatedReports by viewModel.escalatedReports.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(0) }
    
    LaunchedEffect(Unit) {
        viewModel.loadAuthorities()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard - $authorityId") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Pending (${pendingReports.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Escalated (${escalatedReports.size})") }
                )
            }
            
            when (selectedTab) {
                0 -> PendingReportsList(
                    reports = pendingReports,
                    onReportClick = onReportClick,
                    onUpdateStatus = { ticketId, status, notes ->
                        viewModel.updateReportStatus(
                            ticketId = ticketId,
                            status = status,
                            authorityNotes = notes,
                            performedBy = authorityId,
                            onSuccess = {},
                            onError = {}
                        )
                    }
                )
                1 -> EscalatedReportsList(
                    reports = escalatedReports,
                    onReportClick = onReportClick,
                    onUpdateStatus = { ticketId, status, notes ->
                        viewModel.updateReportStatus(
                            ticketId = ticketId,
                            status = status,
                            authorityNotes = notes,
                            performedBy = authorityId,
                            onSuccess = {},
                            onError = {}
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun PendingReportsList(
    reports: List<InfrastructureReport>,
    onReportClick: (String) -> Unit,
    onUpdateStatus: (String, ReportStatus, String?) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Reports Pending Assignment",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        if (reports.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Assignment,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No pending reports",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(reports) { report ->
                AuthorityReportCard(report, onReportClick, onUpdateStatus)
            }
        }
    }
}

@Composable
private fun EscalatedReportsList(
    reports: List<InfrastructureReport>,
    onReportClick: (String) -> Unit,
    onUpdateStatus: (String, ReportStatus, String?) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Escalated Reports",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        if (reports.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.PriorityHigh,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No escalated reports",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(reports) { report ->
                AuthorityReportCard(report, onReportClick, onUpdateStatus, isEscalated = true)
            }
        }
    }
}

@Composable
private fun AuthorityReportCard(
    report: InfrastructureReport,
    onReportClick: (String) -> Unit,
    onUpdateStatus: (String, ReportStatus, String?) -> Unit,
    isEscalated: Boolean = false
) {
    var showStatusDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onReportClick(report.ticketId) },
        colors = CardDefaults.cardColors(
            containerColor = if (isEscalated) 
                MaterialTheme.colorScheme.errorContainer 
            else 
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = report.ticketId,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                if (isEscalated) {
                    AssistChip(
                        onClick = {},
                        label = { 
                            Text(
                                "Level ${report.escalationLevel}",
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.PriorityHigh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    )
                }
            }
            
            Text(
                text = "${report.issueType.label} • ${report.severity.label}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Text(
                text = "Priority: ${report.priority.label}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            
            Text(
                text = "Reported by: ${report.reporterName}",
                style = MaterialTheme.typography.bodySmall
            )
            
            Text(
                text = "Location: %.5f, %.5f".format(report.latitude, report.longitude),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            report.assignedAuthority?.let { authority ->
                AssistChip(
                    onClick = {},
                    label = { Text(authority.label) }
                )
            }
            
            if (report.imageUri.isNotBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(report.imageUri),
                    contentDescription = "Issue Photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(Color(0xFFE2E8F0), RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Button(
                onClick = { showStatusDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Update Status")
            }
        }
    }

    if (showStatusDialog) {
        StatusUpdateDialog(
            currentStatus = report.status,
            onDismiss = { showStatusDialog = false },
            onUpdate = { newStatus, notes ->
                onUpdateStatus(report.ticketId, newStatus, notes)
                showStatusDialog = false
            }
        )
    }
}

@Composable
fun StatusUpdateDialog(
    currentStatus: ReportStatus,
    onDismiss: () -> Unit,
    onUpdate: (ReportStatus, String?) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(currentStatus) }
    var notes by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Report Status") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportStatus.values().forEach { status ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStatus = status }
                    ) {
                        RadioButton(
                            selected = status == selectedStatus,
                            onClick = { selectedStatus = status }
                        )
                        Text(status.label, modifier = Modifier.padding(start = 8.dp))
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onUpdate(selectedStatus, notes.takeIf { it.isNotBlank() }) }) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailsScreen(
    ticketId: String,
    authorityId: String?,
    onBack: () -> Unit
) {
    val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as NammaRasteApplication
    val mainViewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = MainViewModelFactory(app.repository)
    )
    val authorityViewModel: AuthorityViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = AuthorityViewModelFactory(app.authorityRepository)
    )

    var report by remember { mutableStateOf<InfrastructureReport?>(null) }
    var showStatusDialog by remember { mutableStateOf(false) }

    LaunchedEffect(ticketId) {
        mainViewModel.findReport(ticketId) { result ->
            report = result
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (report == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Ticket ID: ${report!!.ticketId}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Issue: ${report!!.issueType.label}")
                        Text("Severity: ${report!!.severity.label}")
                        Text("Status: ${report!!.status.label}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("Reported by: ${report!!.reporterName}")
                        Text("Location: %.5f, %.5f".format(report!!.latitude, report!!.longitude))
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        if (report!!.imageUri.isNotBlank()) {
                            Image(
                                painter = rememberAsyncImagePainter(report!!.imageUri),
                                contentDescription = "Issue Photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .background(Color(0xFFE2E8F0), RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = { showStatusDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Update Status")
                        }
                    }
                }
            }
        }
    }

    if (showStatusDialog && report != null) {
        StatusUpdateDialog(
            currentStatus = report!!.status,
            onDismiss = { showStatusDialog = false },
            onUpdate = { newStatus, notes ->
                authorityViewModel.updateReportStatus(
                    ticketId = ticketId,
                    status = newStatus,
                    authorityNotes = notes,
                    performedBy = authorityId ?: "Authority User",
                    onSuccess = {
                        showStatusDialog = false
                        mainViewModel.findReport(ticketId) { result -> report = result }
                    },
                    onError = { /* Handle error */ }
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorityNotificationScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Icon(
                Icons.Default.Notifications,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Authority Notifications",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Real-time notifications for new reports and status updates",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AuthorityLoginScreen(
    onLogin: (String) -> Unit,
    onBack: () -> Unit
) {
    var authorityId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.AdminPanelSettings,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(16.dp))
            Text("Authority Login", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(32.dp))
            OutlinedTextField(
                value = authorityId,
                onValueChange = { authorityId = it },
                label = { Text("Authority ID") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { onLogin(authorityId) },
                enabled = authorityId.isNotBlank() && password.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login")
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onBack) {
                Text("Cancel")
            }
        }
    }
}
