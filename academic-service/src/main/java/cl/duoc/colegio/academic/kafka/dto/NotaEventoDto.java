package cl.duoc.colegio.academic.kafka.dto;

import java.time.Instant;

public record NotaEventoDto(Long notaId, Long estudianteId, String estudianteNombre,
                            String asignatura, String evaluacion, Double valor, Instant fecha) {}