package com.seemapilatyoga.backend.controller

import com.seemapilatyoga.backend.dto.*
import com.seemapilatyoga.backend.service.EnrollmentService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/enrollments")
@CrossOrigin(origins = ["*"]) // Configure properly for production
class EnrollmentController(
    private val enrollmentService: EnrollmentService
) {

    @GetMapping("/requests")
    fun getAllEnrollmentRequests(): ResponseEntity<ApiResponse<List<EnrollmentRequestResponse>>> {
        val requests = enrollmentService.getAllEnrollmentRequests()
        return ResponseEntity.ok(ApiResponse.success(requests, "Enrollment requests retrieved successfully"))
    }

    @GetMapping("/requests/pending")
    fun getPendingRequests(): ResponseEntity<ApiResponse<List<EnrollmentRequestResponse>>> {
        val requests = enrollmentService.getPendingRequests()
        return ResponseEntity.ok(ApiResponse.success(requests, "Pending requests retrieved successfully"))
    }

    @GetMapping("/requests/instructor/{instructorId}/pending")
    fun getPendingRequestsByInstructor(@PathVariable instructorId: Long): ResponseEntity<ApiResponse<List<EnrollmentRequestResponse>>> {
        val requests = enrollmentService.getPendingRequestsByInstructor(instructorId)
        return ResponseEntity.ok(ApiResponse.success(requests, "Instructor pending requests retrieved successfully"))
    }

    @GetMapping("/requests/student/{studentId}")
    fun getRequestsByStudent(@PathVariable studentId: Long): ResponseEntity<ApiResponse<List<EnrollmentRequestResponse>>> {
        val requests = enrollmentService.getRequestsByStudent(studentId)
        return ResponseEntity.ok(ApiResponse.success(requests, "Student requests retrieved successfully"))
    }

    @GetMapping("/requests/batch/{batchId}")
    fun getRequestsByBatch(@PathVariable batchId: Long): ResponseEntity<ApiResponse<List<EnrollmentRequestResponse>>> {
        val requests = enrollmentService.getRequestsByBatch(batchId)
        return ResponseEntity.ok(ApiResponse.success(requests, "Batch requests retrieved successfully"))
    }

    @GetMapping("/student/{studentId}/summary")
    fun getStudentEnrollmentSummary(@PathVariable studentId: Long): ResponseEntity<ApiResponse<StudentEnrollmentSummary>> {
        val summary = enrollmentService.getStudentEnrollmentSummary(studentId)
        return ResponseEntity.ok(ApiResponse.success(summary, "Student enrollment summary retrieved successfully"))
    }

    @PostMapping("/student/{studentId}/request")
    fun createEnrollmentRequest(
        @PathVariable studentId: Long,
        @Valid @RequestBody request: EnrollmentRequestCreate
    ): ResponseEntity<ApiResponse<EnrollmentRequestResponse>> {
        val enrollmentRequest = enrollmentService.createEnrollmentRequest(studentId, request)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(enrollmentRequest, "Enrollment request created successfully"))
    }

    @PostMapping("/requests/{requestId}/process")
    fun processEnrollmentRequest(
        @PathVariable requestId: Long,
        @RequestParam instructorId: Long,
        @Valid @RequestBody decision: EnrollmentRequestDecision
    ): ResponseEntity<ApiResponse<EnrollmentRequestResponse>> {
        val processedRequest = enrollmentService.processEnrollmentRequest(requestId, instructorId, decision)
        val message = if (decision.approve) "Enrollment request approved successfully" else "Enrollment request rejected"
        return ResponseEntity.ok(ApiResponse.success(processedRequest, message))
    }

    @PostMapping("/direct-enroll")
    fun directEnrollStudent(
        @RequestParam instructorId: Long,
        @Valid @RequestBody request: DirectEnrollmentRequest
    ): ResponseEntity<ApiResponse<EnrollmentResponse>> {
        val enrollment = enrollmentService.directEnrollStudent(instructorId, request)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(enrollment, "Student enrolled successfully"))
    }

    @DeleteMapping("/batch/{batchId}/student/{studentId}")
    fun removeStudentFromBatch(
        @PathVariable batchId: Long,
        @PathVariable studentId: Long,
        @RequestParam instructorId: Long
    ): ResponseEntity<ApiResponse<String>> {
        enrollmentService.removeStudentFromBatch(instructorId, batchId, studentId)
        return ResponseEntity.ok(ApiResponse.success("Student removed from batch successfully"))
    }
}
