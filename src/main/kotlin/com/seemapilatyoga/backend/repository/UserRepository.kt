package com.seemapilatyoga.backend.repository

import com.seemapilatyoga.backend.domain.User
import com.seemapilatyoga.backend.domain.UserRole
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface UserRepository : JpaRepository<User, Long> {
    
    fun findByEmail(email: String): Optional<User>
    
    fun findByEmailAndIsActive(email: String, isActive: Boolean): Optional<User>
    
    fun existsByEmail(email: String): Boolean
    
    fun findByRole(role: UserRole): List<User>
    
    fun findByIsActive(isActive: Boolean): List<User>
    
    @Query("SELECT u FROM User u WHERE u.role = 'STUDENT' AND u.isActive = true")
    fun findActiveStudents(): List<User>
    
    @Query("SELECT u FROM User u WHERE u.role = 'INSTRUCTOR' AND u.isActive = true")
    fun findActiveInstructors(): List<User>
    
    @Query("SELECT u FROM User u WHERE u.fullName ILIKE %:name% AND u.isActive = true")
    fun findByFullNameContainingIgnoreCase(@Param("name") name: String): List<User>
    
    @Query("SELECT u FROM User u WHERE u.phoneNumber = :phoneNumber AND u.isActive = true")
    fun findByPhoneNumber(@Param("phoneNumber") phoneNumber: String): Optional<User>
}
