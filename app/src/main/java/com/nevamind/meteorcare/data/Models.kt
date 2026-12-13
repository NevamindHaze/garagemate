package com.nevamind.meteorcare.data

import kotlinx.serialization.Serializable

/** A recorded odometer reading (km) on a given day. */
@Serializable
data class OdometerReading(
    val id: String,
    val epochDay: Long,
    val km: Int,
)

/** A completed service: the odometer and date it happened, plus an optional note. */
@Serializable
data class ServiceRecord(
    val id: String,
    val epochDay: Long,
    val km: Int,
    val note: String = "",
)

/**
 * Service schedule, Royal Enfield Meteor 350 defaults.
 * Dealer visits: first at [firstServiceKm] / [firstServiceDays], then every
 * [stepKm] / [intervalMonths]. All editable so you can match your own manual.
 */
@Serializable
data class Schedule(
    val firstServiceKm: Int = 500,
    val stepKm: Int = 5000,
    val firstServiceDays: Int = 45,
    val intervalMonths: Int = 6,
)

/** Everything the app stores, persisted as one JSON file on the device. */
@Serializable
data class AppData(
    val purchaseEpochDay: Long? = null,
    /**
     * Lifetime km ridden before the current odometer. 0 normally; set it after a
     * cluster/odometer reset so lifetime km = this baseline + the dash reading.
     * Readings and services are always stored as the raw dash value.
     */
    val odometerBaselineKm: Int = 0,
    val readings: List<OdometerReading> = emptyList(),
    val services: List<ServiceRecord> = emptyList(),
    val schedule: Schedule = Schedule(),
)
