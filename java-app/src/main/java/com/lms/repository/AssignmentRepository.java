package com.lms.repository;

import com.lms.model.Assignment;

import java.util.List;
import java.util.Optional;

/**
 * Repository Pattern: the ONLY thing the business logic knows about data storage.
 * PostgreSQL, MongoDB and in-memory implementations can be swapped without changing the service.
 */
public interface AssignmentRepository extends AutoCloseable {

    /** Create: stores a new assignment and returns it with the generated id. */
    Assignment save(Assignment assignment);

    /** Read one. */
    Optional<Assignment> findById(String id);

    /** Read all. */
    List<Assignment> findAll();

    /** Update: returns true if the assignment existed and was updated. */
    boolean update(Assignment assignment);

    /** Delete: returns true if the assignment existed and was deleted. */
    boolean deleteById(String id);

    /** Human-readable name of the storage, shown in the menu. */
    String getStorageName();

    /** Releases connections; nothing to do by default. */
    @Override
    default void close() { }
}
