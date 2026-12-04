package com.farm2home.delivery.delivery_to_home;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// In-memory DB and no Eureka so the test runs without the other services
@SpringBootTest(properties = {
		"eureka.client.enabled=false",
		"spring.datasource.url=jdbc:h2:mem:testdb"
})
class DeliveryToHomeApplicationTests {

	@Test
	void contextLoads() {
	}

}
