package cl.duoc.purchase_service.service;

import cl.duoc.purchase_service.entity.Purchase;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class TicketPdfService {

    private final S3Service s3Service;

    public TicketPdfService(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    public String generateAndUpload(Purchase purchase) {
        UUID ticketId = UUID.fromString(purchase.getPurchaseCode());

        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, output);
            document.open();

            Paragraph title = new Paragraph("Ticket de compra");
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph("Codigo: " + purchase.getPurchaseCode()));
            document.add(new Paragraph("Usuario: " + purchase.getUserId()));
            document.add(new Paragraph("Evento: " + purchase.getEventId()));
            document.add(new Paragraph("Cantidad: " + purchase.getQuantity()));
            document.add(new Paragraph("Precio unitario: " + purchase.getUnitPrice()));
            document.add(new Paragraph("Total: " + purchase.getTotal()));
            document.add(new Paragraph("Estado: " + purchase.getStatus()));
        } catch (DocumentException exception) {
            throw new IllegalStateException("No se pudo generar el PDF del ticket", exception);
        } finally {
            document.close();
        }

        return s3Service.uploadTicketPdf(ticketId, output.toByteArray());
    }
}
