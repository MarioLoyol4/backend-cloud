package cl.duoc.colegio.academic;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.rabbitmq.listener.simple.auto-startup=false")
class AcademicServiceApplicationTests {

	@Test
	void contextLoads() {
	}
}