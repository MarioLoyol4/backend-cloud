package cl.duoc.colegio.communication.messaging.event;

public record ComunicadoPublicadoEvent(Long comunicadoId, String titulo, String destinatario) {}