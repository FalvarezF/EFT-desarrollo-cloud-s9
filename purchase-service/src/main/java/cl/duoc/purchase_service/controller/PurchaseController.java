package cl.duoc.purchase_service.controller;

import cl.duoc.purchase_service.entity.Purchase;
import cl.duoc.purchase_service.messaging.PurchaseProducer;
import cl.duoc.purchase_service.service.PurchaseService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/purchases")
@CrossOrigin(origins = "*")
public class PurchaseController {

    private final PurchaseService purchaseService;
    private final PurchaseProducer purchaseProducer;

    public PurchaseController(
            PurchaseService purchaseService,
            PurchaseProducer purchaseProducer) {
        this.purchaseService = purchaseService;
        this.purchaseProducer = purchaseProducer;
    }

    // Enviar solicitud de compra a RabbitMQ
    @PostMapping
    public ResponseEntity<Map<String, String>> createPurchase(
            @RequestBody Purchase purchase) {

        purchaseProducer.sendPurchase(purchase);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Solicitud de compra enviada correctamente");
        response.put("queue", "purchase.commands");
        response.put("status", "PENDING");

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    // Consultar todas las compras
    @GetMapping
    public List<Purchase> getAllPurchases() {
        return purchaseService.getAllPurchases();
    }

    // Consultar compras por usuario
    @GetMapping("/user/{userId}")
    public List<Purchase> getPurchasesByUser(
            @PathVariable String userId) {
        return purchaseService.getPurchasesByUser(userId);
    }

    // Consultar compras por evento
    @GetMapping("/event/{eventId}")
    public List<Purchase> getPurchasesByEvent(
            @PathVariable Long eventId) {
        return purchaseService.getPurchasesByEvent(eventId);
    }
}