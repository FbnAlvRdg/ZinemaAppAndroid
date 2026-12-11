package com.zinemaapp.core.error

fun Error.toUserMessage(): String {
    return when (this) {
        Error.CONNECTION_ERROR ->
            "No se ha podido conectar con el servidor"

        Error.INVALID_CREDENTIALS ->
            "Email o contraseña incorrectos"

        Error.VALIDATION_ERROR ->
            "Los datos introducidos no son válidos"

        Error.FORBIDDEN ->
            "No tienes permiso para realizar esta acción"

        Error.UNAUTHORIZED ->
            "La sesión no es válida"

        Error.NOT_FOUND ->
            "No se ha encontrado el contenido"

        Error.CONFLICT ->
            "El contenido ya existe"

        Error.SERVER_ERROR ->
            "Se ha producido un error en el servidor"

        Error.UNKNOWN ->
            "Ha ocurrido un error inesperado"
    }
}