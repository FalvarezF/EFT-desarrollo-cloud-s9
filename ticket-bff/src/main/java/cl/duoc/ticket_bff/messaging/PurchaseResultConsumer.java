package cl.duoc.ticket_bff.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PurchaseResultConsumer {

    private final ObjectMapper objectMapper;

    public PurchaseResultConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "${app.rabbitmq.result-queue}")
    public void receivePurchaseResult(String message) {

        try {
            JsonNode result = objectMapper.readTree(message);

            System.out.println("==================================");
            System.out.println("RESULTADO DE COMPRA RECIBIDO");
            System.out.println("Código: " + result.path("purchaseCode").asText());
            System.out.println("Usuario: " + result.path("userId").asText());
            System.out.println("Evento: " + result.path("eventId").asText());
            System.out.println("Cantidad: " + result.path("quantity").asText());
            System.out.println("Total: " + result.path("total").asText());
            System.out.println("Estado: " + result.path("status").asText());
            System.out.println("==================================");

        } catch (Exception e) {
            System.err.println("Error al recibir resultado de compra: " + e.getMessage());
            throw new RuntimeException("No se pudo procesar el resultado", e);
        }
    }
}