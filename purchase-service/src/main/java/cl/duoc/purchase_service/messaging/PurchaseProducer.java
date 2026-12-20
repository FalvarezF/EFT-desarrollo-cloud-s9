package cl.duoc.purchase_service.messaging;

import cl.duoc.purchase_service.config.RabbitMQConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class PurchaseProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public PurchaseProducer(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendPurchase(Object purchase) {
        try {
            String message = objectMapper.writeValueAsString(purchase);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.PURCHASE_QUEUE,
                    message
            );

            System.out.println("Compra enviada a RabbitMQ");

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error convirtiendo compra a JSON", e);
        }
    }

    public void sendPurchaseResult(Object result) {
        try {
            String message = objectMapper.writeValueAsString(result);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.RESULT_QUEUE,
                    message
            );

            System.out.println("Resultado enviado a RabbitMQ");

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error convirtiendo resultado a JSON", e);
        }
    }
}