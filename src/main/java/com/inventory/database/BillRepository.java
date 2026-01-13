package com.inventory.database;

import com.inventory.exception.DatabaseException;
import com.inventory.model.Bill;
import com.inventory.model.BillItem;
import com.inventory.model.Product;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Repository for Bill CRUD operations with MongoDB.
 */
public class BillRepository {
    private final MongoCollection<Document> collection;
    private final MongoDatabase database;
    private final ProductRepository productRepository;

    /**
     * Constructor
     */
    public BillRepository() {
        this.database = MongoDBConnection.getInstance().getDatabase();
        this.collection = database.getCollection("bills");
        this.productRepository = new ProductRepository();
    }

    /**
     * Saves a bill to the database
     * 
     * @param bill Bill to save
     * @throws DatabaseException if save fails
     */
    public void saveBill(Bill bill) throws DatabaseException {
        try {
            Document doc = billToDocument(bill);
            collection.insertOne(doc);
            System.out.println("Bill saved: " + bill.getBillId());
        } catch (Exception e) {
            throw new DatabaseException("saveBill", "Failed to save bill: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a bill by ID
     * 
     * @param billId Bill ID
     * @return Bill or null if not found
     * @throws DatabaseException if query fails
     */
    public Bill findBillById(String billId) throws DatabaseException {
        try {
            Document doc = collection.find(Filters.eq("billId", billId)).first();
            return doc != null ? documentToBill(doc) : null;
        } catch (Exception e) {
            throw new DatabaseException("findBillById", "Failed to find bill: " + e.getMessage(), e);
        }
    }

    /**
     * Gets all bills
     * 
     * @return List of all bills
     * @throws DatabaseException if query fails
     */
    public List<Bill> getAllBills() throws DatabaseException {
        try {
            List<Bill> bills = new ArrayList<>();
            for (Document doc : collection.find()) {
                bills.add(documentToBill(doc));
            }
            return bills;
        } catch (Exception e) {
            throw new DatabaseException("getAllBills", "Failed to retrieve bills: " + e.getMessage(), e);
        }
    }

    /**
     * Gets bills within a date range
     * 
     * @param startDate Start date
     * @param endDate   End date
     * @return List of bills in the date range
     * @throws DatabaseException if query fails
     */
    public List<Bill> getBillsByDateRange(LocalDateTime startDate, LocalDateTime endDate) throws DatabaseException {
        try {
            List<Bill> bills = new ArrayList<>();
            Date start = Date.from(startDate.atZone(ZoneId.systemDefault()).toInstant());
            Date end = Date.from(endDate.atZone(ZoneId.systemDefault()).toInstant());

            for (Document doc : collection.find(Filters.and(
                    Filters.gte("billDate", start),
                    Filters.lte("billDate", end)))) {
                bills.add(documentToBill(doc));
            }
            return bills;
        } catch (Exception e) {
            throw new DatabaseException("getBillsByDateRange", "Failed to get bills by date range: " + e.getMessage(),
                    e);
        }
    }

    /**
     * Converts Bill to MongoDB Document
     * 
     * @param bill Bill to convert
     * @return MongoDB Document
     */
    private Document billToDocument(Bill bill) {
        List<Document> itemDocs = new ArrayList<>();
        for (BillItem item : bill.getItems()) {
            Document itemDoc = new Document()
                    .append("productId", item.getProduct().getProductId())
                    .append("productName", item.getProduct().getName())
                    .append("quantity", item.getQuantity())
                    .append("price", item.getProduct().getPrice())
                    .append("subtotal", item.getSubtotal());
            itemDocs.add(itemDoc);
        }

        return new Document()
                .append("billId", bill.getBillId())
                .append("billDate", Date.from(bill.getBillDate().atZone(ZoneId.systemDefault()).toInstant()))
                .append("customerName", bill.getCustomerName())
                .append("items", itemDocs)
                .append("subtotal", bill.getSubtotal())
                .append("tax", bill.getTax())
                .append("discount", bill.getDiscount())
                .append("totalAmount", bill.getTotalAmount());
    }

    /**
     * Converts MongoDB Document to Bill
     * 
     * @param doc MongoDB Document
     * @return Bill object
     */
    private Bill documentToBill(Document doc) throws DatabaseException {
        Bill bill = new Bill();
        bill.setBillId(doc.getString("billId"));

        Date billDate = doc.getDate("billDate");
        bill.setBillDate(LocalDateTime.ofInstant(billDate.toInstant(), ZoneId.systemDefault()));

        bill.setCustomerName(doc.getString("customerName"));

        // Convert items
        List<Document> itemDocs = (List<Document>) doc.get("items");
        List<BillItem> items = new ArrayList<>();

        for (Document itemDoc : itemDocs) {
            String productId = itemDoc.getString("productId");
            Product product = productRepository.findById(productId);

            if (product == null) {
                // Create a minimal product if not found in database
                product = new com.inventory.model.GroceryProduct();
                product.setProductId(productId);
                product.setName(itemDoc.getString("productName"));
                product.setPrice(itemDoc.getDouble("price"));
            }

            BillItem item = new BillItem(product, itemDoc.getInteger("quantity"));
            items.add(item);
        }

        bill.setItems(items);

        return bill;
    }
}
