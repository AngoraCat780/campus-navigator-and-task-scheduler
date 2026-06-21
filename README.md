# Campus Navigator and Task Scheduler: Graph Algorithm Applications

This project implements advanced graph algorithms to solve two distinct operational challenges: dependency-based project scheduling and multimodal shortest-path navigation. The system utilizes custom data parsing techniques, including Regular Expressions and XML DOM parsing, to construct and evaluate complex networks.

## Problem Modules

### 1. Club Fair Setup Planning (Topological Sorting)
* **Objective:** Determine the earliest completion time for multi-task projects with strict prerequisites.
* **Implementation:** Models the project as a Directed Acyclic Graph (DAG) where tasks are nodes and dependencies are directed edges. Computes the earliest start and end times for each task using topological sorting and critical path analysis.

### 2. Campus Navigator (Shortest Path Routing)
* **Objective:** Calculate the fastest multimodal route across a campus using walking paths and a predefined golf cart transit network.
* **Implementation:** Constructs a fully connected graph representing transit stations and walking points. Utilizes shortest-path algorithms to evaluate the optimal combination of walking (constant speed) and cart riding (variable speed) to minimize total travel duration.

## Technical Specifications
* **Language:** Java (OpenJDK 11 / 17 compatible)
* **Core Paradigms:** Graph Theory, Topological Sorting, Shortest Path Algorithms, Regular Expressions, XML DOM Parsing
* **Execution Environment:** Command-Line Interface (CLI)

## Compilation and Execution

Navigate to the root directory and compile the source code:

```bash
javac src/*.java