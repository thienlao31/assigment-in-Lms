package com.lms;

import com.lms.config.AppConfig;
import com.lms.config.RepositoryFactory;
import com.lms.repository.AssignmentRepository;
import com.lms.ui.ConsoleUI;

/**
 * Entry point. The storage is chosen in config.properties (db.type) or by a command-line argument:
 *   java com.lms.Main mongo
 */
public class Main {
    public static void main(String[] args) {
        AppConfig config = new AppConfig();
        RepositoryFactory factory = new RepositoryFactory(config);
        String type = args.length > 0 ? args[0] : config.get("db.type");

        AssignmentRepository repository;
        try {
            repository = factory.create(type);
        } catch (RuntimeException e) {
            System.out.println("Cannot start with storage \"" + type + "\": " + e.getMessage());
            System.out.println("Falling back to in-memory storage. Fix config.properties or use menu item 9 later.");
            repository = factory.create("memory");
        }
        new ConsoleUI(factory, repository).start();
    }
}
