package com.seemapilatyoga.backend.controller

import com.seemapilatyoga.backend.dto.*
import com.seemapilatyoga.backend.service.BatchService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/batches")
@CrossOrigin(origins = ["*"]) // Configure properly for production
class BatchController(
    private val batchService: BatchService
) {

    @GetMapping
    fun getAllBatches(): ResponseEntity<ApiResponse<List<BatchResponse>>> {
        val batches = batchService.getAllBatches()
        return ResponseEntity.ok(ApiResponse.success(batches, "Batches retrieved successfully"))
    }

    @GetMapping("/active")
    fun getActiveBatches(): ResponseEntity<ApiResponse<List<BatchResponse>>> {
        val batches = batchService.getActiveBatches()
        return ResponseEntity.ok(ApiResponse.success(batches, "Active batches retrieved successfully"))
    }

    @GetMapping("/available")
    fun getAvailableBatches(): ResponseEntity<ApiResponse<List<BatchResponse>>> {
        val batches = batchService.getAvailableBatches()
        return ResponseEntity.ok(ApiResponse.success(batches, "Available batches retrieved successfully"))
    }

    @GetMapping("/{id}")
    fun getBatchById(@PathVariable id: Long): ResponseEntity<ApiResponse<BatchResponse>> {
        val batch = batchService.getBatchById(id)
        return ResponseEntity.ok(ApiResponse.success(batch, "Batch retrieved successfully"))
    }

    @GetMapping("/{id}/details")
    fun getBatchWithDetails(@PathVariable id: Long): ResponseEntity<ApiResponse<BatchDetailResponse>> {
        val batch = batchService.getBatchWithDetails(id)
        return ResponseEntity.ok(ApiResponse.success(batch, "Batch details retrieved successfully"))
    }

    @GetMapping("/instructor/{instructorId}")
    fun getBatchesByInstructor(@PathVariable instructorId: Long): ResponseEntity<ApiResponse<List<BatchResponse>>> {
        val batches = batchService.getBatchesByInstructor(instructorId)
        return ResponseEntity.ok(ApiResponse.success(batches, "Instructor batches retrieved successfully"))
    }

    @PostMapping
    fun createBatch(@Valid @RequestBody request: BatchCreateRequest): ResponseEntity<ApiResponse<BatchResponse>> {
        val batch = batchService.createBatch(request)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(batch, "Batch created successfully"))
    }

    @PutMapping("/{id}")
    fun updateBatch(
        @PathVariable id: Long,
        @Valid @RequestBody request: BatchUpdateRequest
    ): ResponseEntity<ApiResponse<BatchResponse>> {
        val batch = batchService.updateBatch(id, request)
        return ResponseEntity.ok(ApiResponse.success(batch, "Batch updated successfully"))
    }

    @DeleteMapping("/{id}")
    fun deleteBatch(@PathVariable id: Long): ResponseEntity<ApiResponse<String>> {
        batchService.deleteBatch(id)
        return ResponseEntity.ok(ApiResponse.success("Batch deleted successfully"))
    }

    @PostMapping("/{id}/deactivate")
    fun deactivateBatch(@PathVariable id: Long): ResponseEntity<ApiResponse<BatchResponse>> {
        val batch = batchService.deactivateBatch(id)
        return ResponseEntity.ok(ApiResponse.success(batch, "Batch deactivated successfully"))
    }

    @PostMapping("/{id}/activate")
    fun activateBatch(@PathVariable id: Long): ResponseEntity<ApiResponse<BatchResponse>> {
        val batch = batchService.activateBatch(id)
        return ResponseEntity.ok(ApiResponse.success(batch, "Batch activated successfully"))
    }

    @GetMapping("/{id}/enrollment-summary")
    fun getBatchEnrollmentSummary(@PathVariable id: Long): ResponseEntity<ApiResponse<BatchEnrollmentSummary>> {
        val summary = batchService.getBatchEnrollmentSummary(id)
        return ResponseEntity.ok(ApiResponse.success(summary, "Batch enrollment summary retrieved successfully"))
    }
}
