# HabitPop

![Java](https://img.shields.io/badge/Java-26-orange?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/GUI-JavaFX-007396)
![SQLite](https://img.shields.io/badge/Database-SQLite-003B57?logo=sqlite&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![Version](https://img.shields.io/badge/Version-1.0-brightgreen)

**Build better habits, stay organized, and track your progress.**

HabitPop is a desktop habit and task management application designed to help users build consistent routines, improve productivity, and track their progress. Users can organize habits by schedule, location, and priority while receiving reminders and monitoring their completion history.

Developed as a Computer Science team project at California State University San Marcos (CSUSM).

---

## 📖 Table of Contents

- [Features](#-features)
- [Screenshots](#-screenshots)
- [Technologies Used](#-technologies-used)
- [Installation](#-installation)
- [Software Architecture](#-software-architecture)
- [Privacy and Data Storage](#-privacy-and-data-storage)
- [Known Limitations](#-known-limitations)
- [Future Improvements](#-future-improvements)
- [Development Team](#-development-team)

## ✨ Features

- Create, edit, and delete habits.
- Schedule habits for specific days and times.
- Organize habits by location and priority.
- Track habit completion and progress.
- View daily and weekly upcoming habits.
- Receive habit notifications and reminders.
- Switch between light and dark themes.
- Customize application display preferences.
- Store habit information locally using SQLite.
- Use the application without an internet connection.

## 📸 Screenshots

<!-- Add your screenshots to the screenshots/ directory, then uncomment the following Markdown.

### Home Page
![Home Page](screenshots/home.png)

### Create Habit
![Create Habit](screenshots/create-habit.png)

### Location and Priority
| Locations | Priority |
| --- | --- |
| ![Locations](screenshots/locations.png) | ![Priority](screenshots/priority.png) |

### Settings
![Settings](screenshots/settings.png)

-->

## 🛠 Technologies Used

| Technology | Purpose |
| --- | --- |
| Java | Core application development |
| JavaFX | Graphical user interface |
| FXML | User interface structure |
| CSS | Interface styling |
| SQLite | Local database storage |
| JDBC | Database connectivity |
| Maven | Build and dependency management |
| Scene Builder | User interface design |
| Git and GitHub | Version control and collaboration |

## 🚀 Installation

### End Users

1. Download the packaged version of HabitPop for your operating system, if available, from the repository's Releases section.
2. Extract the application files if necessary.
3. Launch the application using the supplied executable or runner.

HabitPop automatically initializes its local SQLite database when started. No separate database server is required.

### Developers

**Requirements:**

- JDK 26 or newer
- Apache Maven
- Git

Clone this repository using the URL available under GitHub's **Code** button. Open a terminal in the project directory, then build the project:

```bash
mvn clean package
```

If the JavaFX Maven plugin is configured in `pom.xml`, launch the application with:

```bash
mvn javafx:run
```

Alternatively, open the project as a Maven project in an IDE such as IntelliJ IDEA and run its configured application entry point.

## 🏗 Software Architecture

HabitPop follows the **Model-View-Controller (MVC)** architectural pattern, separating the user interface, application logic, and database operations.

```mermaid
flowchart TD
    V[View: JavaFX, FXML, CSS] --> C[Controllers]
    C --> M[Model]
    C --> A[Shared Application State]
    C --> D[DatabaseManager]
    D --> H[HabitDatabase]
    D --> S[ScheduleDatabase]
    D --> T[TabDatabase]
    D --> R[HistoryDatabase]
    H --> DB[(SQLite)]
    S --> DB
    T --> DB
    R --> DB
```

| Component | Responsibility |
| --- | --- |
| Model | Represents habits, schedules, tabs, and completion information. |
| View | Displays the graphical interface using JavaFX, FXML, and CSS. |
| Controller | Handles user interactions and coordinates application operations. |
| Database | Manages persistent data using SQLite and JDBC. |
| Application State | Shares application information between controllers. |

The database layer follows a **Data Access Object (DAO)** approach, with `DatabaseManager` acting as a **Facade** for specialized database components. Prepared statements and try-with-resources support safer SQL operations and automatic resource management.

## 🔒 Privacy and Data Storage

HabitPop stores habit information locally on the user's computer. The application does not require a cloud account, external database server, or internet connection. Locations are manually assigned by users rather than collected through automatic location tracking.

## ⚠ Known Limitations

- Database import and export are not fully implemented.
- Notification sounds may not work consistently across operating systems.
- Progress indicators may require navigating away and returning to the page to reflect recent changes.
- Full operating system notification integration is not implemented.
- Habit synchronization across multiple devices is not currently supported.

## 🗺 Future Improvements

- [ ] Database import, export, and backup functionality.
- [ ] Real-time progress updates.
- [ ] Improved operating system notification integration.
- [ ] Expanded habit statistics and analytics.
- [ ] Location-based reminders.
- [ ] Cross-device synchronization.

## 👥 Development Team

- Grayson Bjork
- Jay Knox
- Nicole Velasco
- Vivianna Canal

## 🎓 Project Information

| | |
| --- | --- |
| University | California State University San Marcos |
| Project | Software Engineering Team Project |
| Version | 1.0 |
| Development Year | 2026 |

---

**HabitPop** · Developed at CSUSM · 2026
