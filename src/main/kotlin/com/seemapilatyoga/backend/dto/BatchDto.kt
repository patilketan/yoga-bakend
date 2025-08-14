package com.seemapilatyoga.backend.dto

import com.seemapilatyoga.backend.domain.BatchStatus
import com.seemapilatyoga.backend.domain.YogaLevel
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime
import java.time.LocalTime

// Request DTOs
data class BatchCreateRequest(
    @field:NotBlank(message = "Batch name is required")
    @field:Size(min = 3, max = 100, message = "Batch name must be between 3 and 100 characters")
    val name: String,

    @field:Size(max = 500, message = "Description cannot exceed 500 characters")
    val description: String? = null,

    val startTime: LocalTime,
    val endTime: LocalTime,

    @field:Min(value = 1, message = "Capacity must be at least 1")
    @field:Max(value = 50, message = "Capacity cannot exceed 50")
    val capacity: Int,

    val level: YogaLevel = YogaLevel.BEGINNER,
    val instructorId: Long
)

data class BatchUpdateRequest(
    val name: String? = null,
    val description: String? = null,
    val startTime: LocalTime? = null,
    val endTime: LocalTime? = null,
    val capacity: Int? = null,
    val status: BatchStatus? = null,
    val level: YogaLevel? = null
)

// Response DTOs
data class BatchResponse(
    val id: Long,
    val name: String,
    val description: String? = null,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val capacity: Int,
    val currentEnrollment: Int,
    val availableSpots: Int,
    val status: BatchStatus,
    val level: YogaLevel,
    val instructor: UserSummaryResponse,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class BatchSummaryResponse(
    val id: Long,
    val name: String,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val capacity: Int,
    val currentEnrollment: Int,
    val availableSpots: Int,
    val status: BatchStatus,
    val level: YogaLevel
)

data class BatchDetailResponse(
    val id: Long,
    val name: String,
    val description: String? = null,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val capacity: Int,
    val currentEnrollment: Int,
    val availableSpots: Int,
    val status: BatchStatus,
    val level: YogaLevel,
    val instructor: UserSummaryResponse,
    val enrolledStudents: List<UserSummaryResponse>,
    val pendingRequests: List<EnrollmentRequestResponse>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
