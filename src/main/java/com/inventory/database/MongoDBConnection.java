package com.inventory.database;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * MongoDB Atlas connection manager using Singleton pattern.
 * Manages database connection lifecycle.
 */
public class MongoDBConnection {
    private static MongoDBConnection instance;
    private MongoClient mongoClient;
    private MongoDatabase database;
    private static final String CONFIG_FILE = "config.properties";

    /**
     * Private constructor for Singleton pattern
     */
    private MongoDBConnection() {
        try {
            initializeConnection();
        } catch (Exception e) {
            System.err.println("Failed to initialize MongoDB connection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gets the singleton instance
     * 
     * @return MongoDBConnection instance
     */
    public static synchronized MongoDBConnection getInstance() {
        if (instance == null) {
            instance = new MongoDBConnection();
        }
        return instance;
    }

    /**
     * Initializes the MongoDB Atlas connection
     */
    private void initializeConnection() throws IOException {
        Properties properties = loadProperties();

        // Check if MongoDB is enabled
        String enabled = properties.getProperty("mongodb.enabled", "true");
        if ("false".equalsIgnoreCase(enabled)) {
            System.out.println("MongoDB is DISABLED - using in-memory storage");
            mongoClient = null;
            database = null;
            return;
        }

        String connectionTemplate = properties.getProperty("mongodb.connection.string");
        String password = properties.getProperty("mongodb.password");
        String databaseName = properties.getProperty("mongodb.database.name");

        // Replace password placeholder
        String connectionString = connectionTemplate.replace("<db_password>", password);

        // Create MongoDB client settings
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(connectionString))
                .build();

        // Create MongoDB client
        mongoClient = MongoClients.create(settings);

        // Get database
        database = mongoClient.getDatabase(databaseName);

        System.out.println("Successfully connected to MongoDB!");
        System.out.println("Database: " + databaseName);
    }

    /**
     * Loads configuration properties
     * 
     * @return Properties object
     */
    private Properties loadProperties() throws IOException {
        Properties properties = new Properties();

        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IOException("Unable to find " + CONFIG_FILE);
            }
            properties.load(input);
        }

        return properties;
    }

    /**
     * Gets the MongoDB database instance
     * 
     * @return MongoDatabase
     */
    public MongoDatabase getDatabase() {
        return database;
    }

    /**
     * Gets the MongoDB client
     * 
     * @return MongoClient
     */
    public MongoClient getMongoClient() {
        return mongoClient;
    }

    /**
     * Closes the MongoDB connection
     */
    public void closeConnection() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("MongoDB connection closed.");
        }
    }

    /**
     * Tests the database connection
     * 
     * @return true if connection is successful or MongoDB is disabled
     */
    public boolean testConnection() {
        if (database == null) {
            // MongoDB is disabled, return true to allow app to continue
            return true;
        }

        try {
            // Try to get database stats
            database.runCommand(new org.bson.Document("ping", 1));
            return true;
        } catch (Exception e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        }
    }
}
