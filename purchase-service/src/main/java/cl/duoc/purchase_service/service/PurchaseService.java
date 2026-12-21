package cl.duoc.purchase_service.service;

import cl.duoc.purchase_service.entity.Purchase;
import cl.duoc.purchase_service.repository.PurchaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;

    public PurchaseService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    // Registrar una compra
    @Transactional
    public Purchase createPurchase(Purchase purchase) {

        if (purchase.getQuantity() == null || purchase.getQuantity() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        if (purchase.getUnitPrice() == null ||
                purchase.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero");
        }

        purchase.setId(null);
        purchase.setPurchaseCode(UUID.randomUUID().toString());
        purchase.setTotal(
                purchase.getUnitPrice().multiply(
                        BigDecimal.valueOf(purchase.getQuantity())
                )
        );
        purchase.setStatus("COMPLETED");

        return purchaseRepository.save(purchase);
    }

    @Transactional
    public Purchase attachTicketPdf(Purchase purchase, String ticketPdfKey) {
        purchase.setTicketPdfKey(ticketPdfKey);
        return purchaseRepository.save(purchase);
    }

    // Consultar todas las compras
    public List<Purchase> getAllPurchases() {
        return purchaseRepository.findAll();
    }

    // Consultar compras por usuario
    public List<Purchase> getPurchasesByUser(String userId) {
        return purchaseRepository.findByUserId(userId);
    }

    // Consultar compras por evento
    public List<Purchase> getPurchasesByEvent(Long eventId) {
        return purchaseRepository.findByEventId(eventId);
    }
}