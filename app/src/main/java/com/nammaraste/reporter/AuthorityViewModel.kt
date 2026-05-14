package com.nammaraste.reporter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nammaraste.reporter.data.ActionType
import com.nammaraste.reporter.data.AuthorityContact
import com.nammaraste.reporter.data.AuthorityRepository
import com.nammaraste.reporter.data.AuthorityType
import com.nammaraste.reporter.data.InfrastructureReport
import com.nammaraste.reporter.data.ReportAction
import com.nammaraste.reporter.data.ReportStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthorityViewModel(private val repository: AuthorityRepository) : ViewModel() {
    
    val pendingReports: StateFlow<List<InfrastructureReport>> = repository.observePendingReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    
    val escalatedReports: StateFlow<List<InfrastructureReport>> = repository.observeEscalatedReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    
    private val _currentAuthorityReports = MutableStateFlow<List<InfrastructureReport>>(emptyList())
    val currentAuthorityReports: StateFlow<List<InfrastructureReport>> = _currentAuthorityReports
    
    private val _reportActions = MutableStateFlow<List<ReportAction>>(emptyList())
    val reportActions: StateFlow<List<ReportAction>> = _reportActions
    
    private val _authorities = MutableStateFlow<List<AuthorityContact>>(emptyList())
    val authorities: StateFlow<List<AuthorityContact>> = _authorities
    
    fun loadReportsByAuthority(authorityType: AuthorityType) {
        viewModelScope.launch {
            repository.observeReportsByAuthority(authorityType)
                .collect { _currentAuthorityReports.value = it }
        }
    }
    
    fun loadReportActions(ticketId: String) {
        viewModelScope.launch {
            repository.observeReportActions(ticketId)
                .collect { _reportActions.value = it }
        }
    }
    
    fun loadAuthorities() {
        viewModelScope.launch {
            _authorities.value = repository.getAllAuthorities()
        }
    }
    
    fun assignReportToAuthority(
        ticketId: String,
        authorityType: AuthorityType,
        assignedBy: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val success = repository.assignReportToAuthority(ticketId, authorityType, assignedBy)
            if (success) {
                onSuccess()
            } else {
                onError("Failed to assign report to authority")
            }
        }
    }
    
    fun updateReportStatus(
        ticketId: String,
        status: ReportStatus,
        authorityNotes: String? = null,
        performedBy: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val success = repository.updateReportStatus(ticketId, status, authorityNotes, performedBy)
            if (success) {
                onSuccess()
            } else {
                onError("Failed to update report status")
            }
        }
    }
    
    fun escalateReport(
        ticketId: String,
        reason: String,
        escalatedBy: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val success = repository.escalateReport(ticketId, reason, escalatedBy)
            if (success) {
                onSuccess()
            } else {
                onError("Failed to escalate report")
            }
        }
    }
    
    fun addCitizenFeedback(
        ticketId: String,
        feedback: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val success = repository.addCitizenFeedback(ticketId, feedback)
            if (success) {
                onSuccess()
            } else {
                onError("Failed to add citizen feedback")
            }
        }
    }
}

class AuthorityViewModelFactory(
    private val repository: AuthorityRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthorityViewModel(repository) as T
    }
}
