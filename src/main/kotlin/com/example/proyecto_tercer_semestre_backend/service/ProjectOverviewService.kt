package com.example.proyecto_tercer_semestre_backend.service

import com.example.proyecto_tercer_semestre_backend.dto.*
import com.example.proyecto_tercer_semestre_backend.repository.ProjectRepository
import com.example.proyecto_tercer_semestre_backend.repository.SkillRepository
import com.example.proyecto_tercer_semestre_backend.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProjectOverviewService(
    private val projects: ProjectRepository,
    private val skills: SkillRepository,
    private val users: UserRepository,
) {
    @Transactional(readOnly = true)
    fun list(): List<ProjectDetailResponse> {
        val allProjects = projects.findAll()
        if (allProjects.isEmpty()) return emptyList()
        val allSkills = skills.findByIdProjectIn(allProjects.map { requireNotNull(it.id) })
        val allUsers = if (allSkills.isEmpty()) emptyList()
                       else users.findByIdSkillIn(allSkills.map { requireNotNull(it.id) })

        val skillsByProject = allSkills.groupBy { it.idProject }
        val usersBySkill = allUsers.groupBy { it.idSkill }

        return allProjects.map { p ->
            val pid = requireNotNull(p.id)
            ProjectDetailResponse(
                id = pid, title = p.title, estimate = p.estimate, description = p.description,
                estimatedTime = p.estimatedTime, workLevel = p.workLevel, typeWork = p.typeWork,
                skills = skillsByProject[pid].orEmpty().map { s ->
                    val sid = requireNotNull(s.id)
                    SkillDetailResponse(sid, s.idProject, s.description, usersBySkill[sid].orEmpty().map { it.toResponse() })
                },
            )
        }
    }
}
