package com.nammaraste.reporter

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.rememberAsyncImagePainter
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.nammaraste.reporter.data.InfrastructureReport
import com.nammaraste.reporter.data.IssueType
import com.nammaraste.reporter.data.Severity
import com.nammaraste.reporter.data.UserProfile
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as NammaRasteApplication
        setContent {
            NammaRasteTheme {
                val viewModel: MainViewModel = viewModel(
                    factory = MainViewModelFactory(app.repository)
                )
                NammaRasteApp(viewModel)
            }
        }
    }
}

private enum class Screen {
    Welcome,
    CitizenLogin,
    Dashboard,
    Camera,
    Tracker,
    Confirmation,
    AuthorityLogin,
    AuthorityDashboard,
    ReportDetails
}

@Composable
private fun NammaRasteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Color(0xFF0F766E),
            secondary = Color(0xFFB45309),
            tertiary = Color(0xFF2563EB),
            surface = Color(0xFFF8FAFC),
            background = Color(0xFFF8FAFC)
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NammaRasteApp(viewModel: MainViewModel) {
    val profile by viewModel.profile.collectAsState()
    val recentReports by viewModel.recentReports.collectAsState()
    var screen by remember { mutableStateOf(Screen.Welcome) }
    var isCitizenLoggedIn by remember { mutableStateOf(false) }
    var selectedIssue by remember { mutableStateOf(IssueType.Pothole) }
    var selectedSeverity by remember { mutableStateOf(Severity.Medium) }
    var capturedImage by remember { mutableStateOf<Uri?>(null) }
    var currentLocation by remember { mutableStateOf<Location?>(null) }
    var lastReport by remember { mutableStateOf<InfrastructureReport?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var selectedTicketId by remember { mutableStateOf<String?>(null) }
    var currentAuthorityId by remember { mutableStateOf<String?>(null) }

    if (!isCitizenLoggedIn && currentAuthorityId == null) {
        when (screen) {
            Screen.Welcome -> {
                WelcomeScreen(
                    onCitizenLoginClick = { screen = Screen.CitizenLogin },
                    onAuthorityLoginClick = { screen = Screen.AuthorityLogin }
                )
                return
            }
            Screen.CitizenLogin -> {
                CitizenLoginScreen(
                    existingProfile = profile,
                    onSave = { name, phone -> 
                        viewModel.saveProfile(name, phone)
                        isCitizenLoggedIn = true
                        screen = Screen.Dashboard
                    },
                    onBack = { screen = Screen.Welcome }
                )
                return
            }
            Screen.AuthorityLogin -> {
                AuthorityLoginScreen(
                    onLogin = { authorityId ->
                        currentAuthorityId = authorityId
                        screen = Screen.AuthorityDashboard
                    },
                    onBack = { screen = Screen.Welcome }
                )
                return
            }
            else -> {
                screen = Screen.Welcome
                return
            }
        }
    }

    if (screen == Screen.AuthorityDashboard || screen == Screen.ReportDetails) {
        when (screen) {
            Screen.AuthorityDashboard -> AuthorityDashboardScreen(
                authorityId = currentAuthorityId ?: "Unknown",
                onBack = { 
                    currentAuthorityId = null
                    screen = Screen.Welcome 
                },
                onReportClick = { ticketId ->
                    selectedTicketId = ticketId
                    screen = Screen.ReportDetails
                }
            )
            Screen.ReportDetails -> {
                selectedTicketId?.let { ticketId ->
                    ReportDetailsScreen(
                        ticketId = ticketId,
                        authorityId = currentAuthorityId,
                        onBack = { screen = Screen.AuthorityDashboard }
                    )
                } ?: run {
                    screen = Screen.AuthorityDashboard
                }
            }
            else -> {}
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Namma-Raste Reporter", fontWeight = FontWeight.Bold)
                        Text("Citizen infrastructure reporting", style = MaterialTheme.typography.labelMedium)
                    }
                },
                actions = {
                    if (screen == Screen.Dashboard) {
                        IconButton(onClick = {
                            isCitizenLoggedIn = false
                            screen = Screen.Welcome
                        }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (screen) {
                Screen.Dashboard -> DashboardScreen(
                    profile = profile!!,
                    recentReports = recentReports,
                    selectedIssue = selectedIssue,
                    selectedSeverity = selectedSeverity,
                    capturedImage = capturedImage,
                    currentLocation = currentLocation,
                    message = message,
                    onIssueChange = { selectedIssue = it },
                    onSeverityChange = { selectedSeverity = it },
                    onOpenCamera = { screen = Screen.Camera },
                    onLocationChange = {
                        currentLocation = it
                        message = if (it == null) "GPS location is required before submission." else null
                    },
                    onSubmit = {
                        val location = currentLocation
                        val image = capturedImage
                        if (image == null) {
                            message = "Capture a photo before submitting."
                        } else if (location == null) {
                            message = "GPS location is required before submission."
                        } else {
                            viewModel.submitReport(
                                issueType = selectedIssue,
                                severity = selectedSeverity,
                                latitude = location.latitude,
                                longitude = location.longitude,
                                imageUri = image.toString(),
                                profile = profile ?: UserProfile(name = "Unknown", phone = "0000000000"),
                                onComplete = {
                                    lastReport = it
                                    capturedImage = null
                                    currentLocation = null
                                    message = null
                                    screen = Screen.Confirmation
                                },
                                onError = { message = it }
                            )
                        }
                    },
                    onOpenTracker = { screen = Screen.Tracker }
                )

                Screen.Camera -> CameraCaptureScreen(
                    onBack = { screen = Screen.Dashboard },
                    onCaptured = {
                        capturedImage = it
                        screen = Screen.Dashboard
                    }
                )

                Screen.Tracker -> TrackerScreen(
                    onBack = { screen = Screen.Dashboard },
                    onSearch = viewModel::findReport
                )

                Screen.Confirmation -> ConfirmationScreen(
                    report = lastReport,
                    onNewReport = { screen = Screen.Dashboard },
                    onTrack = { screen = Screen.Tracker }
                )
                else -> {}
            }
        }
    }
}

@Composable
private fun WelcomeScreen(onCitizenLoginClick: () -> Unit, onAuthorityLoginClick: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Namma-Raste Reporter", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Select your portal to continue", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(32.dp))
            Button(onClick = onCitizenLoginClick, modifier = Modifier.fillMaxWidth()) {
                Text("Citizen Portal")
            }
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = onAuthorityLoginClick, modifier = Modifier.fillMaxWidth()) {
                Text("Authority Portal")
            }
        }
    }
}

@Composable
private fun CitizenLoginScreen(
    existingProfile: UserProfile?,
    onSave: (String, String) -> Unit, 
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(existingProfile?.name ?: "") }
    var phone by remember { mutableStateOf(existingProfile?.phone ?: "") }
    val canContinue = name.trim().length >= 2 && phone.trim().length >= 10

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Citizen Login", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Report potholes and broken streetlights in three quick steps.", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(28.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.filter(Char::isDigit).take(10) },
                label = { Text("Phone number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(20.dp))
            Button(
                enabled = canContinue,
                onClick = { onSave(name, phone) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue")
            }
            Spacer(Modifier.height(16.dp))
            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back")
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    profile: UserProfile,
    recentReports: List<InfrastructureReport>,
    selectedIssue: IssueType,
    selectedSeverity: Severity,
    capturedImage: Uri?,
    currentLocation: Location?,
    message: String?,
    onIssueChange: (IssueType) -> Unit,
    onSeverityChange: (Severity) -> Unit,
    onOpenCamera: () -> Unit,
    onLocationChange: (Location?) -> Unit,
    onSubmit: () -> Unit,
    onOpenTracker: () -> Unit
) {
    val context = LocalContext.current
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            fetchLocation(context, onLocationChange)
        } else {
            onLocationChange(null)
        }
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Namaskara, ${profile.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Create Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IssueChip(
                        selected = selectedIssue == IssueType.Pothole,
                        label = IssueType.Pothole.label,
                        icon = Icons.Default.ReportProblem,
                        onClick = { onIssueChange(IssueType.Pothole) }
                    )
                    IssueChip(
                        selected = selectedIssue == IssueType.BrokenStreetlight,
                        label = IssueType.BrokenStreetlight.label,
                        icon = Icons.Default.Lightbulb,
                        onClick = { onIssueChange(IssueType.BrokenStreetlight) }
                    )
                }

                Text("Severity", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Severity.entries.forEach { severity ->
                        FilterChip(
                            selected = selectedSeverity == severity,
                            onClick = { onSeverityChange(severity) },
                            label = { Text(severity.label) }
                        )
                    }
                }

                if (capturedImage != null) {
                    Image(
                        painter = rememberAsyncImagePainter(capturedImage),
                        contentDescription = "Captured infrastructure issue",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .background(Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onOpenCamera, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (capturedImage == null) "Capture" else "Retake")
                    }
                    OutlinedButton(
                        onClick = {
                            if (hasLocationPermission(context)) {
                                fetchLocation(context, onLocationChange)
                            } else {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (currentLocation == null) "Get GPS" else "GPS OK")
                    }
                }

                currentLocation?.let {
                    AssistChip(
                        onClick = {},
                        label = { Text("%.5f, %.5f".format(it.latitude, it.longitude)) },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) }
                    )
                }

                message?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) {
                    Text("Submit Report")
                }
            }
        }

        ElevatedButton(onClick = onOpenTracker, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Search, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Track Ticket Status")
        }

        if (recentReports.isNotEmpty()) {
            Text("Recent Local Tickets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            recentReports.take(3).forEach { report ->
                ReportSummaryCard(report)
            }
        }
    }
}

@Composable
private fun IssueChip(
    selected: Boolean,
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) }
    )
}

@Composable
private fun CameraCaptureScreen(onBack: () -> Unit, onCaptured: (Uri) -> Unit) {
    val context = LocalContext.current
    var hasCameraPermission by remember { mutableStateOf(hasCameraPermission(context)) }
    var error by remember { mutableStateOf<String?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasCameraPermission = it
        if (!it) error = "Camera permission is required to capture the report photo."
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) cameraLauncher.launch(Manifest.permission.CAMERA)
    }

    if (!hasCameraPermission) {
        PermissionMessage(
            title = "Camera access needed",
            message = error ?: "Grant camera permission to photograph the issue.",
            onBack = onBack
        )
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val imageCapture = remember { ImageCapture.Builder().build() }
    val executor = remember { Executors.newSingleThreadExecutor() }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener(
                    {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageCapture
                        )
                    },
                    ContextCompat.getMainExecutor(ctx)
                )
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    val photoFile = createImageFile(context)
                    val options = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                    imageCapture.takePicture(
                        options,
                        executor,
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    photoFile
                                )
                                ContextCompat.getMainExecutor(context).execute { onCaptured(uri) }
                            }

                            override fun onError(exception: ImageCaptureException) {
                                ContextCompat.getMainExecutor(context).execute {
                                    error = exception.message ?: "Could not save photo."
                                }
                            }
                        }
                    )
                }
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Capture")
            }
        }

        error?.let {
            Text(
                text = it,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
                    .background(Color(0xAA991B1B), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun PermissionMessage(title: String, message: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(message)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onBack) {
            Text("Back")
        }
    }
}

@Composable
private fun ConfirmationScreen(report: InfrastructureReport?, onNewReport: () -> Unit, onTrack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(72.dp))
        Text("Report Submitted", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        if (report != null) {
            ReportSummaryCard(report)
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onTrack, modifier = Modifier.fillMaxWidth()) {
            Text("Track Status")
        }
        OutlinedButton(onClick = onNewReport, modifier = Modifier.fillMaxWidth()) {
            Text("Create Another Report")
        }
    }
}

@Composable
private fun TrackerScreen(
    onBack: () -> Unit,
    onSearch: (String, (InfrastructureReport?) -> Unit) -> Unit
) {
    var ticketId by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<InfrastructureReport?>(null) }
    var searched by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Status Tracker", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = ticketId,
            onValueChange = { ticketId = it.uppercase() },
            label = { Text("Ticket ID") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Button(
            onClick = {
                searched = true
                onSearch(ticketId) { result = it }
            },
            enabled = ticketId.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Search, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Find Ticket")
        }
        if (result != null) {
            ReportSummaryCard(result!!)
        } else if (searched) {
            Text("No local report found for this Ticket ID.", color = MaterialTheme.colorScheme.error)
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Report")
        }
    }
}

@Composable
private fun ReportSummaryCard(report: InfrastructureReport) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(report.ticketId, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("${report.issueType.label} • ${report.severity.label} severity")
            Text("Status: ${report.status.label}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            Text("GPS: %.5f, %.5f".format(report.latitude, report.longitude))
            Text("Time: ${formatTimestamp(report.timestampMillis)}")
        }
    }
}

private fun hasCameraPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}

private fun fetchLocation(context: Context, onLocation: (Location?) -> Unit) {
    if (!hasLocationPermission(context)) {
        onLocation(null)
        return
    }
    val client = LocationServices.getFusedLocationProviderClient(context)
    try {
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { onLocation(it) }
            .addOnFailureListener { onLocation(null) }
    } catch (_: SecurityException) {
        onLocation(null)
    }
}

private fun createImageFile(context: Context): File {
    val dir = File(context.filesDir, "reports").apply { mkdirs() }
    return File(dir, "report-${System.currentTimeMillis()}.jpg")
}

private fun formatTimestamp(timestampMillis: Long): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(timestampMillis))
