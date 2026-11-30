package cl.duoc.colegio.communication.kafka.dto;

public record AsistenciaEventoDto(Long estudianteId, String fecha, String estado) {}