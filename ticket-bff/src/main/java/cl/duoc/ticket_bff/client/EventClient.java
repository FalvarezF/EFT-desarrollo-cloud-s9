package cl.duoc.ticket_bff.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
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

    public JsonNode getEvents() {
        String response = restClient.get()
                .uri("/api/events")
                .retrieve()
                .body(String.class);

        try {
            return objectMapper.readTree(response);
        } catch (Exception e) {
            throw new RuntimeException("Error convirtiendo respuesta de eventos", e);
        }
    }

    public JsonNode getEventById(Long id) {
        String response = restClient.get()
                .uri("/api/events/{id}", id)
                .retrieve()
                .body(String.class);

        try {
            return objectMapper.readTree(response);
        } catch (Exception e) {
            throw new RuntimeException("Error convirtiendo respuesta del evento", e);
        }
    }
}