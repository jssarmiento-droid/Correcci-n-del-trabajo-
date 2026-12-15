package com.example.proyecto_tercer_semestre_backend.service

import com.example.proyecto_tercer_semestre_backend.dto.*
import com.example.proyecto_tercer_semestre_backend.exception.badRequest
import com.example.proyecto_tercer_semestre_backend.exception.conflict
import com.example.proyecto_tercer_semestre_backend.exception.notFound
import com.example.proyecto_tercer_semestre_backend.model.User
import com.example.proyecto_tercer_semestre_backend.repository.SkillRepository
import com.example.proyecto_tercer_semestre_backend.repository.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val users: UserRepository,
    private val skills: SkillRepository,
) {
    @Transactional(readOnly = true)
    fun list() = users.findAll().map { it.toResponse() }

    @Transactional(readOnly = true)
    fun get(id: Long) = find(id).toResponse()

    @Transactional
    fun create(req: UserRequest): UserResponse {
        checkSkill(req.idSkill)
        val email = normalize(req.email)
        if (users.existsByEmail(email)) conflict("Ya existe un usuario con ese correo")
        return users.saveAndFlush(
            User(idSkill = req.idSkill, fullname = req.fullname.trim(), email = email, contact = req.contact, status = req.status)
        ).toResponse()
    }

    @Transactional
    fun replace(id: Long, req: UserRequest): UserResponse {
        val u = find(id)
        checkSkill(req.idSkill)
        val email = normalize(req.email)
        if (users.existsByEmailAndIdNot(email, id)) conflict("Ya existe otro usuario con ese correo")
        u.idSkill = req.idSkill; u.fullname = req.fullname.trim(); u.email = email
        u.contact = req.contact; u.status = req.status
        return users.saveAndFlush(u).toResponse()
    }

    @Transactional
    fun patch(id: Long, req: UserPatch): UserResponse {
        val u = find(id)
        req.idSkill?.let { checkSkill(it); u.idSkill = it }
        req.fullname?.let { u.fullname = it.trim() }
        req.email?.let {
            val email = normalize(it)
            if (users.existsByEmailAndIdNot(email, id)) conflict("Ya existe otro usuario con ese correo")
            u.email = email
        }
        req.contact?.let { u.contact = it }
        req.status?.let { u.status = it }
        return users.saveAndFlush(u).toResponse()
    }

    @Transactional
    fun delete(id: Long) = users.delete(find(id))

    private fun find(id: Long): User = users.findByIdOrNull(id) ?: notFound("El usuario $id no existe")
    private fun checkSkill(id: Long) { if (!skills.existsById(id)) badRequest("La skill $id no existe") }
    private fun normalize(email: String) = email.trim().lowercase()
}
