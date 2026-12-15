package com.example.proyecto_tercer_semestre_backend.service

import com.example.proyecto_tercer_semestre_backend.dto.*
import com.example.proyecto_tercer_semestre_backend.exception.conflict
import com.example.proyecto_tercer_semestre_backend.exception.notFound
import com.example.proyecto_tercer_semestre_backend.model.Project
import com.example.proyecto_tercer_semestre_backend.repository.ProjectRepository
import com.example.proyecto_tercer_semestre_backend.repository.SkillRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProjectService(
    private val projects: ProjectRepository,
    private val skills: SkillRepository,
) {
    @Transactional(readOnly = true)
    fun list() = projects.findAll().map { it.toResponse() }

    @Transactional(readOnly = true)
    fun get(id: Long) = find(id).toResponse()

    @Transactional
    fun create(req: ProjectRequest) = projects.saveAndFlush(
        Project(
            title = req.title.trim(), estimate = req.estimate, description = req.description,
            estimatedTime = req.estimatedTime, workLevel = req.workLevel, typeWork = req.typeWork,
        )
    ).toResponse()

    @Transactional
    fun replace(id: Long, req: ProjectRequest): ProjectResponse {
        val p = find(id)
        p.title = req.title.trim(); p.estimate = req.estimate; p.description = req.description
        p.estimatedTime = req.estimatedTime; p.workLevel = req.workLevel; p.typeWork = req.typeWork
        return projects.saveAndFlush(p).toResponse()
    }

    @Transactional
    fun patch(id: Long, req: ProjectPatch): ProjectResponse {
        val p = find(id)
        req.title?.let { p.title = it.trim() }
        req.estimate?.let { p.estimate = it }
        req.description?.let { p.description = it }
        req.estimatedTime?.let { p.estimatedTime = it }
        req.workLevel?.let { p.workLevel = it }
        req.typeWork?.let { p.typeWork = it }
        return projects.saveAndFlush(p).toResponse()
    }

    @Transactional
    fun delete(id: Long) {
        val p = find(id)
        if (skills.existsByIdProject(id)) conflict("No se puede borrar: el proyecto tiene skills asociadas")
        projects.delete(p)
    }

    private fun find(id: Long): Project = projects.findByIdOrNull(id) ?: notFound("El proyecto $id no existe")
}
