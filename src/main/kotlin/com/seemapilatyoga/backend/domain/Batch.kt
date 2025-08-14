package com.seemapilatyoga.backend.domain

import jakarta.persistence.*
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime
import java.time.LocalTime

@Entity
@Table(name = "batches")
data class Batch(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Batch name is required")
    @Size(min = 3, max = 100, message = "Batch name must be between 3 and 100 characters")
    val name: String,

    @Column(nullable = false)
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    val description: String? = null,

    @Column(nullable = false)
    val startTime: LocalTime,

    @Column(nullable = false)
    val endTime: LocalTime,

    @Column(nullable = false)
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 50, message = "Capacity cannot exceed 50")
    val capacity: Int,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: BatchStatus = BatchStatus.ACTIVE,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val level: YogaLevel = YogaLevel.BEGINNER,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now(),

    // Instructor relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id", nullable = false)
    val instructor: User,

    // Enrolled students
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "batch_enrollments",
        joinColumns = [JoinColumn(name = "batch_id")],
        inverseJoinColumns = [JoinColumn(name = "student_id")]
    )
    val enrolledStudents: MutableSet<User> = mutableSetOf(),

    // Enrollment requests
    @OneToMany(mappedBy = "batch", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val enrollmentRequests: MutableList<EnrollmentRequest> = mutableListOf()
) {
    fun getCurrentEnrollmentCount(): Int = enrolledStudents.size
    
    fun hasAvailableSpots(): Boolean = getCurrentEnrollmentCount() < capacity
    
    fun getAvailableSpots(): Int = capacity - getCurrentEnrollmentCount()
}

enum class BatchStatus {
    ACTIVE,
    INACTIVE,
    FULL,
    CANCELLED
}

enum class YogaLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
    ALL_LEVELS
}
