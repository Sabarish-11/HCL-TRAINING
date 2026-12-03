# Assignment 03 - Git Fundamentals

## Objective
Demonstrate Git repository management, README documentation, branching, commits, merges, conflict resolution, .gitignore, and remote operations.

## Application
Student Record Application using Java 21 and Maven.

## Features
- Display student records.
- Search for a student by ID using Java Streams and Optional.
- Display a message when a student is found.

## Technologies
- Java 21
- Maven
- Git and GitHub

## Git Activities

### 1. Feature Branch Workflow
- Created feature/student-search.
- Implemented student ID search.
- Committed the feature.
- Merged the feature into feature/assignment-03-git-fundamentals.

### 2. Merge Conflict Demonstration
- Created feature/conflict-version-a and feature/conflict-version-b.
- Modified the same file differently in both branches.
- Merged Version A successfully.
- Merging Version B produced an add/add conflict.
- Resolved the conflict manually by combining both versions.
- Staged and committed the resolution.

### 3. .gitignore
The assignment uses a .gitignore file to exclude:
- Maven target directories.
- Java compiled class files and packaged archives.
- IDE configuration files.
- Log files and operating-system temporary files.

### 4. Remote Repository
Remote push and pull operations will be documented after verification.

## Evidence
Screenshots are stored in the evidence folder:
- application-output.png
- maven-build-success.png
- student-search-feature.png
- merge-conflict-resolution.png

## Learning Reflection
This assignment demonstrates how Git supports version control, feature development, parallel work, merge conflict resolution, and collaboration through remote repositories.