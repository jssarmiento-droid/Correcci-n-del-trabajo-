package com.example.proyecto_tercer_semestre_backend.exception

import com.fasterxml.jackson.databind.JsonMappingException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.server.ResponseStatusException

data class ApiError(val status: Int, val message: String, val details: Map<String, String> = emptyMap())

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validation(ex: MethodArgumentNotValidException): ResponseEntity<ApiError> {
        val details = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "valor inválido") }
        return respond(HttpStatus.BAD_REQUEST, "Datos inválidos", details)
    }

    // JSON mal formado, campo obligatorio ausente, tipo o fecha incorrectos.
    // Si Jackson indica qué campo falló, se devuelve su nombre; si no, un mensaje general.
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun unreadable(ex: HttpMessageNotReadableException): ResponseEntity<ApiError> {
        val field = (ex.cause as? JsonMappingException)?.path?.lastOrNull()?.fieldName
        return if (field != null) {
            respond(
                HttpStatus.BAD_REQUEST,
                "JSON inválido: revisa el campo '$field' (obligatorio, de otro tipo o con formato incorrecto; las fechas van como yyyy-MM-dd)",
                mapOf(field to "obligatorio o con formato inválido"),
            )
        } else {
            respond(HttpStatus.BAD_REQUEST, "JSON inválido: revisa campos obligatorios, tipos y fechas (yyyy-MM-dd)")
        }
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun typeMismatch(ex: MethodArgumentTypeMismatchException) =
        respond(HttpStatus.BAD_REQUEST, "El parámetro '${ex.name}' tiene un formato inválido")

    @ExceptionHandler(ResponseStatusException::class)
    fun status(ex: ResponseStatusException) =
        respond(HttpStatus.valueOf(ex.statusCode.value()), ex.reason ?: "Error")

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun integrity(ex: DataIntegrityViolationException) =
        respond(HttpStatus.CONFLICT, "La operación viola una restricción (duplicado o registros relacionados)")

    private fun respond(status: HttpStatus, message: String, details: Map<String, String> = emptyMap()) =
        ResponseEntity.status(status).body(ApiError(status.value(), message, details))
}
