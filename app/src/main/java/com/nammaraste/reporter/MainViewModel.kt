package com.nammaraste.reporter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nammaraste.reporter.data.InfrastructureReport
import com.nammaraste.reporter.data.IssueType
import com.nammaraste.reporter.data.ReportRepository
import com.nammaraste.reporter.data.Severity
import com.nammaraste.reporter.data.UserProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: ReportRepository) : ViewModel() {
    val profile: StateFlow<UserProfile?> = repository.observeUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val recentReports: StateFlow<List<InfrastructureReport>> = repository.observeReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveProfile(name: String, phone: String) {
        viewModelScope.launch {
            repository.saveUserProfile(name, phone)
        }
    }

    fun submitReport(
        issueType: IssueType,
        severity: Severity,
        latitude: Double,
        longitude: Double,
        imageUri: String,
        profile: UserProfile,
        onComplete: (InfrastructureReport) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                repository.createReport(
                    issueType = issueType,
                    severity = severity,
                    latitude = latitude,
                    longitude = longitude,
                    imageUri = imageUri,
                    profile = profile
                )
            }.onSuccess(onComplete)
                .onFailure { onError(it.message ?: "Could not submit report") }
        }
    }

    fun findReport(
        ticketId: String,
        onComplete: (InfrastructureReport?) -> Unit
    ) {
        viewModelScope.launch {
            onComplete(repository.findReport(ticketId))
        }
    }
}

class MainViewModelFactory(
    private val repository: ReportRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(repository) as T
    }
}
