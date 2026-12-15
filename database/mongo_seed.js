// MongoDB: database "lms", collection "assignments"
// Run with mongosh:  mongosh --file database/mongo_seed.js
db = db.getSiblingDB("lms");
db.assignments.drop();
db.assignments.insertMany([
  { title: "Console E-Commerce in Java", description: "Classes, inheritance, encapsulation, UML diagram", course: "Object-Oriented Programming", dueDate: "2026-10-20", maxPoints: 100 },
  { title: "REST API with Node.js",      description: "Express + PostgreSQL, CRUD for e-commerce",          course: "Web Development",            dueDate: "2026-11-25", maxPoints: 100 },
  { title: "Repository Pattern",         description: "PostgreSQL and MongoDB behind one interface",        course: "Software Design",            dueDate: "2027-01-15", maxPoints: 50 },
  { title: "Database ER Diagram",        description: "Design a normalized schema for an LMS",              course: "Databases",                  dueDate: "2027-02-01", maxPoints: 30 }
]);
printjson(db.assignments.find().toArray());
