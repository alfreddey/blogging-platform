package org.example.utils.mongo;

import com.mongodb.MongoException;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.*;
import com.mongodb.client.model.*;
import org.bson.BsonArray;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.*;

public class CreateEmbeddings {

    public static void main(String[] args) {

        String uri = System.getenv("MONGODB_URI");
        if (uri == null || uri.isEmpty()) {
            throw new RuntimeException("MONGODB_URI env variable is not set or is empty.");
        }

        try (MongoClient mongoClient = MongoClients.create(uri)) {

            MongoDatabase database = mongoClient.getDatabase("blogging_platform");
            MongoCollection<Document> collection = database.getCollection("posts");

            // Only process docs without embeddings
            Bson filterCriteria = Filters.exists("embeddings", false);

            try (MongoCursor<Document> cursor = collection.find(filterCriteria).limit(10).iterator()) {

                List<Object> documentIds = new ArrayList<>();
                List<BsonArray> embeddingsToUpdate = new ArrayList<>();
                EmbeddingProvider embeddingProvider = new EmbeddingProvider();

                while (cursor.hasNext()) {
                    Document doc = cursor.next();
                    String title = doc.getString("title");
                    String content = doc.getString("content");
                    String authorName = doc.getString("authorName") != null
                            ? doc.getString("authorName")
                            : "Unknown Author";
                    List<String> tags = doc.getList("tags", String.class, new ArrayList<>());

                    // Combine fields for semantic embedding
                    String combinedText = truncate(title + "\n" + content + "\n" + authorName + "\n" + String.join(" ", tags), 4000);

                    if (combinedText.isBlank()) {
                        System.out.println("Skipping document _id=" + doc.get("_id") + " (blank content)");
                        continue;
                    }

                    // Generate embedding
                    BsonArray embedding = embeddingProvider.getPostEmbedding(title, content, authorName, tags);

                    // Add for bulk update
                    documentIds.add(doc.get("_id"));
                    embeddingsToUpdate.add(embedding);
                }

                if (!documentIds.isEmpty()) {
                    List<WriteModel<Document>> updateDocuments = new ArrayList<>();
                    for (int i = 0; i < documentIds.size(); i++) {
                        updateDocuments.add(
                                new UpdateOneModel<>(
                                        Filters.eq("_id", documentIds.get(i)),
                                        Updates.set("embeddings", embeddingsToUpdate.get(i))
                                )
                        );
                    }

                    try {
                        BulkWriteOptions options = new BulkWriteOptions().ordered(false);
                        BulkWriteResult result = collection.bulkWrite(updateDocuments, options);
                        System.out.println("Added embeddings to " + result.getModifiedCount() + " documents.");
                    } catch (MongoException me) {
                        throw new RuntimeException("Failed to update documents", me);
                    }
                } else {
                    System.out.println("No documents to update.");
                }

            }

        } catch (Exception e) {
            throw new RuntimeException("Operation failed", e);
        }
    }

    private static String truncate(String text, int maxChars) {
        return text.length() <= maxChars ? text : text.substring(0, maxChars);
    }
}




//package org.example.utils;
//
//import com.mongodb.MongoException;
//import com.mongodb.bulk.BulkWriteResult;
//import com.mongodb.client.*;
//import com.mongodb.client.model.*;
//import org.bson.BsonArray;
//import org.bson.Document;
//import org.bson.conversions.Bson;
//
//import java.util.*;
//
//public class CreateEmbeddings {
//
//    public static void main(String[] args) {
//
//        String uri = System.getenv("MONGODB_URI");
//        if (uri == null || uri.isEmpty()) {
//            throw new RuntimeException("MONGODB_URI env variable is not set or is empty.");
//        }
//
//        try (MongoClient mongoClient = MongoClients.create(uri)) {
//
//            MongoDatabase database = mongoClient.getDatabase("blogging_platform");
//            MongoCollection<Document> collection = database.getCollection("posts");
//
//            // Only process docs without embeddings
//            Bson filterCriteria = Filters.exists("embeddings", false);
//
//            try (MongoCursor<Document> cursor = collection.find(filterCriteria).limit(3).iterator()) {
//
//                List<String> fullTexts = new ArrayList<>();
//                List<Object> documentIds = new ArrayList<>();
//
//                while (cursor.hasNext()) {
//                    Document document = cursor.next();
//
//                    String combinedText = truncate(buildTextFromDocument(document), 4000);
//                    if (!combinedText.isBlank()) {
//                        fullTexts.add(combinedText);
//                        documentIds.add(document.get("_id"));
//                    }
//                }
//
//                System.out.println("Generating embeddings for " + fullTexts.size() + " documents...");
//                EmbeddingProvider embeddingProvider = new EmbeddingProvider();
//                List<BsonArray> embeddings = embeddingProvider.getEmbeddings(fullTexts);
//
//                List<WriteModel<Document>> updateDocuments = new ArrayList<>();
//
//                for (int i = 0; i < documentIds.size(); i++) {
//                    updateDocuments.add(
//                            new UpdateOneModel<>(
//                                    Filters.eq("_id", documentIds.get(i)),
//                                    Updates.set("embeddings", embeddings.get(i))
//                            )
//                    );
//                }
//
//                try {
//                    BulkWriteOptions options = new BulkWriteOptions().ordered(false);
//                    BulkWriteResult result = collection.bulkWrite(updateDocuments, options);
//                    System.out.println("Added embeddings to " + result.getModifiedCount() + " documents.");
//                } catch (MongoException me) {
//                    throw new RuntimeException("Failed to update documents", me);
//                }
//
//            }
//
//        } catch (Exception e) {
//            throw new RuntimeException("Operation failed", e);
//        }
//    }
//
//    // Flattens all fields into a single string for embedding
//    private static String buildTextFromDocument(Document doc) {
//        StringBuilder sb = new StringBuilder();
//
//        for (Map.Entry<String, Object> entry : doc.entrySet()) {
//            String key = entry.getKey();
//
//            // Skip system / embedding fields
//            if (key.equals("_id") || key.equals("embeddings")) {
//                continue;
//            }
//
//            Object value = entry.getValue();
//            if (value != null) {
//                sb.append(key)
//                        .append(": ")
//                        .append(value.toString())
//                        .append(" ");
//            }
//        }
//
//        return sb.toString().trim();
//    }
//
//    private static String truncate(String text, int maxChars) {
//        return text.length() <= maxChars ? text : text.substring(0, maxChars);
//    }
//
//}
