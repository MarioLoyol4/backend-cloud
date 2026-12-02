package cl.duoc.colegio.attendance.kafka.dto;

public record AsistenciaEventoDto(Long estudianteId, String fecha, String estado) {}