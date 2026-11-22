package com.example.xicomby

internal data class TransitRoute(
    val code: String,
    val title: String,
    val frequency: String = "",
    val first: String = "",
    val last: String = "",
    val stops: List<String> = emptyList(),
    val active: Boolean = true
) {
    val headway get() = if (frequency.isBlank()) "Frecuencia por confirmar" else "Cada $frequency min"
    val service get() = if (first.isBlank() || last.isBlank()) "Horario por confirmar" else "$first–$last"
    val tieneHorario get() = frequency.isNotBlank() || first.isNotBlank() || last.isNotBlank()
}
