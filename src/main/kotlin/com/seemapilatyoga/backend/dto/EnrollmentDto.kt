package com.seemapilatyoga.backend.dto

import com.seemapilatyoga.backend.domain.EnrollmentStatus
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

// Request DTOs
data class EnrollmentRequestCreate(
    @field:NotNull(message = "Batch ID is required")
    val batchId: Long,

    @field:Size(max = 500, message = "Message cannot exceed 500 characters")
    val message: String? = null
)

data class EnrollmentRequestDecision(
    @field:NotNull(message = "Decision is required")
    val approve: Boolean,

    @field:Size(max = 500, message = "Reason cannot exceed 500 characters")
    val reason: String? = null
)

data class DirectEnrollmentRequest(
    @field:NotNull(message = "Student ID is required")
    val studentId: Long,

    @field:NotNull(message = "Batch ID is required")
    val batchId: Long
)

// Response DTOs
data class EnrollmentRequestResponse(
    val id: Long,
    val student: UserSummaryResponse,
    val batch: BatchSummaryResponse,
    val status: EnrollmentStatus,
    val requestedAt: LocalDateTime,
    val processedAt: LocalDateTime? = null,
    val processedBy: UserSummaryResponse? = null,
    val message: String? = null,
    val rejectionReason: String? = null
)

data class EnrollmentResponse(
    val batchId: Long,
    val batchName: String,
    val studentId: Long,
    val studentName: String,
    val enrolledAt: LocalDateTime,
    val status: String = "ENROLLED"
)

data class StudentEnrollmentSummary(
    val studentId: Long,
    val enrolledBatches: List<BatchSummaryResponse>,
    val pendingRequests: List<EnrollmentRequestResponse>,
    val totalEnrollments: Int,
    val totalPendingRequests: Int
)

data class BatchEnrollmentSummary(
    val batchId: Long,
    val batchName: String,
    val capacity: Int,
    val currentEnrollment: Int,
    val availableSpots: Int,
    val enrolledStudents: List<UserSummaryResponse>,
    val pendingRequests: List<EnrollmentRequestResponse>,
    val totalPendingRequests: Int
)
