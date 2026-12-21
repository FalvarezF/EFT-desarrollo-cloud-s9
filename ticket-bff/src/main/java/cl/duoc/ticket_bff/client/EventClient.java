package cl.duoc.ticket_bff.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class EventClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public EventClient(
            RestClient.Builder builder,
            ObjectMapper objectMapper,
            @Value("${app.services.event-service}") String eventServiceUrl) {

        this.restClient = builder.baseUrl(eventServiceUrl).build();
        this.objectMapper = objectMapper;
    }

    private String getCurrentAccessToken() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            return jwtAuthentication.getToken().getTokenValue();
        }

        throw new IllegalStateException(
                "No se encontro un token JWT autenticado para reenviar."
        );
    }

    public JsonNode getEvents() {
        String token = getCurrentAccessToken();

        String response = restClient.get()
                .uri("/api/events")
                .headers(headers -> headers.setBearerAuth(token))
                .retrieve()
                .body(String.class);

        try {
            return objectMapper.readTree(response);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Error convirtiendo respuesta de eventos", e
            );
        }
    }

    public JsonNode getEventById(Long id) {
        String token = getCurrentAccessToken();

        String response = restClient.get()
                .uri("/api/events/{id}", id)
                .headers(headers -> headers.setBearerAuth(token))
                .retrieve()
                .body(String.class);

        try {
            return objectMapper.readTree(response);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Error convirtiendo respuesta del evento", e
            );
        }
    }
}