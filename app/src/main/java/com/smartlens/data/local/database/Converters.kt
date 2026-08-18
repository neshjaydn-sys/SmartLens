package com.smartlens.data.local.database

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.smartlens.domain.models.*
import java.util.Date

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time

    @TypeConverter
    fun fromRiskLevel(value: String?): RiskLevel? = value?.let { RiskLevel.valueOf(it) }

    @TypeConverter
    fun riskLevelToString(riskLevel: RiskLevel?): String? = riskLevel?.name

    @TypeConverter
    fun fromVerificationStatus(value: String?): VerificationStatus? = value?.let { VerificationStatus.valueOf(it) }

    @TypeConverter
    fun verificationStatusToString(status: VerificationStatus?): String? = status?.name

    @TypeConverter
    fun fromList(value: String?): List<String>? = value?.split("|")?.filter { it.isNotEmpty() }

    @TypeConverter
    fun listToString(list: List<String>?): String? = list?.joinToString("|")

    @TypeConverter
    fun fromRiskSignals(value: String?): List<RiskSignal> {
        val listType = object : TypeToken<List<RiskSignal>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }

    @TypeConverter
    fun toRiskSignals(list: List<RiskSignal>): String = gson.toJson(list)

    @TypeConverter
    fun fromEvidence(value: String?): List<AnalysisEvidence> {
        val listType = object : TypeToken<List<AnalysisEvidence>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }

    @TypeConverter
    fun toEvidence(list: List<AnalysisEvidence>): String = gson.toJson(list)

    @TypeConverter
    fun fromRecommendations(value: String?): List<Recommendation> {
        val listType = object : TypeToken<List<Recommendation>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }

    @TypeConverter
    fun toRecommendations(list: List<Recommendation>): String = gson.toJson(list)
}
