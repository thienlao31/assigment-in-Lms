package com.lms.repository;

import com.lms.model.Assignment;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

/** MongoDB implementation. Each assignment is one document; the "_id" field is the record id. */
public class MongoAssignmentRepository implements AssignmentRepository {
    private final MongoClient client;
    private final MongoCollection<Document> collection;

    public MongoAssignmentRepository(String uri, String databaseName, String collectionName) {
        try {
            this.client = MongoClients.create(uri);
            this.collection = client.getDatabase(databaseName).getCollection(collectionName);
            // The driver connects lazily, so run a cheap command to fail fast if the server is down
            client.getDatabase(databaseName).runCommand(new Document("ping", 1));
        } catch (MongoException e) {
            throw new RepositoryException("Cannot connect to MongoDB: " + e.getMessage(), e);
        }
    }

    @Override
    public Assignment save(Assignment a) {
        try {
            Document doc = toDocument(a);
            collection.insertOne(doc);                       // the driver adds the generated _id
            a.setId(doc.getObjectId("_id").toHexString());
            return a;
        } catch (MongoException e) {
            throw new RepositoryException("Cannot save assignment: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Assignment> findById(String id) {
        if (!isValid(id)) return Optional.empty();
        try {
            Document doc = collection.find(eq("_id", new ObjectId(id))).first();
            return Optional.ofNullable(doc).map(this::toAssignment);
        } catch (MongoException e) {
            throw new RepositoryException("Cannot read assignment: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Assignment> findAll() {
        try {
            List<Assignment> result = new ArrayList<>();
            for (Document doc : collection.find()) result.add(toAssignment(doc));
            return result;
        } catch (MongoException e) {
            throw new RepositoryException("Cannot list assignments: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Assignment a) {
        if (!isValid(a.getId())) return false;
        try {
            return collection.replaceOne(eq("_id", new ObjectId(a.getId())), toDocument(a)).getMatchedCount() > 0;
        } catch (MongoException e) {
            throw new RepositoryException("Cannot update assignment: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        if (!isValid(id)) return false;
        try {
            return collection.deleteOne(eq("_id", new ObjectId(id))).getDeletedCount() > 0;
        } catch (MongoException e) {
            throw new RepositoryException("Cannot delete assignment: " + e.getMessage(), e);
        }
    }

    @Override
    public String getStorageName() { return "MongoDB"; }

    @Override
    public void close() { client.close(); }

    private boolean isValid(String id) {
        return id != null && ObjectId.isValid(id.trim());
    }

    /** Domain object -> document (the date is stored as an ISO string, e.g. "2026-12-20"). */
    private Document toDocument(Assignment a) {
        return new Document("title", a.getTitle())
                .append("description", a.getDescription())
                .append("course", a.getCourse())
                .append("dueDate", a.getDueDate().toString())
                .append("maxPoints", a.getMaxPoints());
    }

    /** Document -> domain object. */
    private Assignment toAssignment(Document doc) {
        return new Assignment(
                doc.getObjectId("_id").toHexString(),
                doc.getString("title"),
                doc.getString("description"),
                doc.getString("course"),
                LocalDate.parse(doc.getString("dueDate")),
                doc.getInteger("maxPoints"));
    }
}
