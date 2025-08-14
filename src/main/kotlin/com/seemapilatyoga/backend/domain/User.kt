package com.seemapilatyoga.backend.domain

import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true)
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    val email: String,

    @Column(nullable = false)
    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    val fullName: String,

    @Column(nullable = false)
    @Size(min = 10, max = 15, message = "Phone number must be between 10 and 15 characters")
    val phoneNumber: String,

    @Column(nullable = false)
    @NotBlank(message = "Password is required")
    val password: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val role: UserRole = UserRole.STUDENT,

    @Column(nullable = false)
    val isActive: Boolean = true,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now(),

    // Additional student information
    @Column
    val age: Int? = null,

    @Column
    val address: String? = null,

    @Column
    val emergencyContactName: String? = null,

    @Column
    val emergencyContactPhone: String? = null,

    @Column
    val medicalConditions: String? = null,

    @Column
    val yogaExperience: String? = null,

    // Relationships
    @OneToMany(mappedBy = "student", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val enrollmentRequests: MutableList<EnrollmentRequest> = mutableListOf(),

    @ManyToMany(mappedBy = "enrolledStudents", fetch = FetchType.LAZY)
    val enrolledBatches: MutableSet<Batch> = mutableSetOf()
)

enum class UserRole {
    STUDENT,
    INSTRUCTOR,
    ADMIN
}
