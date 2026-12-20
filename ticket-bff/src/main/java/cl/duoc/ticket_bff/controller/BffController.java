package cl.duoc.ticket_bff.controller;

import cl.duoc.ticket_bff.client.EventClient;
import cl.duoc.ticket_bff.dto.PurchaseRequest;
import cl.duoc.ticket_bff.messaging.PurchaseProducer;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/bff")
@CrossOrigin(origins = "*")
public class BffController {

    private final EventClient eventClient;
    private final PurchaseProducer purchaseProducer;

    public BffController(
            EventClient eventClient,
            PurchaseProducer purchaseProducer) {
        this.eventClient = eventClient;
        this.purchaseProducer = purchaseProducer;
    }

    @GetMapping("/events")
    public ResponseEntity<String> getEvents() {
        return ResponseEntity.ok()
                .header("Content-Type", "application/json")
                .body(eventClient.getEvents().toString());
    }

    @PostMapping("/purchases")
    public ResponseEntity<Map<String, String>> createPurchase(
            @Valid @RequestBody PurchaseRequest request) {

        JsonNode event = eventClient.getEventById(request.getEventId());

        BigDecimal unitPrice = event.get("price").decimalValue();

        Map<String, Object> purchase = new HashMap<>();
        purchase.put("userId", request.getUserId());
        purchase.put("eventId", request.getEventId());
        purchase.put("quantity", request.getQuantity());
        purchase.put("unitPrice", unitPrice);

        purchaseProducer.sendPurchase(purchase);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Solicitud de compra enviada correctamente");
        response.put("status", "PENDING");
        response.put("queue", "purchase.commands");

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}