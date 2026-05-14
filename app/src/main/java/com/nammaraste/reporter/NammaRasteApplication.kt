package com.nammaraste.reporter

import android.app.Application
import com.nammaraste.reporter.data.AppDatabase
import com.nammaraste.reporter.data.ReportRepository
import com.nammaraste.reporter.data.AuthorityRepository

class NammaRasteApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val repository: ReportRepository by lazy { ReportRepository(database.reportDao()) }
    val authorityRepository: AuthorityRepository by lazy { AuthorityRepository(database.reportDao()) }
}
