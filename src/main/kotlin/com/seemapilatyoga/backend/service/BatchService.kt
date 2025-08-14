package com.seemapilatyoga.backend.service

import com.seemapilatyoga.backend.domain.Batch
import com.seemapilatyoga.backend.domain.BatchStatus
import com.seemapilatyoga.backend.dto.*
import com.seemapilatyoga.backend.repository.BatchRepository
import com.seemapilatyoga.backend.repository.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class BatchService(
    private val batchRepository: BatchRepository,
    private val userRepository: UserRepository,
    private val userService: UserService
) {

    @Transactional(readOnly = true)
    fun getAllBatches(): List<BatchResponse> {
        return batchRepository.findAll().map { it.toBatchResponse() }
    }

    @Transactional(readOnly = true)
    fun getActiveBatches(): List<BatchResponse> {
        return batchRepository.findActiveBatchesOrderByStartTime()
            .map { it.toBatchResponse() }
    }

    @Transactional(readOnly = true)
    fun getAvailableBatches(): List<BatchResponse> {
        return batchRepository.findAvailableBatches()
            .map { it.toBatchResponse() }
    }

    @Transactional(readOnly = true)
    fun getBatchById(id: Long): BatchResponse {
        val batch = batchRepository.findByIdOrNull(id)
            ?: throw RuntimeException("Batch not found with id: $id")
        return batch.toBatchResponse()
    }

    @Transactional(readOnly = true)
    fun getBatchWithDetails(id: Long): BatchDetailResponse {
        val batch = batchRepository.findByIdWithStudents(id).orElseThrow {
            RuntimeException("Batch not found with id: $id")
        }
        return batch.toBatchDetailResponse()
    }

    @Transactional(readOnly = true)
    fun getBatchesByInstructor(instructorId: Long): List<BatchResponse> {
        val instructor = userRepository.findByIdOrNull(instructorId)
            ?: throw RuntimeException("Instructor not found with id: $instructorId")
        
        return batchRepository.findByInstructor(instructor)
            .map { it.toBatchResponse() }
    }

    fun createBatch(request: BatchCreateRequest): BatchResponse {
        // Validate instructor exists
        val instructor = userRepository.findByIdOrNull(request.instructorId)
            ?: throw RuntimeException("Instructor not found with id: ${request.instructorId}")

        // Check if batch name already exists
        if (batchRepository.existsByName(request.name)) {
            throw RuntimeException("Batch with name '${request.name}' already exists")
        }

        // Validate time range
        if (request.startTime >= request.endTime) {
            throw RuntimeException("Start time must be before end time")
        }

        val batch = Batch(
            name = request.name,
            description = request.description,
            startTime = request.startTime,
            endTime = request.endTime,
            capacity = request.capacity,
            level = request.level,
            instructor = instructor
        )

        val savedBatch = batchRepository.save(batch)
        return savedBatch.toBatchResponse()
    }

    fun updateBatch(id: Long, request: BatchUpdateRequest): BatchResponse {
        val batch = batchRepository.findByIdOrNull(id)
            ?: throw RuntimeException("Batch not found with id: $id")

        // Validate new capacity doesn't conflict with current enrollments
        if (request.capacity != null && request.capacity < batch.getCurrentEnrollmentCount()) {
            throw RuntimeException("Cannot reduce capacity below current enrollment count (${batch.getCurrentEnrollmentCount()})")
        }

        // Validate time range if both start and end times are provided
        val newStartTime = request.startTime ?: batch.startTime
        val newEndTime = request.endTime ?: batch.endTime
        if (newStartTime >= newEndTime) {
            throw RuntimeException("Start time must be before end time")
        }

        val updatedBatch = batch.copy(
            name = request.name ?: batch.name,
            description = request.description ?: batch.description,
            startTime = newStartTime,
            endTime = newEndTime,
            capacity = request.capacity ?: batch.capacity,
            status = request.status ?: batch.status,
            level = request.level ?: batch.level,
            updatedAt = LocalDateTime.now()
        )

        val savedBatch = batchRepository.save(updatedBatch)
        return savedBatch.toBatchResponse()
    }

    fun deleteBatch(id: Long) {
        val batch = batchRepository.findByIdOrNull(id)
            ?: throw RuntimeException("Batch not found with id: $id")

        if (batch.enrolledStudents.isNotEmpty()) {
            throw RuntimeException("Cannot delete batch with enrolled students. Please remove all students first.")
        }

        batchRepository.delete(batch)
    }

    fun deactivateBatch(id: Long): BatchResponse {
        val batch = batchRepository.findByIdOrNull(id)
            ?: throw RuntimeException("Batch not found with id: $id")

        val deactivatedBatch = batch.copy(
            status = BatchStatus.INACTIVE,
            updatedAt = LocalDateTime.now()
        )

        val savedBatch = batchRepository.save(deactivatedBatch)
        return savedBatch.toBatchResponse()
    }

    fun activateBatch(id: Long): BatchResponse {
        val batch = batchRepository.findByIdOrNull(id)
            ?: throw RuntimeException("Batch not found with id: $id")

        val activatedBatch = batch.copy(
            status = BatchStatus.ACTIVE,
            updatedAt = LocalDateTime.now()
        )

        val savedBatch = batchRepository.save(activatedBatch)
        return savedBatch.toBatchResponse()
    }

    @Transactional(readOnly = true)
    fun getBatchEnrollmentSummary(id: Long): BatchEnrollmentSummary {
        val batch = batchRepository.findByIdWithStudents(id).orElseThrow {
            RuntimeException("Batch not found with id: $id")
        }

        return BatchEnrollmentSummary(
            batchId = batch.id!!,
            batchName = batch.name,
            capacity = batch.capacity,
            currentEnrollment = batch.getCurrentEnrollmentCount(),
            availableSpots = batch.getAvailableSpots(),
            enrolledStudents = batch.enrolledStudents.map { it.toUserSummaryResponse() },
            pendingRequests = batch.enrollmentRequests
                .filter { it.status == com.seemapilatyoga.backend.domain.EnrollmentStatus.PENDING }
                .map { it.toEnrollmentRequestResponse() },
            totalPendingRequests = batch.enrollmentRequests
                .count { it.status == com.seemapilatyoga.backend.domain.EnrollmentStatus.PENDING }
        )
    }

    // Extension functions for mapping
    private fun Batch.toBatchResponse(): BatchResponse {
        return BatchResponse(
            id = this.id!!,
            name = this.name,
            description = this.description,
            startTime = this.startTime,
            endTime = this.endTime,
            capacity = this.capacity,
            currentEnrollment = this.getCurrentEnrollmentCount(),
            availableSpots = this.getAvailableSpots(),
            status = this.status,
            level = this.level,
            instructor = this.instructor.toUserSummaryResponse(),
            createdAt = this.createdAt,
            updatedAt = this.updatedAt
        )
    }

    private fun Batch.toBatchSummaryResponse(): BatchSummaryResponse {
        return BatchSummaryResponse(
            id = this.id!!,
            name = this.name,
            startTime = this.startTime,
            endTime = this.endTime,
            capacity = this.capacity,
            currentEnrollment = this.getCurrentEnrollmentCount(),
            availableSpots = this.getAvailableSpots(),
            status = this.status,
            level = this.level
        )
    }

    private fun Batch.toBatchDetailResponse(): BatchDetailResponse {
        return BatchDetailResponse(
            id = this.id!!,
            name = this.name,
            description = this.description,
            startTime = this.startTime,
            endTime = this.endTime,
            capacity = this.capacity,
            currentEnrollment = this.getCurrentEnrollmentCount(),
            availableSpots = this.getAvailableSpots(),
            status = this.status,
            level = this.level,
            instructor = this.instructor.toUserSummaryResponse(),
            enrolledStudents = this.enrolledStudents.map { it.toUserSummaryResponse() },
            pendingRequests = this.enrollmentRequests
                .filter { it.status == com.seemapilatyoga.backend.domain.EnrollmentStatus.PENDING }
                .map { it.toEnrollmentRequestResponse() },
            createdAt = this.createdAt,
            updatedAt = this.updatedAt
        )
    }

    // Helper extension functions
    private fun com.seemapilatyoga.backend.domain.User.toUserSummaryResponse(): UserSummaryResponse {
        return userService.run { this@toUserSummaryResponse.toUserSummaryResponse() }
    }

    private fun com.seemapilatyoga.backend.domain.EnrollmentRequest.toEnrollmentRequestResponse(): EnrollmentRequestResponse {
        return EnrollmentRequestResponse(
            id = this.id!!,
            student = this.student.toUserSummaryResponse(),
            batch = this.batch.toBatchSummaryResponse(),
            status = this.status,
            requestedAt = this.requestedAt,
            processedAt = this.processedAt,
            processedBy = this.processedBy?.toUserSummaryResponse(),
            message = this.message,
            rejectionReason = this.rejectionReason
        )
    }
}
