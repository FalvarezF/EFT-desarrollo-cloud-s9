package cl.duoc.ticket_bff.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class PurchaseProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final String purchaseQueue;

    public PurchaseProducer(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper,
            @Value("${app.rabbitmq.purchase-queue}") String purchaseQueue) {

        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.purchaseQueue = purchaseQueue;
    }

    public void sendPurchase(Object purchase) {
        try {
            String message = objectMapper.writeValueAsString(purchase);

            rabbitTemplate.convertAndSend(purchaseQueue, message);

            System.out.println("Solicitud de compra enviada desde el BFF a RabbitMQ");

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al convertir la compra a JSON", e);
        }
    }
}