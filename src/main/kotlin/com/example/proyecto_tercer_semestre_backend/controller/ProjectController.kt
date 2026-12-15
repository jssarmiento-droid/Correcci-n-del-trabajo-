package com.example.proyecto_tercer_semestre_backend.controller

import com.example.proyecto_tercer_semestre_backend.dto.*
import com.example.proyecto_tercer_semestre_backend.service.ProjectService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

@RestController
@RequestMapping("/project")
class ProjectController(private val service: ProjectService) {

    @GetMapping
    fun list() = service.list()

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long) = service.get(id)

    @PostMapping
    fun create(@Valid @RequestBody req: ProjectRequest): ResponseEntity<ProjectResponse> {
        val created = service.create(req)
        val location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}").buildAndExpand(created.id).toUri()
        return ResponseEntity.created(location).body(created)
    }

    @PutMapping("/{id}")
    fun replace(@PathVariable id: Long, @Valid @RequestBody req: ProjectRequest) = service.replace(id, req)

    @PatchMapping("/{id}")
    fun patch(@PathVariable id: Long, @Valid @RequestBody req: ProjectPatch) = service.patch(id, req)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) = service.delete(id)
}
