package com.seemapilatyoga.backend.dto

import com.seemapilatyoga.backend.domain.UserRole
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

// Request DTOs
data class UserRegistrationRequest(
    @field:Email(message = "Email should be valid")
    @field:NotBlank(message = "Email is required")
    val email: String,

    @field:NotBlank(message = "Full name is required")
    @field:Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    val fullName: String,

    @field:Size(min = 10, max = 15, message = "Phone number must be between 10 and 15 characters")
    val phoneNumber: String,

    @field:NotBlank(message = "Password is required")
    @field:Size(min = 6, message = "Password must be at least 6 characters")
    val password: String,

    val age: Int? = null,
    val address: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val medicalConditions: String? = null,
    val yogaExperience: String? = null
)

data class UserLoginRequest(
    @field:Email(message = "Email should be valid")
    @field:NotBlank(message = "Email is required")
    val email: String,

    @field:NotBlank(message = "Password is required")
    val password: String
)

data class UserUpdateRequest(
    val fullName: String? = null,
    val phoneNumber: String? = null,
    val age: Int? = null,
    val address: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val medicalConditions: String? = null,
    val yogaExperience: String? = null
)

// Response DTOs
data class UserResponse(
    val id: Long,
    val email: String,
    val fullName: String,
    val phoneNumber: String,
    val role: UserRole,
    val isActive: Boolean,
    val createdAt: LocalDateTime,
    val age: Int? = null,
    val address: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val medicalConditions: String? = null,
    val yogaExperience: String? = null
)

data class UserSummaryResponse(
    val id: Long,
    val email: String,
    val fullName: String,
    val phoneNumber: String,
    val role: UserRole,
    val isActive: Boolean
)

data class LoginResponse(
    val user: UserResponse,
    val token: String? = null // For future JWT implementation
)
