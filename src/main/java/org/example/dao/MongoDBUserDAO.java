package org.example.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.types.ObjectId;
import org.example.config.MongoConfig;
import org.example.interfaces.dao.UserDAO;
import org.example.models.RegularUser;
import org.example.models.User;

import org.bson.Document;

import static com.mongodb.client.model.Filters.eq;

public class MongoDBUserDAO implements UserDAO {
    public MongoCollection<Document> userCollection;
    private final String DATABASE_NAME = "blogging_platform";
    private final String COLLECTION_NAME = "users";

    public MongoDBUserDAO() {
        MongoDatabase mongoDatabase = MongoConfig.getMongoClient().getDatabase(DATABASE_NAME);
        this.userCollection = mongoDatabase.getCollection(COLLECTION_NAME);
    }

    @Override
    public User getById(String id) {
        var user = userCollection.find(eq("_id", new ObjectId(id)));

        if (user.first() != null) {
            return documentToRegularUser(user.first());
        }

        return null;
    }

    private User documentToRegularUser(Document doc) {
        if (doc == null) {
            return null;
        }

        User user = new RegularUser();

        user.setId(doc.getObjectId("_id").toHexString());
        user.setName(doc.getString("name"));
        user.setEmail(doc.getString("email"));
        user.setPassword(doc.getString("password"));

        return user;
    }

    @Override
    public User getByEmail(String email) {
        var user = userCollection.find(eq("email", email));

        if (user.first() != null) {
            return documentToRegularUser(user.first());
        }

        return null;
    }

}
