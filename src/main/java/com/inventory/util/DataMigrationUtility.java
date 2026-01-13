package com.inventory.util;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import com.inventory.database.MongoDBConnection;

/**
 * Utility class to perform data migration on existing MongoDB records.
 */
public class DataMigrationUtility {

    public static void migrateProducts() {
        MongoDatabase db = MongoDBConnection.getInstance().getDatabase();
        if (db == null) {
            System.out.println("Migration skipped: Database not connected.");
            return;
        }

        MongoCollection<Document> collection = db.getCollection("products");

        System.out.println("Starting migration: Adding missing vendorId to products...");

        // Add vendorId="None" for all documents where it doesn't exist
        long count = collection.updateMany(
                Filters.exists("vendorId", false),
                Updates.set("vendorId", "None")).getModifiedCount();

        System.out.println("Migration complete. Updated " + count + " products.");
    }
}
