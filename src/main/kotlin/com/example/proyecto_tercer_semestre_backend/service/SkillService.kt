package com.example.proyecto_tercer_semestre_backend.service

import com.example.proyecto_tercer_semestre_backend.dto.*
import com.example.proyecto_tercer_semestre_backend.exception.badRequest
import com.example.proyecto_tercer_semestre_backend.exception.conflict
import com.example.proyecto_tercer_semestre_backend.exception.notFound
import com.example.proyecto_tercer_semestre_backend.model.Skill
import com.example.proyecto_tercer_semestre_backend.repository.ProjectRepository
import com.example.proyecto_tercer_semestre_backend.repository.SkillRepository
import com.example.proyecto_tercer_semestre_backend.repository.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SkillService(
    private val skills: SkillRepository,
    private val projects: ProjectRepository,
    private val users: UserRepository,
) {
    @Transactional(readOnly = true)
    fun list() = skills.findAll().map { it.toResponse() }

    @Transactional(readOnly = true)
    fun get(id: Long) = find(id).toResponse()

    @Transactional
    fun create(req: SkillRequest): SkillResponse {
        val description = req.description.trim()
        checkProject(req.idProject)
        checkUnique(req.idProject, description, null)
        return skills.saveAndFlush(Skill(idProject = req.idProject, description = description)).toResponse()
    }

    @Transactional
    fun replace(id: Long, req: SkillRequest): SkillResponse {
        val s = find(id)
        val description = req.description.trim()
        checkProject(req.idProject)
        checkUnique(req.idProject, description, id)
        s.idProject = req.idProject; s.description = description
        return skills.saveAndFlush(s).toResponse()
    }

    @Transactional
    fun patch(id: Long, req: SkillPatch): SkillResponse {
        val s = find(id)
        req.idProject?.let { checkProject(it) }
        val newProject = req.idProject ?: s.idProject
        val newDescription = req.description?.trim() ?: s.description
        checkUnique(newProject, newDescription, id)
        s.idProject = newProject; s.description = newDescription
        return skills.saveAndFlush(s).toResponse()
    }

    @Transactional
    fun delete(id: Long) {
        val s = find(id)
        if (users.existsByIdSkill(id)) conflict("No se puede borrar: la skill tiene usuarios asociados")
        skills.delete(s)
    }

    private fun find(id: Long): Skill = skills.findByIdOrNull(id) ?: notFound("La skill $id no existe")
    private fun checkProject(id: Long) { if (!projects.existsById(id)) badRequest("El proyecto $id no existe") }

    /** Una skill no puede repetirse dentro del mismo proyecto (selfId = la skill que se está editando). */
    private fun checkUnique(idProject: Long, description: String, selfId: Long?) {
        val exists = if (selfId == null) skills.existsByIdProjectAndDescription(idProject, description)
                     else skills.existsByIdProjectAndDescriptionAndIdNot(idProject, description, selfId)
        if (exists) conflict("La skill '$description' ya existe en el proyecto $idProject")
    }
}
