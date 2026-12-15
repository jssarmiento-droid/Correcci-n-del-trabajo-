package com.example.proyecto_tercer_semestre_backend.dto

import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDate

// ---------- Project ----------
data class ProjectRequest(
    @field:NotBlank @field:Size(max = 150) val title: String,
    @field:PositiveOrZero @field:Digits(integer = 10, fraction = 2) val estimate: BigDecimal = BigDecimal.ZERO,
    @field:Size(max = 1000) val description: String? = null,
    val estimatedTime: LocalDate? = null,
    @field:Size(max = 50) val workLevel: String? = null,
    @field:Size(max = 50) val typeWork: String? = null,
)

data class ProjectPatch(
    @field:Pattern(regexp = ".*\\S.*", message = "no puede estar en blanco") @field:Size(max = 150) val title: String? = null,
    @field:PositiveOrZero @field:Digits(integer = 10, fraction = 2) val estimate: BigDecimal? = null,
    @field:Size(max = 1000) val description: String? = null,
    val estimatedTime: LocalDate? = null,
    @field:Size(max = 50) val workLevel: String? = null,
    @field:Size(max = 50) val typeWork: String? = null,
)

data class ProjectResponse(
    val id: Long, val title: String, val estimate: BigDecimal, val description: String?,
    val estimatedTime: LocalDate?, val workLevel: String?, val typeWork: String?,
)

// ---------- Skill ----------
data class SkillRequest(
    val idProject: Long,
    @field:NotBlank @field:Size(max = 200) val description: String,
)

data class SkillPatch(
    val idProject: Long? = null,
    @field:Pattern(regexp = ".*\\S.*", message = "no puede estar en blanco") @field:Size(max = 200) val description: String? = null,
)

data class SkillResponse(val id: Long, val idProject: Long, val description: String)

// ---------- User ----------
data class UserRequest(
    val idSkill: Long,
    @field:NotBlank @field:Size(max = 100) val fullname: String,
    @field:NotBlank @field:Email @field:Size(max = 100) val email: String,
    @field:Size(max = 15) val contact: String? = null,
    @field:Pattern(regexp = "ACTIVE|INACTIVE", message = "debe ser ACTIVE o INACTIVE") val status: String = "ACTIVE",
)

data class UserPatch(
    val idSkill: Long? = null,
    @field:Pattern(regexp = ".*\\S.*", message = "no puede estar en blanco") @field:Size(max = 100) val fullname: String? = null,
    @field:Pattern(regexp = ".*\\S.*", message = "no puede estar en blanco") @field:Email @field:Size(max = 100) val email: String? = null,
    @field:Size(max = 15) val contact: String? = null,
    @field:Pattern(regexp = "ACTIVE|INACTIVE", message = "debe ser ACTIVE o INACTIVE") val status: String? = null,
)

data class UserResponse(
    val id: Long, val idSkill: Long, val fullname: String, val email: String,
    val contact: String?, val status: String,
)

// ---------- Endpoint agregado ----------
data class SkillDetailResponse(val id: Long, val idProject: Long, val description: String, val users: List<UserResponse>)

data class ProjectDetailResponse(
    val id: Long, val title: String, val estimate: BigDecimal, val description: String?,
    val estimatedTime: LocalDate?, val workLevel: String?, val typeWork: String?,
    val skills: List<SkillDetailResponse>,
)
