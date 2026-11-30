package cl.duoc.colegio.bff.controller;

import cl.duoc.colegio.bff.client.MicroservicioClient;
import cl.duoc.colegio.bff.security.IdentidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bff/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final MicroservicioClient client;
    private final IdentidadService identidadService;

    @Value("${services.academic.url}")
    private String academicUrl;

    @Value("${services.attendance.url}")
    private String attendanceUrl;

    @Value("${services.communication.url}")
    private String communicationUrl;

    @GetMapping("/estudiante/{id}")
    @PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE', 'APPROLE_APODERADO')")
    public ResponseEntity<?> obtenerResumenEstudiante(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        boolean esApoderado = roles != null && roles.contains("APODERADO");

        if (esApoderado) {
            List<Long> estudiantesACargo = identidadService.resolverPerfil(jwt).estudiantesACargo();
            boolean tieneAcceso = estudiantesACargo.stream()
                    .anyMatch(eId -> eId.longValue() == id);

            if (!tieneAcceso) {
                return ResponseEntity.status(403)
                        .body(Map.of("error", "No tienes accesos a los datos de este estudiante"));
            }
        }

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("notas",
                client.llamarSeguro("academic-service", academicUrl + "/api/notas/estudiante/" + id));
        respuesta.put("anotaciones",
                client.llamarSeguro("attendance-service", attendanceUrl + "/api/anotaciones/estudiante/" + id));
        respuesta.put("historialAsistencias",
                client.llamarSeguro("attendance-service", attendanceUrl + "/api/asistencias/estudiante/" + id));
        respuesta.put("comunicados",
                client.llamarSeguro("communication-service", communicationUrl + "/api/comunicados/destinatario/APODERADOS"));

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/miperfil")
    @PreAuthorize("hasAuthority('APPROLE_ESTUDIANTE')")
    public ResponseEntity<?> miPerfil(@AuthenticationPrincipal Jwt jwt) {
        String estudianteId = identidadService.resolverPerfil(jwt).referenciaId();

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("notas",
                client.llamarSeguro("academic-service", academicUrl + "/api/notas/estudiante/" + estudianteId));
        respuesta.put("historialAsistencias",
                client.llamarSeguro("attendance-service", attendanceUrl + "/api/asistencias/estudiante/" + estudianteId));
        respuesta.put("comunicados",
                client.llamarSeguro("communication-service", communicationUrl + "/api/comunicados/destinatario/APODERADOS"));

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/curso/{id}")
    @PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE')")
    public ResponseEntity<?> resumenCurso(@PathVariable Long id) {
        Map<String, Object> respuesta = new HashMap<>();

        respuesta.put("estudiantes",
                client.llamarSeguro("academic-service", academicUrl + "/api/estudiantes/curso/" + id));
        respuesta.put("comunicados",
                client.llamarSeguro("communication-service", communicationUrl + "/api/comunicados"));

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/asignaturas")
    @PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE')")
    public ResponseEntity<?> listarAsignaturas() {
        return ResponseEntity.ok(client.llamarSeguro("academic-service", academicUrl + "/api/asignaturas"));
    }

    @GetMapping("/evaluaciones")
    @PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE')")
    public ResponseEntity<?> listarEvaluaciones() {
        return ResponseEntity.ok(client.llamarSeguro("academic-service", academicUrl + "/api/evaluaciones"));
    }

    @PostMapping("/asistencias")
    @PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE')")
    public ResponseEntity<?> registrarAsistencia(@RequestBody Map<String, Object> asistencia) {
        try {
            Object respuesta = client.llamarConCircuitBreaker(
                    "attendance-service",
                    attendanceUrl + "/api/asistencias",
                    asistencia);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "No se pudo registrar la asistencia"));
        }
    }

    @PostMapping("/anotaciones")
    @PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE')")
    public ResponseEntity<?> registrarAnotacion(@RequestBody Map<String, Object> anotacion) {
        try {
            Object respuesta = client.llamarConCircuitBreaker(
                    "attendance-service",
                    attendanceUrl + "/api/anotaciones",
                    anotacion);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "No se pudo registrar la anotación"));
        }
    }

    @PostMapping("/comunicados")
    @PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE')")
    public ResponseEntity<?> publicarComunicado(@RequestBody Map<String, Object> comunicado) {
        try {
            Object respuesta = client.llamarConCircuitBreaker(
                    "communication-service",
                    communicationUrl + "/api/comunicados",
                    comunicado);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "No se pudo publicar el comunicado"));
        }
    }

    @PostMapping("/evaluaciones")
    @PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE')")
    public ResponseEntity<?> crearEvaluacion(@RequestBody Map<String, Object> evaluacion) {
        try {
            Object respuesta = client.llamarConCircuitBreaker(
                    "academic-service",
                    academicUrl + "/api/evaluaciones",
                    evaluacion);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "No se pudo crear la evaluación"));
        }
    }

    @PostMapping("/notas")
    @PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE')")
    public ResponseEntity<?> registrarNota(@RequestBody Map<String, Object> nota) {
        try {
            Object respuesta = client.llamarConCircuitBreaker(
                    "academic-service",
                    academicUrl + "/api/notas",
                    nota);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "No se pudo registrar la nota"));
        }
    }

    @PostMapping("/boletines/{estudianteId}")
    @PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE')")
    public ResponseEntity<?> solicitarBoletin(@PathVariable Long estudianteId,
                                              Authentication authentication) {
        try {
            String solicitadoPor = URLEncoder.encode(authentication.getName(), StandardCharsets.UTF_8);
            Object respuesta = client.llamarConCircuitBreaker(
                    "academic-service",
                    academicUrl + "/api/boletines/" + estudianteId + "?solicitadoPor=" + solicitadoPor,
                    Map.of());
            return ResponseEntity.accepted().body(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "No se pudo solicitar el boletín"));
        }
    }
}