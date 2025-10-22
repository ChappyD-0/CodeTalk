package org.uv.codetalk.entity;

public enum ModerationType {
    MANUAL,           // Moderación realizada manualmente por un moderador
    AUTO_FLAGGED,     // Contenido marcado automáticamente por el sistema
    USER_REPORTED,    // Contenido reportado por usuarios
    KEYWORD_FILTERED  // Contenido filtrado por palabras clave
}