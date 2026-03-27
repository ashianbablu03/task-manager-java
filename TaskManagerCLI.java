// ============================================================
//  Task Manager CLI — Java
//  Concepts: OOP, Enums, PriorityQueue, File I/O, ArrayList
// ============================================================

import java.util.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// ── Enum: Priority levels for tasks ─────────────────────────
enum Priority {
    HIGH(1),    // processed first in queue
    MEDIUM(2),
    LOW(3);

    private final int level;
    Priority(int level) { this.level = level; }
    public int getLevel() { return level; }
}

// ── Enum: Task status ────────────────────────────────────────
enum Status {
    TODO,
    IN_PROGRESS,
    DONE
}

// ── Task class: represents a single task ────────────────────
class Task implements Comparable<Task> {
    private static int idCounter = 1; // auto-increment IDs

    private int      id;
    private String   title;
    private String   description;
    private Priority priority;
    private Status   status;
    private String   dueDate;

    public Task(String title, String description, Priority priority, String dueDate) {
        this.id          = idCounter++;
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.status      = Status.TODO;
        this.dueDate     = dueDate;
    }

    // Constructor for loading from file (with existing ID)
    public Task(int id, String title, String description,
                Priority priority, Status status, String dueDate) {
        this.id          = id;
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.status      = status;
        this.dueDate     = dueDate;
        if (id >= idCounter) idCounter = id + 1;
    }

    // compareTo allows PriorityQueue to sort by priority level
    @Override
    public int compareTo(Task other) {
        return Integer.compare(this.priority.getLevel(), other.priority.getLevel());
    }

    // Getters
    public int      getId()          { return id; }
    public String   getTitle()       { return title; }
    public Priority getPriority()    { return priority; }
    public Status   getStatus()      { return status; }
    public String   getDueDate()     { return dueDate; }

    // Setters
    public void setStatus(Status s)      { this.status = s; }
    public void setPriority(Priority p)  { this.priority = p; }

    // Format for display
    public void print() {
        String priorityTag = switch (priority) {
            case HIGH   -> "[HIGH  ]";
            case MEDIUM -> "[MED   ]";
            case LOW    -> "[LOW   ]";
        };

        String statusTag = switch (status) {
            case TODO        -> "[ ]";
            case IN_PROGRESS -> "[~]";
            case DONE        -> "[✓]";
        };

        System.out.printf("  %s #%d | %s%-20s | Due: %-12s | %s%n",
                statusTag, id, priorityTag, title, dueDate, description);
    }

    // Format for saving to file (pipe-delimited)
    public String toFileString() {
        return id + "|" + title + "|" + description + "|"
             + priority + "|" + status + "|" + dueDate;
    }
}

// ── TaskManager: manages the collection of tasks ─────────────
class TaskManager {
    private List<Task>           allTasks;   // full list for lookup/display
    private PriorityQueue<Task>  taskQueue;  // auto-sorts by priority
    private static final String  FILE_NAME = "tasks.txt";

    public TaskManager() {
        allTasks  = new ArrayList<>();
        taskQueue = new PriorityQueue<>();
        loadFromFile(); // load saved tasks on startup
    }

    // Add a new task
    public void addTask(String title, String desc, Priority priority, String dueDate) {
        Task t = new Task(title, desc, priority, dueDate);
        allTasks.add(t);
        taskQueue.add(t);
        System.out.println("  ✓ Task #" + t.getId() + " added.");
    }

    // Mark a task as complete by ID
    public void completeTask(int id) {
        Task t = findById(id);
        if (t == null) { System.out.println("  Task not found."); return; }
        t.setStatus(Status.DONE);
        taskQueue.remove(t); // remove from priority queue (done)
        System.out.println("  ✓ Task #" + id + " marked as Done.");
    }

    // Mark a task as in-progress
    public void startTask(int id) {
        Task t = findById(id);
        if (t == null) { System.out.println("  Task not found."); return; }
        t.setStatus(Status.IN_PROGRESS);
        System.out.println("  ✓ Task #" + id + " marked as In Progress.");
    }

    // Delete a task by ID
    public void deleteTask(int id) {
        Task t = findById(id);
        if (t == null) { System.out.println("  Task not found."); return; }
        allTasks.remove(t);
        taskQueue.remove(t);
        System.out.println("  ✓ Task #" + id + " deleted.");
    }

    // Show next highest-priority task
    public void showNext() {
        if (taskQueue.isEmpty()) {
            System.out.println("  No pending tasks.");
            return;
        }
        System.out.println("\n  Next task to tackle:");
        taskQueue.peek().print();
    }

    // Print all tasks sorted by priority
    public void printAllByPriority() {
        if (allTasks.isEmpty()) { System.out.println("  No tasks yet."); return; }

        // Sort a copy so we don't modify the original list
        List<Task> sorted = new ArrayList<>(allTasks);
        Collections.sort(sorted);

        System.out.println("\n  --- All Tasks (by priority) ---");
        System.out.println("  [ ] = Todo | [~] = In Progress | [✓] = Done");
        System.out.println("  " + "-".repeat(70));
        for (Task t : sorted) t.print();
        System.out.println("  " + "-".repeat(70));
        System.out.println("  Total: " + allTasks.size() + " task(s)");
    }

    // Print only TODO and IN_PROGRESS tasks
    public void printPending() {
        System.out.println("\n  --- Pending Tasks ---");
        boolean found = false;
        for (Task t : allTasks) {
            if (t.getStatus() != Status.DONE) {
                t.print();
                found = true;
            }
        }
        if (!found) System.out.println("  All tasks are complete!");
    }

    // Save all tasks to file
    public void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Task t : allTasks) {
                writer.println(t.toFileString());
            }
            System.out.println("  ✓ Tasks saved to " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("  Error saving file: " + e.getMessage());
        }
    }

    // Load tasks from file on startup
    private void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length < 6) continue;

                int      id       = Integer.parseInt(parts[0]);
                String   title    = parts[1];
                String   desc     = parts[2];
                Priority priority = Priority.valueOf(parts[3]);
                Status   status   = Status.valueOf(parts[4]);
                String   dueDate  = parts[5];

                Task t = new Task(id, title, desc, priority, status, dueDate);
                allTasks.add(t);
                if (status != Status.DONE) taskQueue.add(t); // only queue pending tasks
            }
            System.out.println("  Loaded " + allTasks.size() + " task(s) from file.");
        } catch (IOException e) {
            System.out.println("  Could not load saved tasks.");
        }
    }

    // Find a task by its ID
    private Task findById(int id) {
        for (Task t : allTasks) {
            if (t.getId() == id) return t;
        }
        return null;
    }
}

// ── Main class: CLI menu ─────────────────────────────────────
public class TaskManagerCLI {

    public static void main(String[] args) {
        Scanner     scanner = new Scanner(System.in);
        TaskManager manager = new TaskManager();

        System.out.println("====================================");
        System.out.println("   Task Manager CLI — Java");
        System.out.println("====================================");

        int choice = 0;
        while (choice != 8) {
            System.out.println("\n--- Menu ---");
            System.out.println("1. Add task");
            System.out.println("2. View all tasks");
            System.out.println("3. View pending tasks");
            System.out.println("4. Show next priority task");
            System.out.println("5. Mark task In Progress");
            System.out.println("6. Mark task Done");
            System.out.println("7. Delete task");
            System.out.println("8. Save & Exit");
            System.out.print("Choice: ");

            choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            if (choice == 1) {
                System.out.print("  Task title: ");
                String title = scanner.nextLine();

                System.out.print("  Description: ");
                String desc = scanner.nextLine();

                System.out.print("  Priority (HIGH / MEDIUM / LOW): ");
                String pInput = scanner.nextLine().toUpperCase();
                Priority priority;
                try {
                    priority = Priority.valueOf(pInput);
                } catch (IllegalArgumentException e) {
                    System.out.println("  Invalid priority. Defaulting to MEDIUM.");
                    priority = Priority.MEDIUM;
                }

                System.out.print("  Due date (YYYY-MM-DD or 'none'): ");
                String due = scanner.nextLine();

                manager.addTask(title, desc, priority, due);

            } else if (choice == 2) {
                manager.printAllByPriority();

            } else if (choice == 3) {
                manager.printPending();

            } else if (choice == 4) {
                manager.showNext();

            } else if (choice == 5) {
                System.out.print("  Task ID to start: ");
                int id = scanner.nextInt(); scanner.nextLine();
                manager.startTask(id);

            } else if (choice == 6) {
                System.out.print("  Task ID to complete: ");
                int id = scanner.nextInt(); scanner.nextLine();
                manager.completeTask(id);

            } else if (choice == 7) {
                System.out.print("  Task ID to delete: ");
                int id = scanner.nextInt(); scanner.nextLine();
                manager.deleteTask(id);

            } else if (choice == 8) {
                manager.saveToFile();
                System.out.println("\nGoodbye!");

            } else {
                System.out.println("  Invalid option.");
            }
        }

        scanner.close();
    }
}
