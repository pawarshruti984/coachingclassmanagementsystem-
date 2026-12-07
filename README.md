# Bright Future Science Academy -- Coaching Class Management System

A desktop-based coaching institute management application developed
using **Core Java, Java Swing, JDBC, and MariaDB**. It centralises
student registration, fee management, attendance, teacher
administration, and monthly payroll in one application.

## Table of Contents

-   [Overview](#overview)
-   [Objectives](#objectives)
-   [Features and Modules](#features-and-modules)
-   [Technology Stack](#technology-stack)
-   [Application Architecture](#application-architecture)
-   [Database Design](#database-design)
-   [Core Java Concepts](#core-java-concepts)
-   [Business Rules](#business-rules)
-   [Prerequisites](#prerequisites)
-   [Setup and Execution](#setup-and-execution)
-   [How to Use](#how-to-use)
-   [Project Structure](#project-structure)
-   [Validation and Error Handling](#validation-and-error-handling)
-   [Future Enhancements](#future-enhancements)
-   [Author](#author)

## Overview

Coaching institutes often maintain separate records for students,
enrolments, fees, attendance, teachers, and salaries. Managing these
records manually can be time-consuming and may lead to errors.

The **Coaching Class Management System** provides a centralised desktop
application for these administrative activities. The graphical interface
is built with Java Swing, application logic is written in Core Java, and
records are stored persistently in a MariaDB relational database through
JDBC.

## Objectives

-   Digitise routine administrative activities.
-   Maintain organised student and teacher records.
-   Support course selection and fee calculation.
-   Track initial payments, instalments, outstanding balances, and
    payment status.
-   Record and review date-wise student attendance.
-   Manage teacher records while preserving history when a teacher is
    deactivated.
-   Generate and review monthly teacher payroll.
-   Provide a single graphical interface for the main modules.

## Features and Modules

### 1. Dashboard

-   Provides the main navigation interface.
-   Gives access to Student, Fee, Attendance, Teacher, and Payroll
    Management.
-   Uses a consistent graphical theme across the application.

### 2. Student Management

-   Register students and capture personal and academic details.
-   Validate class, board, and course combinations.
-   Generate student IDs through the database.
-   Calculate course fees and applicable discounts.
-   Record the initial payment during registration.
-   Search for students and display student records.

### 3. Course and Fee Calculation

The application supports academic classes **8 to 12** and course options
based on the student's class level.

-   Classes 8--10: SSC or CBSE board options and foundation preparation.
-   Classes 11--12: HSC board, regular science, and optional
    competitive-examination preparation.
-   Fees are calculated according to the selected class and course
    combination.
-   Discount percentage and final payable fee are calculated during the
    registration/payment workflow.

### 4. Fee Management

-   Maintain fee records for student enrolments.
-   Record payments, including instalments.
-   Calculate and display the remaining balance.
-   Track payment status, including paid and outstanding amounts.
-   Maintain payment history.

### 5. Attendance Management

-   Select an attendance date and load registered students.
-   Search or filter the displayed student list.
-   Mark students present or absent.
-   Use mark-all-present and mark-all-absent actions.
-   Save attendance records to MariaDB.
-   Display attendance summary counts.

### 6. Teacher Management

-   Register teachers with name, phone number, subject, and monthly
    salary.
-   Generate teacher IDs through the database.
-   Search teachers by teacher ID.
-   Display active teacher records.
-   Deactivate a teacher without permanently deleting the record.
-   View inactive teachers separately.

**Soft deactivation:** The application changes a teacher's active status
instead of deleting the database row. This preserves historical teacher
information and associated payroll records.

### 7. Payroll Management

-   Generate monthly payroll records for active teachers.
-   Calculate net salary using basic salary, bonus, and deductions.
-   Perform payroll work in a background task so the Swing interface
    remains responsive.
-   View payroll records with teacher details, pay month, salary
    components, generated date, and status.
-   Filter payroll records by month and view summary information.

Net salary formula:

``` text
Net Salary = Basic Salary + Bonus - Deductions
```

## Technology Stack

  Technology                   Purpose
  ---------------------------- ---------------------------------------------------
  Java (Core Java)             Application logic and object-oriented programming
  Java Swing                   Desktop graphical user interface
  JDBC                         Java-to-database connectivity
  MariaDB                      Relational database and persistent storage
  SQL                          Insert, retrieve, and update records
  MariaDB Connector/J 3.5.11   JDBC driver
  XAMPP                        Local MariaDB environment
  Visual Studio Code           Development environment
  Git and GitHub               Version control and source-code hosting

## Application Architecture

The application separates user-interface code, business logic, and
database operations.

``` text
                  ADMINISTRATOR
                        |
                        v
                 JAVA SWING GUI
                    Dashboard
                        |
       +----------------+----------------+
       |                |                |
       v                v                v
 Student Module   Attendance Module  Teacher Module
       |                |                |
       +----------------+----------------+
                        |
                        v
                  SERVICE LAYER
             Business logic and validation
                        |
                        v
                    DAO LAYER
              SQL and database operations
                        |
                        v
                 JDBC CONNECTION
                        |
                        v
                     MARIADB
              Persistent application data
```

### Layer responsibilities

-   **GUI layer:** Displays forms, tables, buttons, navigation, and
    messages.
-   **Service layer:** Applies business rules and coordinates
    operations.
-   **DAO (Data Access Object) layer:** Contains database operations and
    SQL queries.
-   **Model layer:** Represents entities such as people, students, and
    teachers.
-   **Database layer:** Stores records persistently in MariaDB.

## Database Design

The database is named `coaching_management` and includes these main
tables:

  -----------------------------------------------------------------------
  Table                               Purpose
  ----------------------------------- -----------------------------------
  `students`                          Stores student information

  `student_enrollments`               Stores student course-enrolment and
                                      fee details

  `fee_records`                       Stores fee-related records

  `fee_payments`                      Stores individual payment entries
                                      and payment history

  `attendance`                        Stores date-wise student attendance

  `teachers`                          Stores teacher information and
                                      active status

  `payroll_records`                   Stores monthly teacher payroll
                                      details
  -----------------------------------------------------------------------

Relational keys associate related records. For example, payroll records
refer to teachers through `teacher_id`, and attendance records are
associated with students.

Student, fee, attendance, teacher, and payroll information is stored in
MariaDB, so records persist beyond an individual application session.

## Core Java Concepts

  -----------------------------------------------------------------------
  Concept                             Application in the project
  ----------------------------------- -----------------------------------
  Classes and Objects                 Model, service, DAO, and GUI
                                      classes represent parts of the
                                      system.

  Encapsulation                       Model classes keep data members
                                      private and expose appropriate
                                      methods to access data.

  Inheritance                         `Student` and `Teacher` extend the
                                      common `Person` class.

  Polymorphism                        Method overriding is demonstrated
                                      through entity-specific
                                      implementations such as
                                      `displayDetails()`.

  Abstraction / separation of         GUI, service, and DAO layers
  concerns                            separate user interaction, business
                                      logic, and database operations.

  Constructors                        Initialise objects with required
                                      data.

  Method Overloading                  Used where methods are defined with
                                      different parameter lists.

  Exception Handling                  Handles database errors and invalid
                                      operations.

  Packages                            Organise code into logical areas
                                      such as model, service, database,
                                      and GUI.

  Collections                         Store and process groups of
                                      records, such as lists of teachers.

  Multithreading                      Payroll processing is performed
                                      using background work.

  Swing Event Handling                Responds to actions such as button
                                      clicks and selections.

  JDBC and SQL                        Connect to MariaDB and perform
                                      database operations.
  -----------------------------------------------------------------------

> The GUI/service/DAO separation demonstrates abstraction at the
> application-design level. It does not by itself establish the use of a
> Java `abstract` class or interface; those should only be claimed if
> they appear in the source code.

## Business Rules

-   The system supports academic classes from 8 to 12.
-   Classes 8--10 use SSC or CBSE board options.
-   Classes 11--12 use the HSC board.
-   Foundation-course options are intended for classes 8--10.
-   Senior-class enrolments support regular science and optional
    competitive-examination preparation.
-   Foundation and senior-class course selections cannot be combined.
-   Fees depend on the selected class and courses.
-   Discounts are applied to the calculated fee.
-   Payments can be recorded in instalments, and the outstanding balance
    is updated.
-   Teacher deactivation is a soft-deactivation operation; it preserves
    the teacher record and historical payroll information.
-   Net salary is basic salary plus bonus minus deductions.

## Prerequisites

1.  Java Development Kit (JDK).
2.  Visual Studio Code or another Java-compatible IDE.
3.  XAMPP with MariaDB, or a compatible MariaDB installation.
4.  MariaDB Connector/J **3.5.11** configured in the project classpath.
5.  The project source code cloned or downloaded from this repository.

## Setup and Execution

### 1. Clone the repository

``` bash
git clone https://github.com/pawarshruti984/coachingclassmanagementsystem-.git
cd coachingclassmanagementsystem-
```

### 2. Start MariaDB

-   Open the XAMPP Control Panel.
-   Start the MySQL/MariaDB service.
-   Confirm that MariaDB is running on the port configured by the
    application.

### 3. Create the database

Open phpMyAdmin or the MariaDB command-line client and run:

``` sql
CREATE DATABASE coaching_management;
```

The application expects the tables listed in the Database Design
section. Use the project's SQL schema file if one is included in the
repository. If no schema file is included, create the tables using the
schema used during development before launching the application.

### 4. Configure the database connection

Locate the database connection class (for example,
`DatabaseConnection.java` or the equivalent connection utility). Make
sure the JDBC URL, database name, username, and password match your
local MariaDB configuration.

Example JDBC URL:

``` text
jdbc:mariadb://127.0.0.1:3306/coaching_management
```

Use your own local database credentials. Do not commit real passwords or
private credentials to GitHub.

### 5. Configure the JDBC driver

Ensure MariaDB Connector/J 3.5.11 is included in the project's classpath
or dependency configuration.

### 6. Open and run

-   Open the cloned project folder in Visual Studio Code.
-   Confirm that the Java extensions and JDBC driver are configured.
-   Locate the application's main class containing
    `public static void main(String[] args)`.
-   Run that main class to launch the dashboard.

The exact main-class name and run command depend on the entry point and
folder structure in the repository.

## How to Use

1.  Launch the application and open the dashboard.
2.  Select **Student Management** to register or search for students.
3.  Select courses and review the calculated fee and discount.
4.  Use **Fee Management** to record payments and review outstanding
    balances.
5.  Open **Attendance Management**, choose a date, mark attendance, and
    save it.
6.  Use **Teacher Management** to register, search, view, or deactivate
    teachers.
7.  Open **Payroll Management** to generate and review monthly payroll
    records.
8.  Use dashboard navigation to move between modules.

## Project Structure

The following is a conceptual structure showing the separation of
responsibilities. Actual filenames and folders may vary in the
repository.

``` text
coachingclassmanagementsystem-/
└── src/
    └── coaching/
        ├── model/       # Student, Teacher, Person and other models
        ├── database/   # DAO classes and database operations
        ├── service/    # Business logic and validation
        └── gui/        # Swing screens and dashboard
```

## Validation and Error Handling

The application includes validation to reduce incorrect or inconsistent
data entry. Examples include:

-   Validating supported class and board combinations.
-   Preventing incompatible foundation and senior course selections.
-   Validating teacher phone-number input.
-   Validating discount, payment, and salary values.
-   Handling database exceptions during data operations.
-   Checking payroll values to prevent invalid salary calculations.

## Future Enhancements

Possible improvements for future versions include:

-   User login, roles, and access permissions.
-   Automated fee receipts and downloadable reports.
-   Advanced attendance analytics and monthly reports.
-   Payroll payslip generation and export.
-   Database backup and restore utilities.
-   Improved reporting and dashboard charts.
-   A reactivation workflow for deactivated teachers, if required.

## Author

**Shruti Pawar**

-   GitHub: [@pawarshruti984](https://github.com/pawarshruti984)
-   Repository: [Coaching Class Management
    System](https://github.com/pawarshruti984/coachingclassmanagementsystem-)

------------------------------------------------------------------------

## Academic Project

This project was developed as an academic project to apply Core Java,
object-oriented programming, Java Swing, JDBC, SQL, database management,
and software development concepts to a practical coaching institute
management scenario.
