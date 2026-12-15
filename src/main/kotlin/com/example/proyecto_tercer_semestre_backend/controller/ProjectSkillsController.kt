package com.example.proyecto_tercer_semestre_backend.controller

import com.example.proyecto_tercer_semestre_backend.service.ProjectOverviewService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/projectSkills")
class ProjectSkillsController(private val service: ProjectOverviewService) {
    @GetMapping
    fun list() = service.list()
}
