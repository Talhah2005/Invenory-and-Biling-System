package com.inventory.database;

import com.inventory.model.User;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;

/**
 * Repository for User authentication operations with MongoDB.
 */
public class UserRepository {
    private final MongoCollection<Document> collection;

    public UserRepository() {
        MongoDatabase database = MongoDBConnection.getInstance().getDatabase();
        if (database != null) {
            this.collection = database.getCollection("users");
        } else {
            this.collection = null;
        }
    }

    public void save(User user) {
        if (collection == null)
            return;
        Document doc = new Document("email", user.getEmail())
                .append("password", user.getPassword());
        collection.insertOne(doc);
    }

    public User findByEmail(String email) {
        if (collection == null)
            return null;
        Document doc = collection.find(Filters.eq("email", email)).first();
        if (doc != null) {
            return new User(doc.getString("email"), doc.getString("password"));
        }
        return null;
    }

    public long getUserCount() {
        if (collection == null)
            return 0;
        return collection.countDocuments();
    }
}
