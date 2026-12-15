package com.lms.service;

import com.lms.model.Assignment;
import com.lms.repository.AssignmentRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Business logic of the LMS assignments.
 * It depends ONLY on the AssignmentRepository interface (dependency inversion),
 * so it works the same with PostgreSQL, MongoDB or the in-memory storage.
 */
public class AssignmentService {
    private final AssignmentRepository repository;

    public AssignmentService(AssignmentRepository repository) {
        this.repository = repository;
    }

    public String getStorageName() { return repository.getStorageName(); }

    // ---------- CRUD ----------
    public Assignment create(String title, String description, String course, LocalDate dueDate, int maxPoints) {
        Assignment a = new Assignment(null, title, description, course, dueDate, maxPoints);
        validate(a);
        if (dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date of a new assignment cannot be in the past");
        }
        return repository.save(a);
    }

    public Assignment getById(String id) {
        return repository.findById(id).orElseThrow(() -> new AssignmentNotFoundException(id));
    }

    public List<Assignment> getAll() {
        return repository.findAll();
    }

    public Assignment update(Assignment a) {
        validate(a);
        if (!repository.update(a)) throw new AssignmentNotFoundException(a.getId());
        return a;
    }

    public void delete(String id) {
        if (!repository.deleteById(id)) throw new AssignmentNotFoundException(id);
    }

    // ---------- business queries (work on top of any repository) ----------
    public List<Assignment> findByCourse(String course) {
        return repository.findAll().stream()
                .filter(a -> a.getCourse().equalsIgnoreCase(course.trim()))
                .toList();
    }

    /** Assignments whose due date has already passed. */
    public List<Assignment> findOverdue() {
        LocalDate today = LocalDate.now();
        return repository.findAll().stream().filter(a -> a.getDueDate().isBefore(today)).toList();
    }

    /** Assignments due within the next N days (including today). */
    public List<Assignment> findDueWithin(int days) {
        LocalDate today = LocalDate.now();
        LocalDate limit = today.plusDays(days);
        return repository.findAll().stream()
                .filter(a -> !a.getDueDate().isBefore(today) && !a.getDueDate().isAfter(limit))
                .toList();
    }

    // ---------- validation ----------
    private void validate(Assignment a) {
        if (a.getTitle() == null || a.getTitle().isBlank()) throw new IllegalArgumentException("Title is required");
        if (a.getTitle().length() > 150) throw new IllegalArgumentException("Title must be at most 150 characters");
        if (a.getCourse() == null || a.getCourse().isBlank()) throw new IllegalArgumentException("Course is required");
        if (a.getDueDate() == null) throw new IllegalArgumentException("Due date is required");
        if (a.getMaxPoints() < 1 || a.getMaxPoints() > 100) {
            throw new IllegalArgumentException("Max points must be between 1 and 100");
        }
    }
}
