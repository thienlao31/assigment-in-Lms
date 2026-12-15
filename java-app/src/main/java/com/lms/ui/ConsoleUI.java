package com.lms.ui;

import com.lms.config.RepositoryFactory;
import com.lms.model.Assignment;
import com.lms.repository.AssignmentRepository;
import com.lms.service.AssignmentNotFoundException;
import com.lms.service.AssignmentService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Console menu. Talks only to AssignmentService; the storage can be switched at runtime (menu item 9). */
public class ConsoleUI {
    private final RepositoryFactory factory;
    private final Scanner scanner = new Scanner(System.in);
    private AssignmentRepository repository;
    private AssignmentService service;

    public ConsoleUI(RepositoryFactory factory, AssignmentRepository initialRepository) {
        this.factory = factory;
        useRepository(initialRepository);
    }

    private void useRepository(AssignmentRepository newRepository) {
        if (repository != null) repository.close();
        this.repository = newRepository;
        this.service = new AssignmentService(newRepository);   // business logic is NOT changed, only the repository
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose an action: ");
            try {
                switch (choice) {
                    case "1" -> printList(service.getAll());
                    case "2" -> System.out.println(service.getById(readLine("Assignment id: ")));
                    case "3" -> create();
                    case "4" -> update();
                    case "5" -> delete();
                    case "6" -> printList(service.findOverdue());
                    case "7" -> printList(service.findByCourse(readLine("Course name: ")));
                    case "8" -> printList(service.findDueWithin(readInt("Within how many days: ")));
                    case "9" -> switchStorage();
                    case "0" -> running = false;
                    default -> System.out.println("Unknown menu item.");
                }
            } catch (AssignmentNotFoundException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (RuntimeException e) {                       // e.g. RepositoryException (database problems)
                System.out.println("Storage error: " + e.getMessage());
            }
        }
        repository.close();
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("\n===== LMS ASSIGNMENTS  [storage: " + service.getStorageName() + "] =====");
        System.out.println("1. List all assignments");
        System.out.println("2. View assignment by id");
        System.out.println("3. Create assignment");
        System.out.println("4. Update assignment");
        System.out.println("5. Delete assignment");
        System.out.println("6. Show overdue assignments");
        System.out.println("7. Find by course");
        System.out.println("8. Show assignments due soon");
        System.out.println("9. Switch storage (PostgreSQL / MongoDB / in-memory)");
        System.out.println("0. Exit");
    }

    private void create() {
        Assignment a = service.create(
                readLine("Title: "), readLine("Description: "), readLine("Course: "),
                readDate("Due date (yyyy-MM-dd): "), readInt("Max points (1-100): "));
        System.out.println("Created with id " + a.getId());
    }

    private void update() {
        Assignment a = service.getById(readLine("Id of the assignment to update: "));
        System.out.println("Current values:\n" + a);
        System.out.println("Press Enter to keep the current value.");
        String v;
        if (!(v = readLine("Title: ")).isBlank()) a.setTitle(v);
        if (!(v = readLine("Description: ")).isBlank()) a.setDescription(v);
        if (!(v = readLine("Course: ")).isBlank()) a.setCourse(v);
        if (!(v = readLine("Due date (yyyy-MM-dd): ")).isBlank()) a.setDueDate(parseDate(v));
        if (!(v = readLine("Max points: ")).isBlank()) a.setMaxPoints(parseInt(v));
        service.update(a);
        System.out.println("Updated.");
    }

    private void delete() {
        service.delete(readLine("Id of the assignment to delete: "));
        System.out.println("Deleted.");
    }

    private void switchStorage() {
        String type = readLine("Storage type (postgres / mongo / memory): ");
        AssignmentRepository next = factory.create(type);       // throws if the database is not reachable
        useRepository(next);
        System.out.println("Switched to " + service.getStorageName() + ".");
    }

    private void printList(List<Assignment> list) {
        if (list.isEmpty()) System.out.println("Nothing found.");
        list.forEach(System.out::println);
    }

    // ---------- input helpers ----------
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) { return parseInt(readLine(prompt)); }

    private LocalDate readDate(String prompt) { return parseDate(readLine(prompt)); }

    private int parseInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + text + "\" is not a whole number");
        }
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("\"" + text + "\" is not a valid date, use yyyy-MM-dd");
        }
    }
}
