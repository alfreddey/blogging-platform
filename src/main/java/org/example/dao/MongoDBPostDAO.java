package org.example.dao;

import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.search.SearchOperator;
import com.mongodb.client.model.search.SearchPath;
import org.bson.types.ObjectId;
import org.example.interfaces.dao.PostDAO;

import static com.mongodb.client.model.Filters.eq;

import org.bson.Document;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import org.example.interfaces.dao.UserDAO;
import org.example.models.Comment;
import org.example.models.Post;
import org.example.models.User;

import java.util.ArrayList;
import java.util.List;

public class MongoDBPostDAO implements PostDAO {
    private final MongoCollection<Document> postCollection;
    private final UserDAO userDAO;

    private final String DATABASE_NAME = "blogging_platform";
    private final String COLLECTION_NAME = "posts";

    public MongoDBPostDAO(UserDAO userDAO, MongoCollection<Document> postCollection) {
        this.postCollection = postCollection;
        this.userDAO = userDAO;
    }

    @Override
    public void insert(Post post) {
        User author = userDAO.getByEmail(post.getAuthorEmail());

        if (author == null) {
            throw new IllegalArgumentException("Author with email " + post.getAuthorEmail() + " does not exist.");
        }

        List<String> tags = post.getTags();

        if (tags == null) {
            tags = new ArrayList<>();
        }

        var objectId = new ObjectId();

        post.setId(objectId.toHexString());

        Document newPost = new Document()
                .append("_id", objectId) // must be ObjectId
                .append("title", post.getTitle())
                .append("content", post.getContent())
                .append("authorId", new ObjectId(author.getId()))
                .append("authorEmail", post.getAuthorEmail())
                .append("likes", 0)
                .append("tags", tags) // must be Array
                .append("comments", new ArrayList<Document>())
                .append("createdAt", new java.util.Date()); // must be Date

        postCollection.insertOne(newPost);
    }


    public List<Post> search(String searchTerm) {
        List<Post> results = new ArrayList<>();

        postCollection.aggregate(
                List.of(
                        Aggregates.search(
                                SearchOperator.text(SearchPath.wildcardPath("*"), searchTerm)
                        )
                )
        ).forEach(doc -> results.add(documentToPost(doc)));

        return results;
    }

    public Document get(String field, String value) {
        return postCollection.find(eq(field, value)).first();
    }

    @Override
    public Post getById(String postId) {
        Document doc = postCollection.find(eq("_id", new ObjectId(postId))).first();

        if (doc != null) {
            return documentToPost(doc);
        } else {
            return null;
        }
    }

    public List<Post> getByAuthorEmail(String authorEmail) {
        List<Post> results = new ArrayList<>();
        FindIterable<Document> docs = postCollection.find(eq("authorEmail", authorEmail));

        try (MongoCursor<Document> it = docs.iterator()) {
            while (it.hasNext()) {
                Document d = it.next();
                results.add(documentToPost(d));
            }
        }

        return results;
    }

    @Override
    public void update(String postId, String newTitle, String newContent) {
        Document updateFields = new Document();

        if (newTitle != null) {
            updateFields.append("title", newTitle);
        }

        if (newContent != null) {
            updateFields.append("content", newContent);
        }

        if (!updateFields.isEmpty()) {
            postCollection.updateOne(
                    eq("_id", new ObjectId(postId)),
                    new Document("$set", updateFields)
            );
        }
    }

    @Override
    public void delete(String postId) {
        postCollection.deleteOne(eq("_id", new ObjectId(postId)));
    }

    @Override
    public List<Post> getAll(int limit) {
        List<Post> results = new ArrayList<>();
        FindIterable<Document> docs = postCollection.find().limit(limit);

        try (MongoCursor<Document> it = docs.iterator()) {
            while (it.hasNext()) {
                Document d = it.next();
                results.add(documentToPost(d));
            }
        }

        return results;
    }

    private Post documentToPost(Document doc) {
        var post = new Post();

        post.setId(doc.getObjectId("_id").toHexString());
        post.setCreatedAt(doc.getObjectId("_id").toHexString());
        post.setTitle(doc.getString("title"));
        post.setContent(doc.getString("content"));
        post.setLikes(doc.getInteger("likes", 0));
        post.setAuthorEmail(doc.getString("authorEmail"));
        post.setTags((List<String>) doc.get("tags"));

        List<Document> commentDocs = doc.getList("comments", Document.class);

        if (commentDocs != null) {
            List<Comment> comments = commentDocs.stream()
                    .map(cDoc -> new Comment(
                            cDoc.getString("text"),
                            cDoc.getString("authorEmail")))
                    .toList();
            post.setComments(new ArrayList<>(comments));
        }

        return post;
    }
}
