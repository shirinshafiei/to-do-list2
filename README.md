# To-Do List

A command-line daily task manager written in Java with a layered architecture and in-memory storage.
Individual practical midterm, Software Design Principles course, Amirkabir University of Technology.

**Author:** Shirin Shafiei 

## Features

- Register, log in and log out (passwords are stored as salted PBKDF2 hashes)
- Create, view and delete to-do lists
- Add, view, edit and delete tasks, with priority and optional due date
- Mark tasks as done or not done
- View overdue tasks across all lists
- Each user can access only their own lists and tasks

## Requirements

- JDK 25
- Maven 3.8+

## Build and run

```bash
git clone https://github.com/shirinshafiei/to-do-list2.git
cd to-do-list2
mvn clean package
java -cp target/classes aut.App
```

Data is kept in memory and is lost when the program exits.

## Project structure

```
.
├── src/main/java/aut/
│   ├── App.java       # entry point and dependency wiring
│   ├── controller/    # CLI layer
│   ├── service/       # use cases and business rules
│   ├── repository/    # repository interfaces and in-memory implementations
│   └── model/         # domain objects
├── docs/              # report, diagrams and architecture notes
├── pom.xml
└── .gitignore
```

## Architecture

`controller → service → repository interface`

Controllers never access repositories directly. Services receive their dependencies through constructors.

## Documentation

- [Report (PDF)](docs/REPORT.pdf)
