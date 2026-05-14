package com.nammaraste.reporter.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReportDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var dao: ReportDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.reportDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndFindReportByTicketId() = runTest {
        val report = InfrastructureReport(
            ticketId = "NRR-20260425-101530-AB12",
            issueType = IssueType.BrokenStreetlight,
            severity = Severity.Medium,
            latitude = 12.9716,
            longitude = 77.5946,
            timestampMillis = 1_776_000_000_000,
            imageUri = "content://report.jpg",
            status = ReportStatus.Submitted,
            reporterName = "Asha",
            reporterPhone = "9876543210"
        )

        dao.insertReport(report)

        assertThat(dao.findReport("NRR-20260425-101530-AB12")).isEqualTo(report)
    }
}
