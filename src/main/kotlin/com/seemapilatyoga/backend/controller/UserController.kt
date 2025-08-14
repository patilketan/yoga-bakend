package com.seemapilatyoga.backend.controller

import com.seemapilatyoga.backend.dto.*
import com.seemapilatyoga.backend.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = ["*"]) // Configure properly for production
class UserController(
    private val userService: UserService
) {

    @GetMapping
    fun getAllUsers(): ResponseEntity<ApiResponse<List<UserResponse>>> {
        val users = userService.getAllUsers()
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"))
    }

    @GetMapping("/{id}")
    fun getUserById(@PathVariable id: Long): ResponseEntity<ApiResponse<UserResponse>> {
        val user = userService.getUserById(id)
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"))
    }

    @GetMapping("/email/{email}")
    fun getUserByEmail(@PathVariable email: String): ResponseEntity<ApiResponse<UserResponse>> {
        val user = userService.getUserByEmail(email)
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"))
    }

    @GetMapping("/students")
    fun getActiveStudents(): ResponseEntity<ApiResponse<List<UserResponse>>> {
        val students = userService.getActiveStudents()
        return ResponseEntity.ok(ApiResponse.success(students, "Active students retrieved successfully"))
    }

    @GetMapping("/instructors")
    fun getActiveInstructors(): ResponseEntity<ApiResponse<List<UserResponse>>> {
        val instructors = userService.getActiveInstructors()
        return ResponseEntity.ok(ApiResponse.success(instructors, "Active instructors retrieved successfully"))
    }

    @PostMapping("/register")
    fun registerUser(@Valid @RequestBody request: UserRegistrationRequest): ResponseEntity<ApiResponse<UserResponse>> {
        val user = userService.registerUser(request)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(user, "User registered successfully"))
    }

    @PostMapping("/login")
    fun loginUser(@Valid @RequestBody request: UserLoginRequest): ResponseEntity<ApiResponse<LoginResponse>> {
        val loginResponse = userService.loginUser(request)
        return ResponseEntity.ok(ApiResponse.success(loginResponse, "Login successful"))
    }

    @PutMapping("/{id}")
    fun updateUser(
        @PathVariable id: Long,
        @Valid @RequestBody request: UserUpdateRequest
    ): ResponseEntity<ApiResponse<UserResponse>> {
        val user = userService.updateUser(id, request)
        return ResponseEntity.ok(ApiResponse.success(user, "User updated successfully"))
    }

    @PostMapping("/{id}/deactivate")
    fun deactivateUser(@PathVariable id: Long): ResponseEntity<ApiResponse<String>> {
        userService.deactivateUser(id)
        return ResponseEntity.ok(ApiResponse.success("User deactivated successfully"))
    }

    @PostMapping("/{id}/activate")
    fun activateUser(@PathVariable id: Long): ResponseEntity<ApiResponse<String>> {
        userService.activateUser(id)
        return ResponseEntity.ok(ApiResponse.success("User activated successfully"))
    }

    @GetMapping("/search")
    fun searchUsers(@RequestParam name: String): ResponseEntity<ApiResponse<List<UserResponse>>> {
        val users = userService.searchUsersByName(name)
        return ResponseEntity.ok(ApiResponse.success(users, "Users found successfully"))
    }
}
