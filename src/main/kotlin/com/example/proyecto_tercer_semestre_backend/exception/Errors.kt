package com.example.proyecto_tercer_semestre_backend.exception

import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException

fun badRequest(message: String): Nothing = throw ResponseStatusException(HttpStatus.BAD_REQUEST, message)
fun notFound(message: String): Nothing = throw ResponseStatusException(HttpStatus.NOT_FOUND, message)
fun conflict(message: String): Nothing = throw ResponseStatusException(HttpStatus.CONFLICT, message)
