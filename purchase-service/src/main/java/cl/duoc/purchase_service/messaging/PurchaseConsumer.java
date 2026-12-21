package cl.duoc.purchase_service.messaging;

import cl.duoc.purchase_service.config.RabbitMQConfig;
import cl.duoc.purchase_service.entity.Purchase;
import cl.duoc.purchase_service.service.PurchaseService;
import cl.duoc.purchase_service.service.TicketPdfService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PurchaseConsumer {

    private final PurchaseService purchaseService;
    private final PurchaseProducer purchaseProducer;
    private final ObjectMapper objectMapper;
    private final TicketPdfService ticketPdfService;

    public PurchaseConsumer(
            PurchaseService purchaseService,
            PurchaseProducer purchaseProducer,
            ObjectMapper objectMapper,
            TicketPdfService ticketPdfService) {
        this.purchaseService = purchaseService;
        this.purchaseProducer = purchaseProducer;
        this.objectMapper = objectMapper;
        this.ticketPdfService = ticketPdfService;
    }

    @RabbitListener(queues = RabbitMQConfig.PURCHASE_QUEUE)
    public void receivePurchase(String message) {

        try {
            System.out.println("Mensaje recibido desde RabbitMQ: " + message);

            Purchase purchase = objectMapper.readValue(message, Purchase.class);

            Purchase savedPurchase = purchaseService.createPurchase(purchase);

            String ticketPdfKey = ticketPdfService.generateAndUpload(savedPurchase);
            savedPurchase = purchaseService.attachTicketPdf(savedPurchase, ticketPdfKey);

            purchaseProducer.sendPurchaseResult(savedPurchase);

            System.out.println("Compra procesada correctamente: "
                    + savedPurchase.getPurchaseCode());

        } catch (Exception e) {
            System.err.println("Error procesando compra: " + e.getMessage());
            throw new RuntimeException("No se pudo procesar la compra", e);
        }
    }
}