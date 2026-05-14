package com.nammaraste.reporter.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Query("SELECT * FROM user_profiles WHERE id = 1")
    fun observeUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfile)

    @Query("SELECT * FROM infrastructure_reports ORDER BY timestampMillis DESC")
    fun observeReports(): Flow<List<InfrastructureReport>>

    @Query("SELECT * FROM infrastructure_reports WHERE ticketId = :ticketId LIMIT 1")
    suspend fun findReport(ticketId: String): InfrastructureReport?

    @Query("SELECT EXISTS(SELECT 1 FROM infrastructure_reports WHERE ticketId = :ticketId)")
    suspend fun ticketExists(ticketId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReport(report: InfrastructureReport)

    @Update
    suspend fun updateReport(report: InfrastructureReport)

    @Query("SELECT * FROM infrastructure_reports WHERE status = 'Submitted' ORDER BY timestampMillis DESC")
    fun observePendingReports(): Flow<List<InfrastructureReport>>

    @Query("SELECT * FROM infrastructure_reports WHERE assignedAuthority = :authorityType ORDER BY timestampMillis DESC")
    fun observeReportsByAuthority(authorityType: AuthorityType): Flow<List<InfrastructureReport>>

    @Query("SELECT * FROM authority_contacts WHERE isActive = 1")
    suspend fun getAllActiveAuthorities(): List<AuthorityContact>

    @Query("SELECT * FROM authority_contacts WHERE authorityType = :type AND isActive = 1")
    suspend fun getAuthorityByType(type: AuthorityType): AuthorityContact?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAuthorityContact(authority: AuthorityContact)

    @Query("SELECT * FROM report_actions WHERE ticketId = :ticketId ORDER BY timestampMillis DESC")
    fun observeReportActions(ticketId: String): Flow<List<ReportAction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReportAction(action: ReportAction)

    @Query("SELECT * FROM infrastructure_reports WHERE escalationLevel > 0 ORDER BY escalationLevel DESC, timestampMillis DESC")
    fun observeEscalatedReports(): Flow<List<InfrastructureReport>>
}
