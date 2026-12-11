package tn.esprit.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import tn.esprit.gateway.config.SecurityConfig;

import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockJwt;

@WebFluxTest
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "gateway.security.enabled=true",
        "eureka.client.enabled=false"
})
class GatewaySecurityTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private ReactiveJwtDecoder reactiveJwtDecoder;

    @Test
    void unauthenticatedRequestToProtectedRouteReturns401() {
        webTestClient.get()
                .uri("/candidat/hello")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void authenticatedRequestWithMockJwtIsNotBlockedBySecurity() {
        webTestClient.mutateWith(mockJwt())
                .get()
                .uri("/candidat/hello")
                .exchange()
                .expectStatus().isNotFound(); // Passe le filtre de securite (404 car pas de controleur dans @WebFluxTest)
    }

    @Test
    void swaggerEndpointIsPublicWithoutToken() {
        webTestClient.get()
                .uri("/swagger-ui.html")
                .exchange()
                .expectStatus().isNotFound(); // Autorise par permitAll() sans 401
    }
}
