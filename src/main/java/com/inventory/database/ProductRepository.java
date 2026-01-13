package com.inventory.database;

import com.inventory.exception.DatabaseException;
import com.inventory.model.*;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for Product CRUD operations with MongoDB.
 * Demonstrates GENERICS with type-safe product operations.
 */
public class ProductRepository {
    private final MongoCollection<Document> collection;
    private final MongoDatabase database;
    private final InMemoryProductRepository inMemoryRepo;
    private final boolean useInMemory;

    /**
     * Constructor
     */
    public ProductRepository() {
        this.database = MongoDBConnection.getInstance().getDatabase();
        this.useInMemory = (database == null);

        if (useInMemory) {
            this.collection = null;
            this.inMemoryRepo = new InMemoryProductRepository();
            System.out.println("Using IN-MEMORY storage (MongoDB disabled)");
        } else {
            this.collection = database.getCollection("products");
            this.inMemoryRepo = null;
        }
    }

    /**
     * Saves a product to the database
     * Demonstrates EXCEPTION HANDLING
     * 
     * @param product Product to save
     * @throws DatabaseException if save fails
     */
    public void save(Product product) throws DatabaseException {
        if (useInMemory) {
            inMemoryRepo.save(product);
            return;
        }

        try {
            Document doc = productToDocument(product);
            collection.insertOne(doc);
            System.out.println("Product saved: " + product.getProductId());
        } catch (Exception e) {
            throw new DatabaseException("save", "Failed to save product: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a product by ID
     * 
     * @param productId Product ID
     * @return Product or null if not found
     * @throws DatabaseException if query fails
     */
    public Product findById(String productId) throws DatabaseException {
        if (useInMemory) {
            try {
                return inMemoryRepo.findById(productId);
            } catch (com.inventory.exception.ProductNotFoundException e) {
                return null;
            }
        }

        try {
            Document doc = collection.find(Filters.eq("productId", productId)).first();
            return doc != null ? documentToProduct(doc) : null;
        } catch (Exception e) {
            throw new DatabaseException("findById", "Failed to find product: " + e.getMessage(), e);
        }
    }

    /**
     * Finds all products
     * Demonstrates GENERICS with List<Product>
     * 
     * @return List of all products
     * @throws DatabaseException if query fails
     */
    public List<Product> findAll() throws DatabaseException {
        if (useInMemory) {
            return inMemoryRepo.findAll();
        }

        try {
            List<Product> products = new ArrayList<>(); // GENERICS
            for (Document doc : collection.find()) {
                products.add(documentToProduct(doc));
            }
            return products;
        } catch (Exception e) {
            throw new DatabaseException("findAll", "Failed to retrieve products: " + e.getMessage(), e);
        }
    }

    /**
     * Finds products by category
     * 
     * @param category Product category
     * @return List of products in the category
     * @throws DatabaseException if query fails
     */
    public List<Product> findByCategory(Category category) throws DatabaseException {
        try {
            List<Product> products = new ArrayList<>();
            for (Document doc : collection.find(Filters.eq("category", category.name()))) {
                products.add(documentToProduct(doc));
            }
            return products;
        } catch (Exception e) {
            throw new DatabaseException("findByCategory", "Failed to find products by category: " + e.getMessage(), e);
        }
    }

    /**
     * Updates a product
     * 
     * @param product Product to update
     * @throws DatabaseException if update fails
     */
    public void update(Product product) throws DatabaseException {
        if (useInMemory) {
            try {
                inMemoryRepo.update(product);
            } catch (com.inventory.exception.ProductNotFoundException e) {
                throw new DatabaseException("update", e.getMessage(), e);
            }
            return;
        }

        try {
            Document doc = productToDocument(product);
            collection.replaceOne(Filters.eq("productId", product.getProductId()), doc);
            System.out.println("Product updated: " + product.getProductId());
        } catch (Exception e) {
            throw new DatabaseException("update", "Failed to update product: " + e.getMessage(), e);
        }
    }

    /**
     * Updates only the stock of a product
     * 
     * @param productId Product ID
     * @param newStock  New stock value
     * @throws DatabaseException if update fails
     */
    public void updateStock(String productId, int newStock) throws DatabaseException {
        if (useInMemory) {
            // Already handled by inMemoryRepo via update() usually,
            // but if called directly:
            try {
                Product p = inMemoryRepo.findById(productId);
                if (p != null) {
                    p.setStock(newStock);
                    inMemoryRepo.update(p);
                }
            } catch (Exception e) {
                throw new DatabaseException("updateStock", e.getMessage(), e);
            }
            return;
        }
        try {
            collection.updateOne(
                    Filters.eq("productId", productId),
                    Updates.set("stock", newStock));
        } catch (Exception e) {
            throw new DatabaseException("updateStock", "Failed to update stock: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a product
     * 
     * @param productId Product ID
     * @throws DatabaseException if delete fails
     */
    public void delete(String productId) throws DatabaseException {
        if (useInMemory) {
            try {
                inMemoryRepo.delete(productId);
            } catch (com.inventory.exception.ProductNotFoundException e) {
                throw new DatabaseException("delete", e.getMessage(), e);
            }
            return;
        }
        try {
            collection.deleteOne(Filters.eq("productId", productId));
            System.out.println("Product deleted: " + productId);
        } catch (Exception e) {
            throw new DatabaseException("delete", "Failed to delete product: " + e.getMessage(), e);
        }
    }

    /**
     * Gets products with low stock
     * 
     * @param threshold Stock threshold
     * @return List of low stock products
     * @throws DatabaseException if query fails
     */
    public List<Product> getLowStockProducts(int threshold) throws DatabaseException {
        try {
            List<Product> products = new ArrayList<>();
            for (Document doc : collection.find(Filters.lt("stock", threshold))) {
                products.add(documentToProduct(doc));
            }
            return products;
        } catch (Exception e) {
            throw new DatabaseException("getLowStockProducts", "Failed to get low stock products: " + e.getMessage(),
                    e);
        }
    }

    /**
     * Converts Product object to MongoDB Document
     * 
     * @param product Product to convert
     * @return MongoDB Document
     */
    private Document productToDocument(Product product) {
        Document doc = new Document()
                .append("productId", product.getProductId())
                .append("name", product.getName())
                .append("price", product.getPrice())
                .append("stock", product.getStock())
                .append("category", product.getCategory().name())
                .append("description", product.getDescription())
                .append("productType", product.getProductType())
                .append("vendorId", product.getVendorId());

        // Add type-specific fields
        if (product instanceof GroceryProduct) {
            GroceryProduct gp = (GroceryProduct) product;
            doc.append("expiryDate", gp.getExpiryDate() != null ? gp.getExpiryDate().toString() : null)
                    .append("weight", gp.getWeight())
                    .append("manufacturer", gp.getManufacturer());
        } else if (product instanceof ClothProduct) {
            ClothProduct cp = (ClothProduct) product;
            doc.append("size", cp.getSize())
                    .append("color", cp.getColor())
                    .append("material", cp.getMaterial())
                    .append("brand", cp.getBrand());
        } else if (product instanceof ElectronicsProduct) {
            ElectronicsProduct ep = (ElectronicsProduct) product;
            doc.append("warrantyPeriod", ep.getWarrantyPeriod())
                    .append("brand", ep.getBrand())
                    .append("model", ep.getModel())
                    .append("powerRating", ep.getPowerRating());
        }

        return doc;
    }

    /**
     * Converts MongoDB Document to Product object
     * Demonstrates INHERITANCE - creates appropriate subclass
     * 
     * @param doc MongoDB Document
     * @return Product object
     */
    private Product documentToProduct(Document doc) {
        String productId = doc.getString("productId");
        String name = doc.getString("name");
        double price = doc.getDouble("price");
        int stock = doc.getInteger("stock");
        String description = doc.getString("description");
        String productType = doc.getString("productType");
        String vendorId = doc.getString("vendorId");
        if (vendorId == null)
            vendorId = "None";

        if ("Grocery".equals(productType)) {
            String expiryStr = doc.getString("expiryDate");
            LocalDate expiryDate = expiryStr != null ? LocalDate.parse(expiryStr) : null;
            return new GroceryProduct(productId, name, price, stock, description, vendorId,
                    expiryDate, doc.getDouble("weight"), doc.getString("manufacturer"));
        } else if ("Clothing".equals(productType)) {
            return new ClothProduct(productId, name, price, stock, description, vendorId,
                    doc.getString("size"), doc.getString("color"), doc.getString("material"),
                    doc.getString("brand"));
        } else if ("Electronics".equals(productType)) {
            return new ElectronicsProduct(productId, name, price, stock, description, vendorId,
                    doc.getInteger("warrantyPeriod"), doc.getString("brand"), doc.getString("model"),
                    doc.getDouble("powerRating"));
        }

        return null;
    }
}
