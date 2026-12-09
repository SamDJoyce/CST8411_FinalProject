# Library Management System

A JavaFX desktop application for managing a library catalogue, physical
book copies, user accounts, borrowing activity, and inventory records.

**Course:** CST8411 -- Final Project
**Author:** Sam Joyce
**Project:** Library Management System

------------------------------------------------------------------------

## Table of Contents

-   [Overview](#overview)
-   [Features](#features)
-   [User Roles and Permissions](#user-roles-and-permissions)
-   [Application Architecture](#application-architecture)
-   [Technology Stack](#technology-stack)
-   [Project Structure](#project-structure)
-   [Prerequisites](#prerequisites)
-   [Setup and Installation](#setup-and-installation)
-   [Running the Application](#running-the-application)
-   [Default Administrator Account](#default-administrator-account)
-   [Database](#database)
-   [CSV Book Import](#csv-book-import)
-   [Automated Tests](#automated-tests)
-   [Using the Application](#using-the-application)
-   [Security and Data Considerations](#security-and-data-considerations)
-   [Troubleshooting](#troubleshooting)

------------------------------------------------------------------------

## Overview

The Library Management System (LMS) is a desktop application developed
in Java. It provides a graphical interface for searching a library
catalogue, managing book inventory, and recording the circulation of
physical book copies.

The application distinguishes between a book's bibliographic information
and its individual physical copies. Multiple copies can share the same
ISBN and descriptive information, while each copy is tracked separately
for availability, checkout status, due dates, and event history.

The application uses JavaFX for its graphical user interface, Hibernate
ORM for persistence, and an embedded H2 relational database for local
data storage.

## Features

### Catalogue search

-   Browse the library catalogue from the main application window.
-   Search using different criteria:
    -   General keyword
    -   Title
    -   Author
    -   ISBN
    -   Category
-   View catalogue results with ISBN, title, author, available-copy
    count, and total-copy count.
-   View the availability of physical copies associated with a book
    edition.

The search functionality uses the Strategy design pattern.
`SearchEngine` delegates searches to a selected implementation of
`SearchStrategy`.

### User accounts and authentication

-   Create a registered user account.
-   Log in and log out.
-   Validate account information and password requirements during
    registration.
-   Hash passwords before storing them and verify entered passwords
    during login using the separate Password Utility dependency.
-   Maintain the currently authenticated user through the application
    session.

### Checkout and circulation

-   Add an available physical copy to the checkout basket.
-   Remove a selected copy from the basket.
-   Check out items in the basket.
-   Return borrowed items.
-   Renew borrowed items.
-   Track checkout, return, and renewal events.
-   Maintain due dates and the checked-in status of each physical copy.
-   Retain failed checkout items in the basket so they can be reviewed
    or retried.

The basket stores the identifiers of physical copies rather than
treating all copies of an ISBN as one item. A copy must be active,
checked in, and not already in the basket to be selected.

### Personal borrowing records

-   View books associated with the logged-in user's borrowing activity.
-   Review borrowing records and item history.

### Inventory management

Employees and administrators can access inventory management
functionality, including:

-   Add book records and physical copies.
-   Edit book information.
-   View and manage physical copies.
-   Remove a book from active inventory.

Removing a book marks it inactive rather than deleting its historical
information. Inventory changes create corresponding event records.

### CSV book import

-   Import book records from a CSV file.
-   Validate required column headers and record values.
-   Save imported books and their `ITEM_ADDED` history records as part
    of a database transaction.

## User Roles and Permissions

The application defines four roles in `lms.model.Role`.

  Role             Catalogue access   Borrowing functions   Inventory management
  -------------- ------------------ --------------------- ----------------------
  `VISITOR`............Yes...................No....................No
  `REGISTERED`.......Yes...................Yes...................No
  `ADMIN`...............Yes...................Yes...................Yes

-   **Visitor:** Can browse and search the catalogue. A visitor can
    create an account or log in.
-   **Registered user:** Can use borrowing functionality, including the
    checkout basket and personal borrowing views.
-   **Administrator:** Can use borrowing functionality and manage library
    inventory.

Role checks are represented by the `Role` enum and the
authorization/session classes. The main navigation also enables or
disables controls according to the current user's permissions.

## Application Architecture

The project uses a layered, MVVM-inspired design to separate the JavaFX
presentation layer from application logic and persistence.

-   **Presentation layer:** JavaFX views are defined using FXML.
    Controllers handle UI events and coordinate with ViewModels.
-   **ViewModel layer:** ViewModels coordinate presentation state and
    invoke application services.
-   **Service and handler layer:** Service interfaces define application
    operations. Handler classes implement business operations such as
    checkout, book management, and CSV import.
-   **Search layer:** `SearchEngine` uses interchangeable search
    strategies to search by keyword, title, author, ISBN, or category.
-   **Repository and DAO layers:** Repositories and DAOs provide
    database access.
-   **Domain model:** Entities such as `Book`, `Borrowable`, `User`, and
    `Record` represent the library's data and relationships.
-   **Persistence:** Hibernate ORM maps domain entities to the embedded
    H2 database.

### Main domain concepts

-   `Borrowable` is the abstract persistent base class for items that
    can be borrowed.
-   `Book` extends `Borrowable` and stores bibliographic information.
-   `User` represents an application user and their role.
-   `Record` stores an event associated with a borrowable item and,
    where applicable, a user.
-   `Events` identifies event types such as `ITEM_ADDED`,
    `ITEM_REMOVED`, `UPDATED`, `CHECKED_OUT`, `RETURNED`, and `RENEWED`.

## Technology Stack

  ---------------------------------------------------------------------
  
  Technology..................................Use
  
  ---------------------------------------------------------------------
  
  Java 21.......................................Primary programming language

  JavaFX 21..................................Desktop graphical user interface

  FXML..........................................JavaFX view layout definitions

  CSS............................................Interface styling

  Jakarta Persistence (JPA)..........Persistence annotations and entity
                                     mapping

  Hibernate ORM 6.6.2.Final.........Object-relational mapping

  H2 Database 2.4.240..................Embedded relational database

  Maven.........................................Dependency management and build
                                                lifecycle

  Apache Commons CSV 1.10.0...CSV parsing

  JUnit Jupiter 5.10.1.....................Automated testing

  JUnit Platform Suite 1.10.1.........Test suite organization

  Mockito 5.....................................Mocking for isolated tests

  Password Utility 1.0.0..................Password hashing and verification

  Eclipse IDE..................................Development environment

  Scene Builder..............................FXML interface design

  Git...............................................Version control
  
  ---------------------------------------------------------------------

The exact dependency declarations and plugin versions are maintained in
`pom.xml`.

## Project Structure

The main source code is organized under `src/main`.

``` text
CST8411_FinalProject/
├── data/
│   └── lms.mv.db
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── lms/
│   │   │       ├── authorization/
│   │   │       ├── checkout/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dao/
│   │   │       ├── handler/
│   │   │       ├── importer/
│   │   │       ├── model/
│   │   │       ├── repository/
│   │   │       ├── search/
│   │   │       ├── services/
│   │   │       ├── viewmodel/
│   │   │       └── Main.java
│   │   └── resources/
│   │       ├── hibernate.properties
│   │       └── lms/view/
│   │           └── [FXML views]
│   └── test/
│       └── java/
│           └── lms/
│               └── [automated test classes]
├── pom.xml
└── README.md
```

## Prerequisites

Install the following before building the application:

1.  **JDK 21** -- The project is configured to compile for Java 21.
2.  **Apache Maven** -- Required to resolve dependencies, compile, test,
    and run the application.
3.  **Password Utility JAR, version 1.0.0** -- The project references
    this as a Maven dependency. It is a separate artifact and is not
    bundled in this project archive.

Verify the Java and Maven installations:

``` bash
java -version
mvn -version
```

The Java version reported by Maven should also be Java 21.

## Setup and Installation

### 1. Obtain the project

Clone the Git repository or extract the project archive. Open a terminal
in the directory containing `pom.xml`.

### 2. Install the Password Utility dependency

The project's `pom.xml` declares this dependency:

``` xml
<dependency>
    <groupId>ca.samjoyce</groupId>
    <artifactId>password-utility</artifactId>
    <version>1.0.0</version>
</dependency>
```

This dependency must be available in the local Maven repository before
Maven can build the LMS.

If you have the corresponding `password-utility-1.0.0.jar`, install it
with:

``` bash
mvn install:install-file \
  -Dfile=/path/to/password-utility-1.0.0.jar \
  -DgroupId=ca.samjoyce \
  -DartifactId=password-utility \
  -Dversion=1.0.0 \
  -Dpackaging=jar
```

On Windows Command Prompt, the command can be entered on one line:

``` bat
mvn install:install-file -Dfile="C:\path\to\password-utility-1.0.0.jar" -DgroupId=ca.samjoyce -DartifactId=password-utility -Dversion=1.0.0 -Dpackaging=jar
```

Replace the example file path with the actual location of the JAR. If
the dependency has not been installed, Maven will report that it cannot
resolve `ca.samjoyce:password-utility:1.0.0`.

### 3. Resolve dependencies and compile

From the project root, run:

``` bash
mvn clean compile
```

Maven downloads the dependencies declared in `pom.xml` and compiles the
application.

## Running the Application

From the directory containing `pom.xml`, run:

``` bash
mvn javafx:run
```

The JavaFX Maven plugin launches the application using `lms.Main`.

The application opens the main Library Management System window, which
contains the catalogue search interface. The embedded H2 database is
configured to use the relative path `./data/lms`.

To run the application from Eclipse:

1.  Import the project using **File → Import → Maven → Existing Maven
    Projects**.
2.  Select the directory containing `pom.xml`.
3.  Allow Maven to resolve the project dependencies.
4.  Run the `lms.Main` class as a Java application, or create a Maven
    Run Configuration using the goal `javafx:run`.

## Default Administrator Account

On startup, `lms.config.AdminSeed` checks whether the following
administrator account exists. If it does not, the application creates
it.

  Field      Initial value
  ---------- -----------------
  Email      `admin@lms.com`
  Password   `Password123`
  Role       `ADMIN`

The password is hashed before it is saved.

**Security warning:** These are hard-coded demonstration credentials in
the supplied source. They must not be used for a publicly accessible or
production deployment. Change the initial credentials in
`AdminSeed.java` before distributing or deploying the application, and
do not reuse the demonstration password.

## Database

The application uses an embedded H2 database configured in:

``` text
src/main/resources/hibernate.properties
```

Current configuration:

``` properties
hibernate.connection.driver_class=org.h2.Driver
hibernate.connection.url=jdbc:h2:./data/lms
hibernate.connection.username=sa
hibernate.connection.password=

hibernate.dialect=org.hibernate.dialect.H2Dialect

hibernate.hbm2ddl.auto=update
hibernate.show_sql=true
hibernate.format_sql=true
```

Important details:

-   The database is stored locally using the relative path `data/lms`.
-   Hibernate uses `hbm2ddl.auto=update` to update the schema when the
    application starts.
-   SQL statements are displayed in the console because
    `hibernate.show_sql` is enabled.
-   The application closes the Hibernate SessionFactory when it exits.

Back up the database file before replacing, moving, or modifying it. The
database is local to the application environment; it is not a shared,
network-hosted database.

## CSV Book Import

The CSV import functionality uses Apache Commons CSV. The first row must
contain the required column headers.

Required headers:

``` csv
isbn,title,author,publisher,categories,publication_year
```

Example:

``` csv
isbn,title,author,publisher,categories,publication_year
9780140449136,The Odyssey,Homer,Penguin Classics,Classics,1996
9780261103573,The Fellowship of the Ring,J.R.R. Tolkien,HarperCollins,Fantasy,1954
```

Import requirements:

-   The file must be readable as UTF-8.
-   The header names must match the required names.
-   Each record must contain a value for ISBN, title, author, publisher,
    and categories.
-   `publication_year` must be a valid integer.
-   Each CSV row is converted into a book record.
-   The current importer reads one category value from the `categories`
    column for each row.
-   Imported books and their `ITEM_ADDED` audit records are saved within
    a transaction. If a runtime error occurs during persistence, the
    transaction is rolled back.

The CSV importer validates the file before saving the imported records.
Invalid headers, missing values, inconsistent rows, or invalid
publication years cause the import to fail with an error.

## Automated Tests

The project uses JUnit 5 and Mockito. Test source files are located in:

``` text
src/test/java/
```

The test suite includes tests for:

-   Authorization
-   Checkout basket behaviour
-   Account creation and login controllers
-   Book management handlers
-   Book import handlers and CSV reading
-   Checkout handlers
-   User and record repositories
-   User model behaviour
-   Search strategies and the search engine
-   Account creation and login ViewModels

Some handler and repository tests use integration-style database
testing. Mockito is used where dependencies need to be isolated.

Run the complete Maven test phase with:

``` bash
mvn test
```

Run a clean build with tests using:

``` bash
mvn clean verify
```

Test results are written under:

``` text
target/surefire-reports/
```

The README describes the tests present in the project; execute the
commands above in your own environment to confirm their current result.

## Using the Application

A typical workflow is:

1.  Launch the application.
2.  Browse or search the catalogue using the search-type selector and
    search field.
3.  Select a result to add an available physical copy to the checkout
    basket.
4.  Log in with a registered account to use borrowing features.
5.  Open the basket to review selected copies and proceed with checkout.
6.  Use the personal books area to review borrowing activity and perform
    available return or renewal actions.
7.  Log in with an employee or administrator account to access inventory
    management.
8.  Add, edit, remove, or import book records as required.

The available controls depend on the authenticated user's role.

## Security and Data Considerations

-   Passwords are hashed before storage through the separate Password
    Utility dependency; plaintext passwords are not intended to be
    stored in the database.
-   The application maintains an in-memory current-user session.
-   Role-based checks control access to protected functionality.
-   Inventory removal deactivates an item rather than physically
    deleting its record, preserving its history.
-   Checkout, return, renewal, inventory changes, and imports create
    event records.
-   Database operations that modify related item and history data use
    Hibernate transactions.
-   The supplied default administrator credentials are for demonstration
    only and must be changed before any real deployment.

This project is a local desktop application. The supplied configuration
does not establish a multi-user network deployment or production hosting
environment.

## Troubleshooting

### Maven cannot resolve `ca.samjoyce:password-utility:1.0.0`

Install the Password Utility JAR into your local Maven repository using
the command in [Setup and Installation](#setup-and-installation).

### Maven reports an unsupported Java version

Check that both `java -version` and `mvn -version` use JDK 21. Configure
`JAVA_HOME` and your IDE's project JDK if necessary.

### The application cannot find or open the database

Run the application from the project root so the relative database path
`./data/lms` resolves as expected. Confirm that the application has
permission to create or write to the `data` directory.

### JavaFX classes or runtime components cannot be found

Confirm that Maven has resolved the JavaFX dependencies and launch the
application using the configured Maven goal:

``` bash
mvn javafx:run
```

### CSV import fails

Check that the file is UTF-8 encoded, includes all six required headers,
and contains non-empty required fields. Confirm that every
`publication_year` value is an integer and that each row has the same
number of columns as the header.

------------------------------------------------------------------------

## License

Obtain permission from the project author before redistributing
or reusing the project outside its intended academic context.
