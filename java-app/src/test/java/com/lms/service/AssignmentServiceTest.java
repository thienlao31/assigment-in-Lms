package com.lms.service;

import com.lms.model.Assignment;
import com.lms.repository.InMemoryAssignmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the business logic with the in-memory repository (no database needed). */
class AssignmentServiceTest {
    private AssignmentService service;

    @BeforeEach
    void setUp() {
        service = new AssignmentService(new InMemoryAssignmentRepository());
    }

    @Test
    void createAndReadAssignment() {
        Assignment created = service.create("Lab 1", "Intro", "OOP", LocalDate.now().plusDays(7), 100);
        assertNotNull(created.getId());
        assertEquals("Lab 1", service.getById(created.getId()).getTitle());
    }

    @Test
    void updateChangesStoredValues() {
        Assignment a = service.create("Lab 1", "Intro", "OOP", LocalDate.now().plusDays(7), 100);
        a.setTitle("Lab 1 (updated)");
        service.update(a);
        assertEquals("Lab 1 (updated)", service.getById(a.getId()).getTitle());
    }

    @Test
    void deleteRemovesAssignment() {
        Assignment a = service.create("Lab 1", "Intro", "OOP", LocalDate.now().plusDays(7), 100);
        service.delete(a.getId());
        assertThrows(AssignmentNotFoundException.class, () -> service.getById(a.getId()));
        assertThrows(AssignmentNotFoundException.class, () -> service.delete(a.getId()));
    }

    @Test
    void invalidDataIsRejected() {
        LocalDate future = LocalDate.now().plusDays(3);
        assertThrows(IllegalArgumentException.class, () -> service.create(" ", "d", "OOP", future, 10));
        assertThrows(IllegalArgumentException.class, () -> service.create("T", "d", "OOP", future, 0));
        assertThrows(IllegalArgumentException.class, () -> service.create("T", "d", "OOP", future, 101));
        assertThrows(IllegalArgumentException.class, () -> service.create("T", "d", "OOP", LocalDate.now().minusDays(1), 10));
    }

    @Test
    void findByCourseIsCaseInsensitive() {
        service.create("A", "d", "Databases", LocalDate.now().plusDays(1), 10);
        service.create("B", "d", "OOP", LocalDate.now().plusDays(1), 10);
        assertEquals(1, service.findByCourse("databases").size());
    }

    @Test
    void overdueAndDueSoonQueries() {
        service.create("Soon", "d", "OOP", LocalDate.now().plusDays(2), 10);
        service.create("Later", "d", "OOP", LocalDate.now().plusDays(60), 10);
        Assignment old = service.create("Old", "d", "OOP", LocalDate.now().plusDays(1), 10);
        old.setDueDate(LocalDate.now().minusDays(5));   // make it overdue through update
        service.update(old);

        assertEquals(1, service.findOverdue().size());
        assertEquals(1, service.findDueWithin(3).size());
    }
}
