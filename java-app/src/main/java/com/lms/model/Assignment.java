package com.lms.model;

import java.time.LocalDate;

/**
 * Domain entity: an assignment given in a course of the Learning Management System.
 * All fields are private; access goes through getters and setters (encapsulation).
 * The id is a String so that it fits both PostgreSQL (SERIAL number) and MongoDB (ObjectId).
 */
public class Assignment {
    private String id;
    private String title;
    private String description;
    private String course;
    private LocalDate dueDate;
    private int maxPoints;

    public Assignment() { }

    public Assignment(String id, String title, String description, String course,
                      LocalDate dueDate, int maxPoints) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.course = course;
        this.dueDate = dueDate;
        this.maxPoints = maxPoints;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public int getMaxPoints() { return maxPoints; }
    public void setMaxPoints(int maxPoints) { this.maxPoints = maxPoints; }

    @Override
    public String toString() {
        return String.format("[%s] %-28s | %-26s | due %s | %3d pts%n      %s",
                id, title, course, dueDate, maxPoints,
                description == null || description.isBlank() ? "(no description)" : description);
    }
}
