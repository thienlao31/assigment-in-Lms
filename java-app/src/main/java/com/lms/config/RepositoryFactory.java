package com.lms.config;

import com.lms.repository.AssignmentRepository;
import com.lms.repository.InMemoryAssignmentRepository;
import com.lms.repository.MongoAssignmentRepository;
import com.lms.repository.PostgresAssignmentRepository;

/** Factory: the single place that knows which concrete repository classes exist. */
public class RepositoryFactory {
    private final AppConfig config;

    public RepositoryFactory(AppConfig config) {
        this.config = config;
    }

    /** @param type "postgres", "mongo" or "memory" */
    public AssignmentRepository create(String type) {
        return switch (type.trim().toLowerCase()) {
            case "postgres", "postgresql" -> new PostgresAssignmentRepository(
                    config.get("postgres.url"), config.get("postgres.user"), config.get("postgres.password"));
            case "mongo", "mongodb" -> new MongoAssignmentRepository(
                    config.get("mongo.uri"), config.get("mongo.database"), config.get("mongo.collection"));
            case "memory" -> new InMemoryAssignmentRepository();
            default -> throw new IllegalArgumentException("Unknown storage type: " + type + " (use postgres, mongo or memory)");
        };
    }
}
