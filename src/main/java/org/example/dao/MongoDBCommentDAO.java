package org.example.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.example.config.MongoConfig;
import org.example.interfaces.dao.CommentDAO;
import org.example.models.Comment;

import java.util.ArrayList;
import java.util.Date;

public class MongoDBCommentDAO implements CommentDAO {
    private final MongoCollection<Document> postCollection;

    public MongoDBCommentDAO() {
        this.postCollection = MongoConfig
                .getMongoClient()
                .getDatabase("blogging_platform")
                .getCollection("posts");
    }

    @Override
    public void insert(String postId, Comment comment) {
        postCollection.updateOne(
                Filters.eq("_id", new ObjectId(postId)),
                Updates.push("comments", new Document()
                        .append("authorId", new ObjectId(comment.getAuthorId()))
                        .append("text", comment.getCommentText())
                        .append("createdAt", new Date())
                        .append("replies", new ArrayList<Document>())
                )
        );
    }
}
