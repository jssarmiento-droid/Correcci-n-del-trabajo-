package com.example.proyecto_tercer_semestre_backend.dto

import com.example.proyecto_tercer_semestre_backend.model.Project
import com.example.proyecto_tercer_semestre_backend.model.Skill
import com.example.proyecto_tercer_semestre_backend.model.User

fun Project.toResponse() = ProjectResponse(requireNotNull(id), title, estimate, description, estimatedTime, workLevel, typeWork)
fun Skill.toResponse() = SkillResponse(requireNotNull(id), idProject, description)
fun User.toResponse() = UserResponse(requireNotNull(id), idSkill, fullname, email, contact, status)
