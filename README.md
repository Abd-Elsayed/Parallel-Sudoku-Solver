# Parallel Sudoku Solver

A Java-based Sudoku Solver developed as a Parallel Processing course project. The application provides a graphical user interface and implements both sequential and parallel Sudoku-solving algorithms to compare their performance.

## Project Overview

The project solves Sudoku puzzles using two different approaches:

- **Sequential Solver:** Uses the Backtracking algorithm to solve the puzzle step by step.
- **Parallel Solver:** Uses Java's Fork/Join Framework to divide the search into smaller tasks and execute them concurrently.

The application also measures execution time and calculates the speedup to compare both approaches.

## Features

- Graphical User Interface (GUI) built with Java Swing.
- Sequential Sudoku solving using Backtracking.
- Parallel Sudoku solving using the Fork/Join Framework.
- Multithreading and task management.
- Sudoku solution validation.
- Execution time measurement.
- Performance comparison between sequential and parallel execution.
- Sudoku puzzle generation (include this only if the generator is implemented in your submitted version).

## Technologies Used

- **Programming Language:** Java
- **JDK:** Java Development Kit 25
- **GUI Framework:** Java Swing
- **Parallel Processing:** Fork/Join Framework
- **Concurrency:** Java Multithreading
- **Build Tool:** Apache Maven
- **IDE:** Apache NetBeans 25

## Project Structure

```text
Parallel-Sudoku-Solver/
│
├── src/
│   └── main/
│       └── java/
│           └── sudoku/
│               ├── SudokuBoard.java
│               ├── SudokuSolver.java
│               ├── SequentialSudokuSolver.java
│               ├── ParallelSudokuSolver.java
│               ├── SudokuIO.java
│               ├── SudokuExperiment.java
│               └── [GUI and other project classes]
│
├── screenshots/
│   ├── main-gui.png
│   ├── sudoku-puzzle.png
│   ├── sequential-solver.png
│   ├── parallel-solver.png
│   └── performance-comparison.png
│
├── pom.xml
├── README.md
└── report.pdf
```

*Note: The structure above is an example. Keep the actual names and locations of your project files.*

## How to Run

### Requirements

- JDK 25 or a compatible Java version.
- Apache NetBeans 25 or another Java IDE.
- Apache Maven.

### Using NetBeans

1. Download or clone this repository.
2. Open NetBeans.
3. Select **File → Open Project**.
4. Select the project folder.
5. Wait for Maven to load the dependencies.
6. Build the project using **Clean and Build**.
7. Run the application using the configured GUI main class.

### Using Maven

Compile and package the project:

```bash
mvn clean package
```

Run the application using the main class configured in the project.

## Algorithms

### 1. Sequential Algorithm

The sequential solver uses Backtracking:

1. Find an empty cell.
2. Try numbers from 1 to 9.
3. Check whether the number is valid.
4. If valid, place the number and continue recursively.
5. If no number works, backtrack and try another possibility.
6. Continue until the puzzle is solved or no solution exists.

### 2. Parallel Algorithm

The parallel solver uses the Fork/Join Framework:

1. Find an empty cell.
2. Generate possible valid moves.
3. Create separate tasks for possible branches.
4. Execute tasks using `ForkJoinPool`.
5. Use `fork()` to start tasks and `join()` to wait for their completion.
6. Use a shared `AtomicReference` to store the first discovered solution.
7. Use sequential solving when the configured task depth is reached.

## Performance Evaluation

The project compares the execution time of the sequential and parallel algorithms using the same Sudoku puzzles.

The speedup is calculated using:

```text
Speedup = Sequential Execution Time / Parallel Execution Time
```

A speedup greater than 1 means the parallel implementation is faster. A speedup below 1 means the sequential implementation is faster.

Parallel execution may have additional overhead from task creation, scheduling, board cloning, and synchronization. Therefore, parallel execution is not guaranteed to be faster for every puzzle.

## Screenshots

Project screenshots are available in the `screenshots` folder.

They demonstrate the graphical interface, Sudoku solving, and performance comparison.

## Academic Project

Developed as part of the **Parallel Processing – Fall 2026** course project.

**Project:** Parallel Sudoku Solver

**University:** [Your University Name]

**Team Number:** [Your Team Number]

**Team Members:**
- [Team Member 1]
- [Team Member 2]
- [Team Member 3]

## License

This project was developed for educational and academic purposes.
