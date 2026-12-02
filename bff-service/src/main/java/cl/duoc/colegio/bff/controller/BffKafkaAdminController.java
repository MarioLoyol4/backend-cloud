package cl.duoc.colegio.bff.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/bff/kafka")
@PreAuthorize("hasAnyAuthority('APPROLE_ADMIN', 'APPROLE_DOCENTE')")
public class BffKafkaAdminController {

    @Value("${KAFKA_ADMIN_SERVICE_URL:http://localhost:8085}")
    private String kafkaAdminUrl;

    @Value("${internal.api.key:secret-key-colegio}")
    private String internalApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    @RequestMapping(value = "/**", method = {RequestMethod.GET, RequestMethod.POST,
            RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<Object> proxyKafkaAdmin(HttpServletRequest request,
                                                  @RequestBody(required = false) Object body) {
        String path = request.getRequestURI().replace("/api/bff/kafka", "/api/kafka");
        String query = request.getQueryString() != null ? "?" + request.getQueryString() : "";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Internal-Api-Key", internalApiKey);

        try {
            return restTemplate.exchange(kafkaAdminUrl + path + query,
                    HttpMethod.valueOf(request.getMethod()), new HttpEntity<>(body, headers), Object.class);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        }
    }
}