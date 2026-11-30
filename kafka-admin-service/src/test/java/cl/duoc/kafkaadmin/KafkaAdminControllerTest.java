package cl.duoc.kafkaadmin;

import cl.duoc.kafkaadmin.controller.KafkaAdminController;
import cl.duoc.kafkaadmin.service.KafkaAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(KafkaAdminController.class)
@TestPropertySource(properties = "internal.api.key=clave-test")
class KafkaAdminControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private KafkaAdminService servicio;

    @Test
    void sinClaveResponde401() throws Exception {
        mvc.perform(get("/api/kafka/topics")).andExpect(status().isUnauthorized());
    }

    @Test
    void conClaveResponde200() throws Exception {
        when(servicio.listarTopicos()).thenReturn(List.of());
        mvc.perform(get("/api/kafka/topics").header("X-Internal-Api-Key", "clave-test"))
                .andExpect(status().isOk());
    }
}