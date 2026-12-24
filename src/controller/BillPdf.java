package controller;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import model.Bill;

/**
 * Makes a PDF file of one bill.
 *
 * @author abhas
 */
public class BillPdf {

    private static final Color TEAL = new Color(14, 124, 134);
    private static final Color LIGHT_TEAL = new Color(225, 240, 241);

    private final Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, TEAL);
    private final Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
    private final Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

    public void save(Bill bill, File file) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            Document document = new Document(PageSize.A5);
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph("Medica Hub", titleFont));
            document.add(new Paragraph("Hospital bill", boldFont));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Bill no: " + bill.getBillId(), normalFont));
            document.add(new Paragraph("Patient: " + bill.getPatientName(), normalFont));
            document.add(new Paragraph("Date: " + bill.getCreatedAt(), normalFont));
            document.add(new Paragraph(" "));
            document.add(makeTable(bill));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Status: " + bill.getStatus(), boldFont));
            if (bill.getPaidAt() != null) {
                document.add(new Paragraph("Paid on: " + bill.getPaidAt(), normalFont));
            }
            document.close();
        }
    }

    private PdfPTable makeTable(Bill bill) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        addRow(table, "Item", "Amount", boldFont, LIGHT_TEAL);
        addRow(table, "Consultation", money(bill.getConsultationFee()), normalFont, Color.WHITE);
        addRow(table, "Treatment", money(bill.getTreatmentFee()), normalFont, Color.WHITE);
        addRow(table, "Other charges", money(bill.getOtherCharges()), normalFont, Color.WHITE);
        addRow(table, "Total", money(bill.getTotal()), boldFont, LIGHT_TEAL);
        return table;
    }

    private void addRow(PdfPTable table, String item, String amount, Font font, Color color) {
        PdfPCell itemCell = new PdfPCell(new Phrase(item, font));
        itemCell.setBackgroundColor(color);
        itemCell.setPadding(7);
        table.addCell(itemCell);
        PdfPCell amountCell = new PdfPCell(new Phrase(amount, font));
        amountCell.setBackgroundColor(color);
        amountCell.setPadding(7);
        amountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(amountCell);
    }

    private String money(double amount) {
        return String.format("Rs %,.2f", amount);
    }
}
