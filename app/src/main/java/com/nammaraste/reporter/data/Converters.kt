package com.nammaraste.reporter.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun toIssueType(value: String): IssueType = IssueType.valueOf(value)

    @TypeConverter
    fun fromIssueType(value: IssueType): String = value.name

    @TypeConverter
    fun toSeverity(value: String): Severity = Severity.valueOf(value)

    @TypeConverter
    fun fromSeverity(value: Severity): String = value.name

    @TypeConverter
    fun toReportStatus(value: String): ReportStatus = ReportStatus.valueOf(value)

    @TypeConverter
    fun fromReportStatus(value: ReportStatus): String = value.name

    @TypeConverter
    fun toAuthorityType(value: String): AuthorityType = AuthorityType.valueOf(value)

    @TypeConverter
    fun fromAuthorityType(value: AuthorityType): String = value.name

    @TypeConverter
    fun toPriority(value: String): Priority = Priority.valueOf(value)

    @TypeConverter
    fun fromPriority(value: Priority): String = value.name

    @TypeConverter
    fun toActionType(value: String): ActionType = ActionType.valueOf(value)

    @TypeConverter
    fun fromActionType(value: ActionType): String = value.name
}
