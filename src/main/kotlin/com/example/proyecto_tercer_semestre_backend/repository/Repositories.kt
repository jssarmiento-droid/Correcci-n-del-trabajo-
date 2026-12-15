package com.example.proyecto_tercer_semestre_backend.repository

import com.example.proyecto_tercer_semestre_backend.model.Project
import com.example.proyecto_tercer_semestre_backend.model.Skill
import com.example.proyecto_tercer_semestre_backend.model.User
import org.springframework.data.jpa.repository.JpaRepository

interface ProjectRepository : JpaRepository<Project, Long>

interface SkillRepository : JpaRepository<Skill, Long> {
    fun findByIdProjectIn(ids: Collection<Long>): List<Skill>
    fun existsByIdProject(idProject: Long): Boolean
    fun existsByIdProjectAndDescription(idProject: Long, description: String): Boolean
    fun existsByIdProjectAndDescriptionAndIdNot(idProject: Long, description: String, id: Long): Boolean
}

interface UserRepository : JpaRepository<User, Long> {
    fun findByIdSkillIn(ids: Collection<Long>): List<User>
    fun existsByIdSkill(idSkill: Long): Boolean
    fun existsByEmail(email: String): Boolean
    fun existsByEmailAndIdNot(email: String, id: Long): Boolean
}
