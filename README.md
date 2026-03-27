# Task Manager CLI (Java)

A Java command-line task manager that automatically surfaces your highest-priority tasks using a PriorityQueue.

## Features
- Add tasks with priority levels (High / Medium / Low) and due dates
- PriorityQueue automatically sorts tasks by urgency
- Track status: Todo → In Progress → Done
- Delete tasks and view pending vs. all tasks
- Saves and loads tasks between sessions via file I/O

## Concepts Demonstrated
- Object-Oriented Programming (Classes, Encapsulation)
- Java Enums (Priority, Status)
- PriorityQueue and Comparable interface
- File I/O (BufferedReader / PrintWriter)
- ArrayList and Collections

## How to Run
```bash
javac TaskManagerCLI.java
java TaskManagerCLI
```

## Technologies
- Language: Java
- Version: Java 17+
