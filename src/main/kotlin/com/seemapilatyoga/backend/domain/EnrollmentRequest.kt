package com.seemapilatyoga.backend.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "enrollment_requests")
data class EnrollmentRequest(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    val student: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    val batch: Batch,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: EnrollmentStatus = EnrollmentStatus.PENDING,

    @Column(nullable = false)
    val requestedAt: LocalDateTime = LocalDateTime.now(),

    @Column
    val processedAt: LocalDateTime? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by_id")
    val processedBy: User? = null,

    @Column(length = 500)
    val message: String? = null,

    @Column(length = 500)
    val rejectionReason: String? = null
)

enum class EnrollmentStatus {
    PENDING,
    APPROVED,
    REJECTED
}
