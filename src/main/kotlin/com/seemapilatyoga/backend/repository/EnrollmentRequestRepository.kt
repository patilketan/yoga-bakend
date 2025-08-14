package com.seemapilatyoga.backend.repository

import com.seemapilatyoga.backend.domain.Batch
import com.seemapilatyoga.backend.domain.EnrollmentRequest
import com.seemapilatyoga.backend.domain.EnrollmentStatus
import com.seemapilatyoga.backend.domain.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.*

@Repository
interface EnrollmentRequestRepository : JpaRepository<EnrollmentRequest, Long> {
    
    fun findByStudent(student: User): List<EnrollmentRequest>
    
    fun findByBatch(batch: Batch): List<EnrollmentRequest>
    
    fun findByStatus(status: EnrollmentStatus): List<EnrollmentRequest>
    
    fun findByStudentAndBatch(student: User, batch: Batch): Optional<EnrollmentRequest>
    
    fun existsByStudentAndBatch(student: User, batch: Batch): Boolean
    
    @Query("SELECT er FROM EnrollmentRequest er WHERE er.status = 'PENDING' ORDER BY er.requestedAt ASC")
    fun findPendingRequestsOrderByRequestedAt(): List<EnrollmentRequest>
    
    @Query("SELECT er FROM EnrollmentRequest er WHERE er.batch = :batch AND er.status = 'PENDING' ORDER BY er.requestedAt ASC")
    fun findPendingRequestsByBatch(@Param("batch") batch: Batch): List<EnrollmentRequest>
    
    @Query("SELECT er FROM EnrollmentRequest er WHERE er.student = :student AND er.status = 'PENDING'")
    fun findPendingRequestsByStudent(@Param("student") student: User): List<EnrollmentRequest>
    
    @Query("SELECT er FROM EnrollmentRequest er WHERE er.batch.instructor = :instructor AND er.status = 'PENDING' ORDER BY er.requestedAt ASC")
    fun findPendingRequestsByInstructor(@Param("instructor") instructor: User): List<EnrollmentRequest>
    
    @Query("SELECT er FROM EnrollmentRequest er WHERE er.requestedAt BETWEEN :startDate AND :endDate")
    fun findByRequestedAtBetween(@Param("startDate") startDate: LocalDateTime, @Param("endDate") endDate: LocalDateTime): List<EnrollmentRequest>
    
    @Query("SELECT COUNT(er) FROM EnrollmentRequest er WHERE er.batch = :batch AND er.status = 'PENDING'")
    fun countPendingRequestsByBatch(@Param("batch") batch: Batch): Long
    
    @Query("SELECT er FROM EnrollmentRequest er LEFT JOIN FETCH er.student LEFT JOIN FETCH er.batch WHERE er.id = :requestId")
    fun findByIdWithDetails(@Param("requestId") requestId: Long): Optional<EnrollmentRequest>
}
