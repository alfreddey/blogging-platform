package org.example.config;

import com.mongodb.ConnectionString;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

public class MongoConfig {
    private static final String CONNECTION_STRING = System.getenv("MONGODB_URI");
    private static MongoClient mongoClient;

    public static MongoClient getMongoClient() {
        if (mongoClient == null) {
            synchronized (MongoConfig.class) {
                if (mongoClient == null) {
                    ConnectionString connString = new ConnectionString(CONNECTION_STRING);

                    mongoClient = MongoClients.create(connString);
                }
            }
        }

        return mongoClient;
    }

    public static void closeConnection() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
        }
    }
}