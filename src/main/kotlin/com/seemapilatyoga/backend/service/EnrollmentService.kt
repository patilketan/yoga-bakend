package com.seemapilatyoga.backend.service

import com.seemapilatyoga.backend.domain.EnrollmentRequest
import com.seemapilatyoga.backend.domain.EnrollmentStatus
import com.seemapilatyoga.backend.dto.*
import com.seemapilatyoga.backend.repository.BatchRepository
import com.seemapilatyoga.backend.repository.EnrollmentRequestRepository
import com.seemapilatyoga.backend.repository.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class EnrollmentService(
    private val enrollmentRequestRepository: EnrollmentRequestRepository,
    private val userRepository: UserRepository,
    private val batchRepository: BatchRepository,
    private val userService: UserService
) {

    @Transactional(readOnly = true)
    fun getAllEnrollmentRequests(): List<EnrollmentRequestResponse> {
        return enrollmentRequestRepository.findAll()
            .map { it.toEnrollmentRequestResponse() }
    }

    @Transactional(readOnly = true)
    fun getPendingRequests(): List<EnrollmentRequestResponse> {
        return enrollmentRequestRepository.findPendingRequestsOrderByRequestedAt()
            .map { it.toEnrollmentRequestResponse() }
    }

    @Transactional(readOnly = true)
    fun getPendingRequestsByInstructor(instructorId: Long): List<EnrollmentRequestResponse> {
        val instructor = userRepository.findByIdOrNull(instructorId)
            ?: throw RuntimeException("Instructor not found with id: $instructorId")

        return enrollmentRequestRepository.findPendingRequestsByInstructor(instructor)
            .map { it.toEnrollmentRequestResponse() }
    }

    @Transactional(readOnly = true)
    fun getRequestsByStudent(studentId: Long): List<EnrollmentRequestResponse> {
        val student = userRepository.findByIdOrNull(studentId)
            ?: throw RuntimeException("Student not found with id: $studentId")

        return enrollmentRequestRepository.findByStudent(student)
            .map { it.toEnrollmentRequestResponse() }
    }

    @Transactional(readOnly = true)
    fun getRequestsByBatch(batchId: Long): List<EnrollmentRequestResponse> {
        val batch = batchRepository.findByIdOrNull(batchId)
            ?: throw RuntimeException("Batch not found with id: $batchId")

        return enrollmentRequestRepository.findByBatch(batch)
            .map { it.toEnrollmentRequestResponse() }
    }

    @Transactional(readOnly = true)
    fun getStudentEnrollmentSummary(studentId: Long): StudentEnrollmentSummary {
        val student = userRepository.findByIdOrNull(studentId)
            ?: throw RuntimeException("Student not found with id: $studentId")

        val enrolledBatches = batchRepository.findBatchesByEnrolledStudent(student)
        val pendingRequests = enrollmentRequestRepository.findPendingRequestsByStudent(student)

        return StudentEnrollmentSummary(
            studentId = studentId,
            enrolledBatches = enrolledBatches.map { it.toBatchSummaryResponse() },
            pendingRequests = pendingRequests.map { it.toEnrollmentRequestResponse() },
            totalEnrollments = enrolledBatches.size,
            totalPendingRequests = pendingRequests.size
        )
    }

    fun createEnrollmentRequest(studentId: Long, request: EnrollmentRequestCreate): EnrollmentRequestResponse {
        val student = userRepository.findByIdOrNull(studentId)
            ?: throw RuntimeException("Student not found with id: $studentId")

        val batch = batchRepository.findByIdOrNull(request.batchId)
            ?: throw RuntimeException("Batch not found with id: ${request.batchId}")

        // Check if student is already enrolled
        if (batch.enrolledStudents.contains(student)) {
            throw RuntimeException("Student is already enrolled in this batch")
        }

        // Check if there's already a pending request
        if (enrollmentRequestRepository.existsByStudentAndBatch(student, batch)) {
            throw RuntimeException("An enrollment request for this batch already exists")
        }

        // Check if batch has available spots
        if (!batch.hasAvailableSpots()) {
            throw RuntimeException("Batch is full")
        }

        // Check if batch is active
        if (batch.status != com.seemapilatyoga.backend.domain.BatchStatus.ACTIVE) {
            throw RuntimeException("Cannot enroll in inactive batch")
        }

        val enrollmentRequest = EnrollmentRequest(
            student = student,
            batch = batch,
            message = request.message
        )

        val savedRequest = enrollmentRequestRepository.save(enrollmentRequest)
        return savedRequest.toEnrollmentRequestResponse()
    }

    fun processEnrollmentRequest(requestId: Long, instructorId: Long, decision: EnrollmentRequestDecision): EnrollmentRequestResponse {
        val instructor = userRepository.findByIdOrNull(instructorId)
            ?: throw RuntimeException("Instructor not found with id: $instructorId")

        val enrollmentRequest = enrollmentRequestRepository.findByIdWithDetails(requestId).orElseThrow {
            RuntimeException("Enrollment request not found with id: $requestId")
        }

        if (enrollmentRequest.status != EnrollmentStatus.PENDING) {
            throw RuntimeException("Enrollment request has already been processed")
        }

        // Verify instructor has permission to process this request (instructor of the batch)
        if (enrollmentRequest.batch.instructor.id != instructorId) {
            throw RuntimeException("You are not authorized to process this request")
        }

        val updatedRequest = if (decision.approve) {
            // Check if batch still has available spots
            if (!enrollmentRequest.batch.hasAvailableSpots()) {
                throw RuntimeException("Batch is now full")
            }

            // Add student to batch
            enrollmentRequest.batch.enrolledStudents.add(enrollmentRequest.student)
            batchRepository.save(enrollmentRequest.batch)

            enrollmentRequest.copy(
                status = EnrollmentStatus.APPROVED,
                processedAt = LocalDateTime.now(),
                processedBy = instructor
            )
        } else {
            enrollmentRequest.copy(
                status = EnrollmentStatus.REJECTED,
                processedAt = LocalDateTime.now(),
                processedBy = instructor,
                rejectionReason = decision.reason
            )
        }

        val savedRequest = enrollmentRequestRepository.save(updatedRequest)
        return savedRequest.toEnrollmentRequestResponse()
    }

    fun directEnrollStudent(instructorId: Long, request: DirectEnrollmentRequest): EnrollmentResponse {
        val instructor = userRepository.findByIdOrNull(instructorId)
            ?: throw RuntimeException("Instructor not found with id: $instructorId")

        val student = userRepository.findByIdOrNull(request.studentId)
            ?: throw RuntimeException("Student not found with id: ${request.studentId}")

        val batch = batchRepository.findByIdWithStudents(request.batchId).orElseThrow {
            RuntimeException("Batch not found with id: ${request.batchId}")
        }

        // Verify instructor has permission (instructor of the batch)
        if (batch.instructor.id != instructorId) {
            throw RuntimeException("You are not authorized to enroll students in this batch")
        }

        // Check if student is already enrolled
        if (batch.enrolledStudents.contains(student)) {
            throw RuntimeException("Student is already enrolled in this batch")
        }

        // Check if batch has available spots
        if (!batch.hasAvailableSpots()) {
            throw RuntimeException("Batch is full")
        }

        // Check if batch is active
        if (batch.status != com.seemapilatyoga.backend.domain.BatchStatus.ACTIVE) {
            throw RuntimeException("Cannot enroll students in inactive batch")
        }

        // Add student to batch
        batch.enrolledStudents.add(student)
        val savedBatch = batchRepository.save(batch)

        // Cancel any pending enrollment requests for this student and batch
        enrollmentRequestRepository.findByStudentAndBatch(student, batch)
            .ifPresent { pendingRequest ->
                if (pendingRequest.status == EnrollmentStatus.PENDING) {
                    val cancelledRequest = pendingRequest.copy(
                        status = EnrollmentStatus.APPROVED,
                        processedAt = LocalDateTime.now(),
                        processedBy = instructor
                    )
                    enrollmentRequestRepository.save(cancelledRequest)
                }
            }

        return EnrollmentResponse(
            batchId = savedBatch.id!!,
            batchName = savedBatch.name,
            studentId = student.id!!,
            studentName = student.fullName,
            enrolledAt = LocalDateTime.now()
        )
    }

    fun removeStudentFromBatch(instructorId: Long, batchId: Long, studentId: Long) {
        val student = userRepository.findByIdOrNull(studentId)
            ?: throw RuntimeException("Student not found with id: $studentId")

        val batch = batchRepository.findByIdWithStudents(batchId).orElseThrow {
            RuntimeException("Batch not found with id: $batchId")
        }

        // Verify instructor has permission
        if (batch.instructor.id != instructorId) {
            throw RuntimeException("You are not authorized to remove students from this batch")
        }

        // Check if student is enrolled
        if (!batch.enrolledStudents.contains(student)) {
            throw RuntimeException("Student is not enrolled in this batch")
        }

        // Remove student from batch
        batch.enrolledStudents.remove(student)
        batchRepository.save(batch)
    }

    // Extension functions for mapping
    private fun EnrollmentRequest.toEnrollmentRequestResponse(): EnrollmentRequestResponse {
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

    private fun com.seemapilatyoga.backend.domain.User.toUserSummaryResponse(): UserSummaryResponse {
        return userService.run { this@toUserSummaryResponse.toUserSummaryResponse() }
    }

    private fun com.seemapilatyoga.backend.domain.Batch.toBatchSummaryResponse(): BatchSummaryResponse {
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
}
