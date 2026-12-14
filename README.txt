# SMART CROP ACTIVITY PLANNER

## Project Description
Smart Crop Activity Planner is a Java-based project designed to help farmers manage farm details, crop information and farming activities.

It helps maintain activity schedules, track completed and overdue tasks, manage worker details and calculate farming costs.

## Main Features
1. Add and manage farm details.
2. Register crops with their sowing and expected harvesting dates.
3. Schedule farming activities such as irrigation, fertilizer application and harvesting.
4. Assign workers to activities.
5. Track pending, completed and overdue activities.
6. Maintain activity records.
7. Generate crop progress and farming cost reports.

## Technologies Used
- Java
- HTML
- CSS
- JavaScript
- CSV File Handling

## Java Concepts Used
- Classes and Objects
- Constructors
- Encapsulation
- Methods
- ArrayList
- Conditional Statements
- Loops
- Exception Handling
- File Handling

## Project Folder Structure
- src: Contains Java source code.
- web: Contains website files, CSS, JavaScript and images.
- data: Contains CSV files for storing project records.
- README.txt: Contains project information.

## How to Run the Project

1. Open the project folder in VS Code.
2. Open the terminal.
3. Compile the Java files using:

javac --add-modules jdk.httpserver -d out src\Main.java src\model\*.java src\service\*.java src\server\*.java src\storage\*.java

4. Run the project using:

java --add-modules jdk.httpserver -cp out Main

5. Open the browser and visit:

http://localhost:8080

## Project Purpose
The purpose of this project is to make basic farm and crop activity management easier through a simple website supported by Java programming.