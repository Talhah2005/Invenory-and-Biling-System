package com.inventory.service;

import com.inventory.model.Product;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

/**
 * Service for generating inventory reports and PDF documents.
 */
public class ReportService {

    public enum StockLevel {
        CRITICAL("Critical", new Color(255, 107, 107)),
        LOW("Low", new Color(255, 159, 67)),
        MID("Mid-Level", new Color(84, 160, 255)),
        HIGH("High", new Color(29, 209, 161)),
        OUT_OF_STOCK("Out of Stock", new Color(127, 140, 141));

        private final String label;
        private final Color color;

        StockLevel(String label, Color color) {
            this.label = label;
            this.color = color;
        }

        public String getLabel() {
            return label;
        }

        public Color getColor() {
            return color;
        }
    }

    public StockLevel getStockLevel(int stock) {
        if (stock == 0)
            return StockLevel.OUT_OF_STOCK;
        if (stock <= 5)
            return StockLevel.CRITICAL;
        if (stock <= 20)
            return StockLevel.LOW;
        if (stock <= 50)
            return StockLevel.MID;
        return StockLevel.HIGH;
    }

    public String generateTextReport(List<Product> products, Map<String, String> vendorMap) {
        StringBuilder report = new StringBuilder();
        report.append("=========================================\n");
        report.append("       INVENTORY STOCK STATUS REPORT      \n");
        report.append("=========================================\n\n");

        Map<StockLevel, List<Product>> categorized = products.stream()
                .collect(Collectors.groupingBy(p -> getStockLevel(p.getStock())));

        for (StockLevel level : StockLevel.values()) {
            List<Product> levelProducts = categorized.get(level);
            if (levelProducts != null && !levelProducts.isEmpty()) {
                report.append(level.getLabel().toUpperCase()).append(":\n");
                for (Product p : levelProducts) {
                    String vendorName = vendorMap != null ? vendorMap.getOrDefault(p.getVendorId(), "None") : "None";
                    report.append(" - ").append(p.getName())
                            .append(" (ID: ").append(p.getProductId()).append(")")
                            .append(" - Stock: ").append(p.getStock())
                            .append(" - Vendor: ").append(vendorName).append("\n");
                }
                report.append("\n");
            }
        }

        return report.toString();
    }

    public void generatePdfReport(List<Product> products, Map<String, String> vendorMap, java.io.File targetFile)
            throws IOException {
        Document document = new Document(PageSize.A4);

        try (FileOutputStream fos = new FileOutputStream(targetFile)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            // Header
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, Color.DARK_GRAY);
            Paragraph title = new Paragraph("Inventory Stock Status Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            Paragraph date = new Paragraph(
                    "Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            date.setAlignment(Element.ALIGN_RIGHT);
            date.setSpacingAfter(30);
            document.add(date);

            // Table
            PdfPTable table = new PdfPTable(6); // Increased to 6 columns
            table.setWidthPercentage(100);
            table.setWidths(new float[] { 10, 25, 10, 10, 25, 20 }); // Adjusted widths

            // Table Headers
            addHeaderCell(table, "ID");
            addHeaderCell(table, "Product Name");
            addHeaderCell(table, "Price");
            addHeaderCell(table, "Stock");
            addHeaderCell(table, "Vendor");
            addHeaderCell(table, "Status");

            // Table Data
            for (Product p : products) {
                StockLevel level = getStockLevel(p.getStock());

                table.addCell(p.getProductId());
                table.addCell(p.getName());
                table.addCell(String.format("$%.2f", p.getPrice()));
                table.addCell(String.valueOf(p.getStock()));

                String vendorName = vendorMap != null ? vendorMap.getOrDefault(p.getVendorId(), "None") : "None";
                table.addCell(vendorName);

                PdfPCell statusCell = new PdfPCell(new Phrase(level.getLabel()));
                statusCell.setBackgroundColor(level.getColor());
                statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(statusCell);
            }

            document.add(table);
            document.close();
        }
    }

    public void generateReceiptPdf(com.inventory.model.Bill bill, java.io.File targetFile) throws IOException {
        Document document = new Document(PageSize.A4);

        try (FileOutputStream fos = new FileOutputStream(targetFile)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            // Store Header
            Font storeNameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, Color.DARK_GRAY);
            Paragraph storeName = new Paragraph("INVENTORY MANAGEMENT SYSTEM", storeNameFont);
            storeName.setAlignment(Element.ALIGN_CENTER);
            document.add(storeName);

            Paragraph subtitle = new Paragraph("Mini POS System - Invoice");
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);

            // Bill Info
            Paragraph billInfo = new Paragraph();
            billInfo.add(new Phrase("Bill No: " + bill.getBillId() + "\n"));
            billInfo.add(new Phrase(
                    "Date: " + bill.getBillDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")) + "\n"));
            if (bill.getCustomerName() != null && !bill.getCustomerName().isEmpty()) {
                billInfo.add(new Phrase("Customer: " + bill.getCustomerName() + "\n"));
            }
            billInfo.setSpacingAfter(20);
            document.add(billInfo);

            // Items Table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[] { 40, 20, 20, 20 });

            // Table Headers
            addHeaderCell(table, "Item Description");
            addHeaderCell(table, "Qty");
            addHeaderCell(table, "Price");
            addHeaderCell(table, "Amount");

            // Table Data
            for (com.inventory.model.BillItem item : bill.getItems()) {
                table.addCell(item.getProduct().getName());
                table.addCell(String.valueOf(item.getQuantity()));
                table.addCell(String.format("$%.2f", item.getProduct().getPrice()));
                table.addCell(String.format("$%.2f", item.getSubtotal()));
            }

            document.add(table);

            // Summary Section
            Paragraph summary = new Paragraph();
            summary.setAlignment(Element.ALIGN_RIGHT);
            summary.setSpacingBefore(20);
            summary.add(new Phrase(String.format("Subtotal: $%.2f\n", bill.getSubtotal())));
            summary.add(new Phrase(String.format("Tax (18%%): $%.2f\n", bill.getTax())));
            if (bill.getDiscount() > 0) {
                summary.add(new Phrase(String.format("Discount: -$%.2f\n", bill.getDiscount())));
            }

            Font totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.BLACK);
            Paragraph total = new Paragraph(String.format("TOTAL: $%.2f", bill.getTotalAmount()), totalFont);
            total.setAlignment(Element.ALIGN_RIGHT);

            document.add(summary);
            document.add(total);

            // Footer
            Paragraph footer = new Paragraph("\n\nThank you for your business!",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12));
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
        }
    }

    private void addHeaderCell(PdfPTable table, String text) {
        PdfPCell header = new PdfPCell(
                new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE)));
        header.setBackgroundColor(Color.BLACK);
        header.setHorizontalAlignment(Element.ALIGN_CENTER);
        header.setPadding(5);
        table.addCell(header);
    }
}
