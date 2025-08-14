package com.seemapilatyoga.backend.service

import com.seemapilatyoga.backend.domain.User
import com.seemapilatyoga.backend.domain.UserRole
import com.seemapilatyoga.backend.dto.*
import com.seemapilatyoga.backend.repository.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {

    @Transactional(readOnly = true)
    fun getAllUsers(): List<UserResponse> {
        return userRepository.findAll().map { it.toUserResponse() }
    }

    @Transactional(readOnly = true)
    fun getUserById(id: Long): UserResponse {
        val user = userRepository.findByIdOrNull(id)
            ?: throw RuntimeException("User not found with id: $id")
        return user.toUserResponse()
    }

    @Transactional(readOnly = true)
    fun getUserByEmail(email: String): UserResponse {
        val user = userRepository.findByEmail(email).orElseThrow { 
            RuntimeException("User not found with email: $email") 
        }
        return user.toUserResponse()
    }

    @Transactional(readOnly = true)
    fun getActiveStudents(): List<UserResponse> {
        return userRepository.findActiveStudents().map { it.toUserResponse() }
    }

    @Transactional(readOnly = true)
    fun getActiveInstructors(): List<UserResponse> {
        return userRepository.findActiveInstructors().map { it.toUserResponse() }
    }

    fun registerUser(request: UserRegistrationRequest): UserResponse {
        // Check if email already exists
        if (userRepository.existsByEmail(request.email)) {
            throw RuntimeException("User with email ${request.email} already exists")
        }

        val user = User(
            email = request.email,
            fullName = request.fullName,
            phoneNumber = request.phoneNumber,
            password = passwordEncoder.encode(request.password),
            role = UserRole.STUDENT,
            age = request.age,
            address = request.address,
            emergencyContactName = request.emergencyContactName,
            emergencyContactPhone = request.emergencyContactPhone,
            medicalConditions = request.medicalConditions,
            yogaExperience = request.yogaExperience
        )

        val savedUser = userRepository.save(user)
        return savedUser.toUserResponse()
    }

    fun loginUser(request: UserLoginRequest): LoginResponse {
        val user = userRepository.findByEmailAndIsActive(request.email, true)
            .orElseThrow { RuntimeException("Invalid email or password") }

        if (!passwordEncoder.matches(request.password, user.password)) {
            throw RuntimeException("Invalid email or password")
        }

        return LoginResponse(user = user.toUserResponse())
    }

    fun updateUser(id: Long, request: UserUpdateRequest): UserResponse {
        val user = userRepository.findByIdOrNull(id)
            ?: throw RuntimeException("User not found with id: $id")

        val updatedUser = user.copy(
            fullName = request.fullName ?: user.fullName,
            phoneNumber = request.phoneNumber ?: user.phoneNumber,
            age = request.age ?: user.age,
            address = request.address ?: user.address,
            emergencyContactName = request.emergencyContactName ?: user.emergencyContactName,
            emergencyContactPhone = request.emergencyContactPhone ?: user.emergencyContactPhone,
            medicalConditions = request.medicalConditions ?: user.medicalConditions,
            yogaExperience = request.yogaExperience ?: user.yogaExperience,
            updatedAt = LocalDateTime.now()
        )

        val savedUser = userRepository.save(updatedUser)
        return savedUser.toUserResponse()
    }

    fun deactivateUser(id: Long) {
        val user = userRepository.findByIdOrNull(id)
            ?: throw RuntimeException("User not found with id: $id")

        val deactivatedUser = user.copy(
            isActive = false,
            updatedAt = LocalDateTime.now()
        )

        userRepository.save(deactivatedUser)
    }

    fun activateUser(id: Long) {
        val user = userRepository.findByIdOrNull(id)
            ?: throw RuntimeException("User not found with id: $id")

        val activatedUser = user.copy(
            isActive = true,
            updatedAt = LocalDateTime.now()
        )

        userRepository.save(activatedUser)
    }

    @Transactional(readOnly = true)
    fun searchUsersByName(name: String): List<UserResponse> {
        return userRepository.findByFullNameContainingIgnoreCase(name)
            .map { it.toUserResponse() }
    }

    // Extension function to convert User to UserResponse
    private fun User.toUserResponse(): UserResponse {
        return UserResponse(
            id = this.id!!,
            email = this.email,
            fullName = this.fullName,
            phoneNumber = this.phoneNumber,
            role = this.role,
            isActive = this.isActive,
            createdAt = this.createdAt,
            age = this.age,
            address = this.address,
            emergencyContactName = this.emergencyContactName,
            emergencyContactPhone = this.emergencyContactPhone,
            medicalConditions = this.medicalConditions,
            yogaExperience = this.yogaExperience
        )
    }

    // Extension function to convert User to UserSummaryResponse
    fun User.toUserSummaryResponse(): UserSummaryResponse {
        return UserSummaryResponse(
            id = this.id!!,
            email = this.email,
            fullName = this.fullName,
            phoneNumber = this.phoneNumber,
            role = this.role,
            isActive = this.isActive
        )
    }
}
