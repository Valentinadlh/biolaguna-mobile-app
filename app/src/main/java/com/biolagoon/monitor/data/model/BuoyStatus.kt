package com.biolagoon.monitor.data.model

enum class BuoyStatus {
    STABLE,
    WARNING_LOW_O2,
    CRITICAL,
    OFFLINE;

    fun label(): String = when (this) {
        STABLE         -> "Estable"
        WARNING_LOW_O2 -> "Alerta O₂ bajo"
        CRITICAL       -> "O₂ Crítico"
        OFFLINE        -> "Sin conexión"
    }
}
