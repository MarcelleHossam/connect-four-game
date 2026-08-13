# Connect Four 🎮

A Java-based Connect Four game with a graphical user interface, game sessions, player management, statistics tracking, and saved game data.

## 📌 Overview

Connect Four is a two-player strategy game where players take turns dropping pieces into a vertical board.

The objective is to connect four pieces horizontally, vertically, or diagonally before the opponent.

This project was developed as a Java application using a structured, object-oriented design with separate model, view, and utility components.

---

## ✨ Features

- 🎮 Connect Four gameplay
- 👥 Player management
- 🧩 Interactive game board
- 🏆 Win detection
- 🤝 Game state management
- 📊 Game statistics
- 💾 Saved game sessions
- 👤 User management
- ⏱️ Game timer functionality
- 🖥️ Graphical user interface
- 🗂️ Organized object-oriented project structure

---

## 🎯 Game Objective

Players take turns placing their pieces on the game board.

The goal is to connect **four pieces in a row**:

- Horizontally
- Vertically
- Diagonally

The first player to create a sequence of four wins the game.

---

## 🕹️ How the Game Works

1. Start the application.
2. Select or create a player.
3. Start a new game.
4. Players take turns placing their pieces.
5. The game checks the board after each move.
6. When four matching pieces are connected, the corresponding player wins.
7. Game information and statistics can be stored for future sessions.

---

## 🧩 Project Structure

The project follows an organized Java structure with separate packages for the game's model, utilities, and user interface.

```text
connect-four/
│
├── src/
│   ├── Main.java
│   │
│   └── com/
│       └── connectfour/
│           │
│           ├── model/
│           │   ├── BaseGame.java
│           │   ├── Board.java
│           │   ├── Game.java
│           │   ├── GamePiece.java
│           │   ├── GameSession.java
│           │   ├── IGameOperations.java
│           │   ├── Player.java
│           │   └── User.java
│           │
│           ├── util/
│           │   ├── BaseManager.java
│           │   ├── GameStatistics.java
│           │   ├── SessionManager.java
│           │   ├── StatisticsManager.java
│           │   ├── TimerThread.java
│           │   └── UserManager.java
│           │
│           └── view/
│               ├── ConnectFourView.java
│               └── GameController.java
│
├── nbproject/
├── build.xml
├── manifest.mf
└── README.md

🏗️ Architecture

The project is organized into three main areas:

Model

The model package contains the core game objects and game logic.

It includes:

Board
Game
BaseGame
GamePiece
GameSession
Player
User
IGameOperations
View

The view package contains the graphical interface and controller components.

ConnectFourView.java
GameController.java
Utilities

The util package contains supporting functionality such as:

User management
Game statistics
Session management
Timers
Base management functionality
💾 Data Management

The application includes saved data files for different parts of the application:

game_statistics.dat
saved_sessions.dat
users.dat

These files are used by the application for persistent game-related information.

🛠️ Technologies
Java
JavaFX
Object-Oriented Programming
NetBeans
XML / NetBeans Project Configuration
🧠 Programming Concepts

This project demonstrates several important software development concepts:

Object-Oriented Programming
Classes and Objects
Encapsulation
Inheritance
Interfaces
Separation of concerns
Model/View organization
File-based data persistence
Game state management
Event-driven GUI programming


🚀 Getting Started
Prerequisites

You need:

Java JDK
NetBeans IDE
JavaFX configured for the project
Clone the Repository
git clone https://github.com/MarcelleHossam/connect-four.git

Then:

cd connect-four
Open in NetBeans
Open NetBeans.
Select File → Open Project.
Select the cloned connect-four project folder.
Allow NetBeans to load the project.
Configure JavaFX if required.
Build the project.
Run the application.
▶️ Running the Application

After opening the project in NetBeans:

Build the project.
Run the application.
Follow the on-screen interface.
Start a Connect Four game.
Play against the other player.
View saved sessions and statistics when available.
📊 Game Statistics

The application includes functionality for tracking game statistics.

Statistics are stored using the application's data management components and can be persisted between sessions.

💾 Saved Sessions

The application includes session management functionality.

Game sessions can be stored and managed using:

saved_sessions.dat

This allows game-related session information to be retained.

🎓 Project Goals

The main goal of this project was to develop a complete Java-based game while applying object-oriented programming and GUI development concepts.

The project combines:

Game Logic
     ↓
Object-Oriented Design
     ↓
JavaFX Interface
     ↓
Player Management
     ↓
Session Management
     ↓
Statistics
