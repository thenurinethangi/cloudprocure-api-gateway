package com.cloudprocure.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cloud.gateway.server.mvc.config.GatewayMvcProperties;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"debug=false",
		"spring.cloud.config.enabled=false",
		"eureka.client.enabled=false",
		"spring.cloud.gateway.server.webmvc.routes[0].id=procurement-api",
		"spring.cloud.gateway.server.webmvc.routes[0].uri=lb://procurement-service",
		"spring.cloud.gateway.server.webmvc.routes[0].predicates[0]=Path=/api/procurement/**",
		"spring.cloud.gateway.server.webmvc.routes[1].id=supplier-api",
		"spring.cloud.gateway.server.webmvc.routes[1].uri=lb://supplier-service",
		"spring.cloud.gateway.server.webmvc.routes[1].predicates[0]=Path=/api/suppliers/**,/api/catalog-items/**",
		"spring.cloud.gateway.server.webmvc.routes[2].id=order-api",
		"spring.cloud.gateway.server.webmvc.routes[2].uri=lb://order-service",
		"spring.cloud.gateway.server.webmvc.routes[2].predicates[0]=Path=/api/orders/**",
		"cloudprocure.cors.allowed-origins=http://localhost:3000",
		"management.endpoints.web.exposure.include=health",
		"management.endpoint.health.probes.enabled=true"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiGatewayApplicationTests {
	@Autowired MockMvc mockMvc;
	@Autowired GatewayMvcProperties gatewayProperties;

	@Test
	void configuresOnlyTheThreePublicBusinessRoutes() {
		assertThat(gatewayProperties.getRoutes()).extracting(route -> route.getId())
				.containsExactly("procurement-api", "supplier-api", "order-api");
		assertThat(gatewayProperties.getRoutes()).allSatisfy(route ->
				assertThat(route.getPredicates().toString()).doesNotContain("/internal"));
	}

	@Test
	void internalEndpointsAreNotRouted() throws Exception {
		mockMvc.perform(get("/internal/procurement/requests/11111111-1111-1111-1111-111111111111/approved"))
				.andExpect(status().isNotFound());
	}

	@Test
	void exposesHealthAndGeneratesRequestId() throws Exception {
		mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"))
				.andExpect(header().exists("X-Request-ID"));
	}

	@Test
	void unavailableDownstreamReturnsAProblemResponse() throws Exception {
		mockMvc.perform(get("/api/orders").header("X-Request-ID", "gateway-test-id"))
				.andExpect(status().isServiceUnavailable())
				.andExpect(content().contentTypeCompatibleWith("application/problem+json"))
				.andExpect(jsonPath("$.title").value("Service unavailable"))
				.andExpect(jsonPath("$.requestId").value("gateway-test-id"));
	}

}
