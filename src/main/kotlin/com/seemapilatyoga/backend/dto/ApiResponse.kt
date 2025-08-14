package com.seemapilatyoga.backend.dto

import java.time.LocalDateTime

// Generic API Response wrapper
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val timestamp: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun <T> success(data: T, message: String = "Operation successful"): ApiResponse<T> {
            return ApiResponse(success = true, message = message, data = data)
        }

        fun <T> success(message: String = "Operation successful"): ApiResponse<T> {
            return ApiResponse(success = true, message = message, data = null)
        }

        fun <T> error(message: String): ApiResponse<T> {
            return ApiResponse(success = false, message = message, data = null)
        }
    }
}

// Error response for validation and other errors
data class ErrorResponse(
    val error: String,
    val message: String,
    val details: Map<String, Any>? = null,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

// Pagination wrapper
data class PageResponse<T>(
    val content: List<T>,
    val totalElements: Long,
    val totalPages: Int,
    val size: Int,
    val number: Int,
    val first: Boolean,
    val last: Boolean,
    val numberOfElements: Int
)
