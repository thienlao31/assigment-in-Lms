package com.lms.repository;

import com.lms.model.Assignment;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Third implementation: keeps data in memory. Used for unit tests and for running without any database. */
public class InMemoryAssignmentRepository implements AssignmentRepository {
    private final Map<String, Assignment> storage = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Assignment save(Assignment a) {
        a.setId(String.valueOf(nextId++));
        storage.put(a.getId(), a);
        return a;
    }

    @Override
    public Optional<Assignment> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Assignment> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean update(Assignment a) {
        if (!storage.containsKey(a.getId())) return false;
        storage.put(a.getId(), a);
        return true;
    }

    @Override
    public boolean deleteById(String id) {
        return storage.remove(id) != null;
    }

    @Override
    public String getStorageName() { return "In-memory"; }
}
