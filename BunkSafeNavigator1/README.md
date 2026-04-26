# BunkSafeNavigator

Modern Java Swing desktop application for attendance tracking, planning, and syllabus analysis.

## Stack

- Java Swing
- FlatLaf `3.5.4`
- JFreeChart `1.5.4`
- CSV-based persistence in the local `storage/` folder

## Package Structure

- `com.indus.bunksafenavigator.model`
- `com.indus.bunksafenavigator.view`
- `com.indus.bunksafenavigator.controller`
- `com.indus.bunksafenavigator.service`
- `com.indus.bunksafenavigator.util`

## Features

- Welcome screen with demo and manual-entry modes
- Sidebar navigation using `CardLayout`
- Dashboard with attendance summary, risk indicator, tasks, and chart previews
- Attendance workspace with safe bunk prediction and trend charts
- Planner with task management and subject priority overview
- Syllabus tree plus dependency graph
- DSA coverage through tree, graph, sorting, and searching
- Persistent storage across restarts

## Required JAR Files

The project already includes these in the `lib/` folder:

- `flatlaf-3.5.4.jar`
- `jfreechart-1.5.4.jar`

## Compile

Use the provided script:

```bat
compile.bat
```

Or compile manually:

```bat
javac -cp "lib/*" -d build\classes @build\sources.list
```

## Run

Use the provided script:

```bat
run.bat
```

Or run manually after compilation:

```bat
java -cp "build\classes;lib/*" com.indus.bunksafenavigator.BunkSafeNavigatorApp
```

## Persistence

Application data is stored in:

- `storage/subjects.csv`
- `storage/attendance_history.csv`
- `storage/planner_tasks.csv`
- `storage/syllabus_topics.csv`
- `storage/subject_dependencies.csv`
