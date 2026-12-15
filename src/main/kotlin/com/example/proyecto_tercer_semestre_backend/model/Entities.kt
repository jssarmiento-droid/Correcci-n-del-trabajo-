package com.example.proyecto_tercer_semestre_backend.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "projects")
class Project(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var title: String,
    var estimate: BigDecimal = BigDecimal.ZERO,
    var description: String? = null,
    @Column(name = "estimated_time") var estimatedTime: LocalDate? = null,
    @Column(name = "work_level") var workLevel: String? = null,
    @Column(name = "type_work") var typeWork: String? = null,
)

@Entity
@Table(name = "skills")
class Skill(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "id_project") var idProject: Long,
    var description: String,
)

@Entity
@Table(name = "users")
class User(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "id_skill") var idSkill: Long,
    var fullname: String,
    var email: String,
    var contact: String? = null,
    var status: String = "ACTIVE",
)
