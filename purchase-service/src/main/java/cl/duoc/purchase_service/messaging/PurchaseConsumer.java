package cl.duoc.purchase_service.messaging;

import cl.duoc.purchase_service.config.RabbitMQConfig;
import cl.duoc.purchase_service.entity.Purchase;
import cl.duoc.purchase_service.service.PurchaseService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PurchaseConsumer {

    private final PurchaseService purchaseService;
    private final PurchaseProducer purchaseProducer;
    private final ObjectMapper objectMapper;

    public PurchaseConsumer(
            PurchaseService purchaseService,
            PurchaseProducer purchaseProducer,
            ObjectMapper objectMapper) {
        this.purchaseService = purchaseService;
        this.purchaseProducer = purchaseProducer;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.PURCHASE_QUEUE)
    public void receivePurchase(String message) {

        try {
            System.out.println("Mensaje recibido desde RabbitMQ: " + message);

            Purchase purchase = objectMapper.readValue(message, Purchase.class);

            Purchase savedPurchase = purchaseService.createPurchase(purchase);

            purchaseProducer.sendPurchaseResult(savedPurchase);

            System.out.println("Compra procesada correctamente: "
                    + savedPurchase.getPurchaseCode());

        } catch (Exception e) {
            System.err.println("Error procesando compra: " + e.getMessage());
            throw new RuntimeException("No se pudo procesar la compra", e);
        }
    }
}