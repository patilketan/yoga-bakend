package com.seemapilatyoga.backend.repository

import com.seemapilatyoga.backend.domain.Batch
import com.seemapilatyoga.backend.domain.BatchStatus
import com.seemapilatyoga.backend.domain.User
import com.seemapilatyoga.backend.domain.YogaLevel
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalTime
import java.util.*

@Repository
interface BatchRepository : JpaRepository<Batch, Long> {
    
    fun findByStatus(status: BatchStatus): List<Batch>
    
    fun findByInstructor(instructor: User): List<Batch>
    
    fun findByInstructorAndStatus(instructor: User, status: BatchStatus): List<Batch>
    
    fun findByLevel(level: YogaLevel): List<Batch>
    
    fun findByName(name: String): Optional<Batch>
    
    fun existsByName(name: String): Boolean
    
    @Query("SELECT b FROM Batch b WHERE b.status = 'ACTIVE' ORDER BY b.startTime")
    fun findActiveBatchesOrderByStartTime(): List<Batch>
    
    @Query("SELECT b FROM Batch b WHERE b.status = 'ACTIVE' AND SIZE(b.enrolledStudents) < b.capacity ORDER BY b.startTime")
    fun findAvailableBatches(): List<Batch>
    
    @Query("SELECT b FROM Batch b WHERE b.startTime BETWEEN :startTime AND :endTime")
    fun findBatchesByTimeRange(@Param("startTime") startTime: LocalTime, @Param("endTime") endTime: LocalTime): List<Batch>
    
    @Query("SELECT b FROM Batch b WHERE :student MEMBER OF b.enrolledStudents")
    fun findBatchesByEnrolledStudent(@Param("student") student: User): List<Batch>
    
    @Query("SELECT COUNT(b) FROM Batch b WHERE b.instructor = :instructor AND b.status = 'ACTIVE'")
    fun countActiveBatchesByInstructor(@Param("instructor") instructor: User): Long
    
    @Query("SELECT b FROM Batch b LEFT JOIN FETCH b.enrolledStudents WHERE b.id = :batchId")
    fun findByIdWithStudents(@Param("batchId") batchId: Long): Optional<Batch>
}
