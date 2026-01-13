package com.inventory.database;

import com.inventory.model.Vendor;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for Vendor operations. Supports MongoDB and In-memory.
 */
public class VendorRepository {
    private final MongoCollection<Document> vendorCollection;
    private final List<Vendor> inMemoryVendors;
    private final boolean mongoEnabled;

    public VendorRepository(MongoDatabase database) {
        if (database != null) {
            this.vendorCollection = database.getCollection("vendors");
            this.mongoEnabled = true;
            this.inMemoryVendors = null;
        } else {
            this.vendorCollection = null;
            this.mongoEnabled = false;
            this.inMemoryVendors = new ArrayList<>();
        }
    }

    public void addVendor(Vendor vendor) {
        if (mongoEnabled) {
            vendorCollection.replaceOne(
                    Filters.eq("vendorId", vendor.getVendorId()),
                    vendorToDocument(vendor),
                    new ReplaceOptions().upsert(true));
        } else {
            inMemoryVendors.removeIf(v -> v.getVendorId().equals(vendor.getVendorId()));
            inMemoryVendors.add(vendor);
        }
    }

    public List<Vendor> getAllVendors() {
        if (mongoEnabled) {
            List<Vendor> vendors = new ArrayList<>();
            for (Document doc : vendorCollection.find()) {
                vendors.add(documentToVendor(doc));
            }
            return vendors;
        } else {
            return new ArrayList<>(inMemoryVendors);
        }
    }

    public Vendor getVendorById(String vendorId) {
        if (mongoEnabled) {
            Document doc = vendorCollection.find(Filters.eq("vendorId", vendorId)).first();
            return doc != null ? documentToVendor(doc) : null;
        } else {
            return inMemoryVendors.stream()
                    .filter(v -> v.getVendorId().equals(vendorId))
                    .findFirst()
                    .orElse(null);
        }
    }

    private Document vendorToDocument(Vendor vendor) {
        return new Document("vendorId", vendor.getVendorId())
                .append("name", vendor.getName())
                .append("description", vendor.getDescription())
                .append("contact", vendor.getContact())
                .append("email", vendor.getEmail())
                .append("address", vendor.getAddress());
    }

    private Vendor documentToVendor(Document doc) {
        return new Vendor(
                doc.getString("vendorId"),
                doc.getString("name"),
                doc.getString("description"),
                doc.getString("contact"),
                doc.getString("email"),
                doc.getString("address"));
    }
}
