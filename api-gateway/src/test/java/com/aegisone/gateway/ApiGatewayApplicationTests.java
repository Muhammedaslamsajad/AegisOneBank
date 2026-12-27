package com.aegisone.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ApiGatewayApplicationTests {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private RouteLocator routeLocator;

    @Value("${aegisone.security.jwt.secret}")
    private String jwtSecret;

    @Test
    void contextLoadsAndRoutesAreConfigured() {
        List<String> routeIds = routeLocator.getRoutes()
                .map(Route::getId)
                .collectList()
                .block();

        assertTrue(routeIds != null);
        assertTrue(routeIds.contains("core-banking-service"));
        assertTrue(routeIds.contains("credit-card-service"));
        assertTrue(routeIds.contains("insurance-service"));
        assertTrue(routeIds.contains("request-intake-service"));
    }

    @Test
    void actuatorHealthIsPermittedWithoutAuth() {
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void unauthenticatedRequestToProtectedRouteReturns401Json() {
        webTestClient.get()
                .uri("/api/v1/accounts/123")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo(401)
                .jsonPath("$.errorCode").isEqualTo("ERR_UNAUTHORIZED");
    }

    @Test
    void invalidJwtTokenReturns401() {
        webTestClient.get()
                .uri("/api/v1/accounts/123")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void validJwtTokenPassesAuthenticationFilter() throws Exception {
        String token = generateHs256Token("CUST-1001", jwtSecret);

        webTestClient.get()
                .uri("/api/v1/accounts/123")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().value(status -> assertNotEquals(HttpStatus.UNAUTHORIZED.value(), status));
    }

    private String generateHs256Token(String subject, String secret) throws Exception {
        Base64.Encoder urlEncoder = Base64.getUrlEncoder().withoutPadding();
        String header = urlEncoder.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        long exp = Instant.now().plusSeconds(3600).getEpochSecond();
        String payloadJson = "{\"sub\":\"" + subject + "\",\"roles\":[\"ROLE_USER\"],\"exp\":" + exp + "}";
        String payload = urlEncoder.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signingInput = header + "." + payload;

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String signature = urlEncoder.encodeToString(mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8)));
        return signingInput + "." + signature;
    }
}
