
# Library Management System

A JavaFX desktop application for managing a library catalogue, physical book copies, user accounts, borrowing activity, and inventory records.

**Course:** CST8411 – Final Project  
**Author:** Sam Joyce  
**Project:** Library Management System

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [User Roles and Permissions](#user-roles-and-permissions)
- [Application Architecture](#application-architecture)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Downloading and Installing](#downloading-and-installing)
- [Running the Application](#running-the-application)
- [Default Administrator Account](#default-administrator-account)
- [Database](#database)
- [CSV Book Import](#csv-book-import)
- [Automated Tests](#automated-tests)
- [Using the Application](#using-the-application)
- [Security and Data Considerations](#security-and-data-considerations)
- [Troubleshooting](#troubleshooting)
- [License](#license)

---

## Overview

The Library Management System (LMS) is a desktop application developed in Java. It provides a graphical interface for searching a library catalogue, managing book inventory, and recording the circulation of physical book copies.

The application distinguishes between a book's bibliographic information and its individual physical copies. Multiple copies can share the same ISBN and descriptive information, while each copy is tracked separately for availability, checkout status, due dates, and event history.

The application uses JavaFX for its graphical user interface, Hibernate ORM for persistence, and an embedded H2 relational database for local data storage.

The project is distributed as a downloadable ZIP package through GitHub Releases. Installation and application launch are handled through the included Windows batch scripts.

## Features

### Catalogue Search

- Browse the library catalogue from the main application window.
- Search using different criteria:
  - General keyword
  - Title
  - Author
  - ISBN
  - Category
- View catalogue results with ISBN, title, author, available-copy count, and total-copy count.
- View the availability of physical copies associated with a book edition.

The search functionality uses the Strategy design pattern. `SearchEngine` delegates searches to a selected implementation of `SearchStrategy`.

### User Accounts and Authentication

- Create a registered user account.
- Log in and log out.
- Validate account information and password requirements during registration.
- Hash passwords before storing them and verify entered passwords during login using the separate Password Utility dependency.
- Maintain the currently authenticated user through the application session.

### Checkout and Circulation

- Add an available physical copy to the checkout basket.
- Remove a selected copy from the basket.
- Check out items in the basket.
- Return borrowed items.
- Renew borrowed items.
- Track checkout, return, and renewal events.
- Maintain due dates and the checked-in status of each physical copy.
- Retain failed checkout items in the basket so they can be reviewed or retried.

The basket stores the identifiers of physical copies rather than treating all copies of an ISBN as one item. A copy must be active, checked in, and not already in the basket to be selected.

### Personal Borrowing Records

- View books associated with the logged-in user's borrowing activity.
- Review borrowing records and item history.
- Return selected borrowed books.

### Inventory Management

Employees and administrators can access inventory management functionality, including:

- Add book records and physical copies.
- Edit book information.
- View and manage physical copies.
- Remove a book from active inventory.

Removing a book marks it inactive rather than deleting its historical information. Inventory changes create corresponding event records.

### CSV Book Import

- Import book records from a CSV file.
- Validate required column headers and record values.
- Save imported books and their `ITEM_ADDED` history records as part of a database transaction.

---

## User Roles and Permissions

The application defines four roles in `lms.model.Role`.

| Role | Catalogue Access | Borrowing Functions | Inventory Management |
|---|---|---|---|
| `VISITOR` | Yes | No | No |
| `REGISTERED` | Yes | Yes | No |
| `EMPLOYEE` | Yes | As permitted by role configuration | Yes |
| `ADMIN` | Yes | Yes | Yes |

- **Visitor:** Can browse and search the catalogue. A visitor can create an account or log in.
- **Registered User:** Can use borrowing functionality, including the checkout basket and personal borrowing views.
- **Employee:** Has access to inventory management functionality.
- **Administrator:** Has administrative-level access to borrowing and inventory functionality.

Role checks are represented by the `Role` enum and the authorization/session classes. The main navigation also enables or disables controls according to the current user's permissions.

---

## Application Architecture

The project uses a layered, MVVM-inspired design to separate the JavaFX presentation layer from application logic and persistence.

- **Presentation Layer:** JavaFX views are defined using FXML. Controllers handle UI events and coordinate with ViewModels.
- **ViewModel Layer:** ViewModels coordinate presentation state and invoke application services.
- **Service and Handler Layer:** Service interfaces define application operations. Handler classes implement business operations such as checkout, book management, and CSV import.
- **Search Layer:** `SearchEngine` uses interchangeable search strategies to search by keyword, title, author, ISBN, or category.
- **Repository and DAO Layers:** Repositories and DAOs provide database access.
- **Domain Model:** Entities such as `Book`, `Borrowable`, `User`, and `Record` represent the library's data and relationships.
- **Persistence:** Hibernate ORM maps domain entities to the embedded H2 database.

### Main Domain Concepts

- `Borrowable` is the abstract persistent base class for items that can be borrowed.
- `Book` extends `Borrowable` and stores bibliographic information.
- `User` represents an application user and their role.
- `Record` stores an event associated with a borrowable item and, where applicable, a user.
- `Events` identifies event types such as `ITEM_ADDED`, `ITEM_REMOVED`, `UPDATED`, `CHECKED_OUT`, `RETURNED`, and `RENEWED`.

---

## Technology Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 or later | Primary programming language |
| JavaFX | 21 | Desktop graphical user interface |
| FXML | — | JavaFX view layout definitions |
| CSS | — | Interface styling |
| Jakarta Persistence (JPA) | As configured in Maven | Persistence annotations and entity mapping |
| Hibernate ORM | 6.6.2.Final | Object-relational mapping |
| H2 Database | 2.4.240 | Embedded relational database |
| Maven | Installed separately | Dependency management and build lifecycle |
| Apache Commons CSV | 1.10.0 | CSV parsing |
| JUnit Jupiter | 5.10.1 | Automated testing |
| JUnit Platform Suite | 1.10.1 | Test suite organization |
| Mockito | 5 | Mocking for isolated tests |
| Password Utility | 1.0.0 | Password hashing and verification |
| Eclipse IDE | — | Development environment |
| Scene Builder | — | FXML interface design |
| Git | — | Version control |

The exact dependency declarations and plugin versions are maintained in `pom.xml`.

---

## Project Structure

The main source code is organized under `src/main`.

```text
CST8411_FinalProject/
├── data/
│   └── lms.mv.db
├── dependencies/
│   └── password-utility-1.0.0.jar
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
├── dependencies/
│   └── password-utility-1.0.0.jar
├── install.bat
├── run.bat
├── pom.xml
└── README.md
```

The GitHub Release distribution package should include the README, batch scripts, Maven project files, source code, and Password Utility JAR.

The local H2 database is generated when the application runs. Existing database files should be preserved when updating an installation.

---

## Prerequisites

The target computer must have the following software installed:

1. **Java Development Kit (JDK) 21 or later** – Required to compile and run the application. Newer JDK versions, such as Java 25, are also supported by the project's Java 21 compilation target.
2. **Apache Maven** – Required to resolve dependencies, compile the application, and launch the JavaFX application.
3. **Internet connection** – Required during initial installation so Maven can download the project's external dependencies.

Both Java and Maven must be configured in the system's PATH environment variable.

Verify the installations using the following commands:

```bat
java -version
javac -version
mvn -version
```

The Java compiler and the Java version reported by Maven should both be Java 21 or later.

---

## Downloading and Installing

### 1. Download the Application

The application is distributed through the project's GitHub Releases page.

Visit:

**[Library Management System – GitHub Releases](https://github.com/SamDJoyce/CST8411_FinalProject/releases)**

Download the latest LMS distribution ZIP package from the Assets section of the release.

Extract the ZIP file to a directory on the target Windows computer.

The extracted directory should contain the following files and folders:

```text
LMS/
├── dependencies/
│   └── password-utility-1.0.0.jar
├── src/
│   ├── main/
│   └── test/
├── install.bat
├── run.bat
├── pom.xml
└── README.md
```

### 2. Run the Installation Script

Open the extracted application directory and execute:

```text
install.bat
```

The installation script performs the following operations:

1. Verifies that the project directory contains `pom.xml`.
2. Checks that a Java compiler is installed.
3. Verifies that the installed Java version is 21 or later.
4. Checks that Maven is installed and available through PATH.
5. Verifies that the Password Utility JAR exists in the `dependencies` directory.
6. Installs the Password Utility JAR into the user's local Maven repository.
7. Executes `mvn clean compile` to compile the application and resolve its dependencies.

If installation completes successfully, a confirmation message is displayed.

### 3. Password Utility Dependency

The project's `pom.xml` declares the following custom dependency:

```xml
<dependency>
    <groupId>ca.samjoyce</groupId>
    <artifactId>password-utility</artifactId>
    <version>1.0.0</version>
</dependency>
```

This dependency is not retrieved from Maven Central. Its JAR file is included in the GitHub Release package under:

```text
dependencies/password-utility-1.0.0.jar
```

The `install.bat` script registers the JAR in the user's local Maven repository so that Maven can resolve it when compiling and running the LMS.

The installation script handles this step automatically. It should not be necessary to install the dependency manually.

---

## Running the Application

After installation completes successfully, execute:

```text
run.bat
```

The launch script starts the application using the Maven JavaFX plugin:

```bat
mvn javafx:run
```

The JavaFX Maven plugin launches the application using `lms.Main`.

The application opens the main Library Management System window, which contains the catalogue search interface.

The application should be launched from the extracted project directory so that the relative database path `./data/lms` resolves correctly.

### Running from Eclipse

For development purposes, the application can also be launched from Eclipse:

1. Import the project using **File → Import → Maven → Existing Maven Projects**.
2. Select the directory containing `pom.xml`.
3. Allow Maven to resolve the project dependencies.
4. Run the `lms.Main` class as a Java application, or create a Maven Run Configuration using the goal `javafx:run`.

---

## Default Administrator Account

On startup, `lms.config.AdminSeed` checks whether the following administrator account exists. If it does not, the application creates it.

| Field | Initial Value |
|---|---|
| Email | `admin@lms.com` |
| Password | `Password123` |
| Role | `ADMIN` |

The password is hashed before it is saved.

**Security warning:** These are demonstration credentials defined in the supplied source code. They must not be used for a publicly accessible or production deployment.

Before distributing a release for real-world use, change the initial administrator credentials in `AdminSeed.java` and rebuild the application. Do not reuse the demonstration password.

---

## Database

The application uses an embedded H2 database configured in:

```text
src/main/resources/hibernate.properties
```

The current configuration is:

```properties
hibernate.connection.driver_class=org.h2.Driver
hibernate.connection.url=jdbc:h2:./data/lms
hibernate.connection.username=sa
hibernate.connection.password=

hibernate.dialect=org.hibernate.dialect.H2Dialect

hibernate.hbm2ddl.auto=update
hibernate.show_sql=true
hibernate.format_sql=true
```

### Database Details

- The database is stored locally using the relative path `data/lms`.
- The database file is generated when the application initializes the database.
- Hibernate uses `hbm2ddl.auto=update` to update the schema when the application starts.
- SQL statements are displayed in the console because `hibernate.show_sql` is enabled.
- The application closes the Hibernate `SessionFactory` when it exits.

### Database Backups

The database contains application information, including:

- User accounts and roles.
- Book catalogue information.
- Individual physical book copies.
- Checkout and return records.
- Book history and inventory events.

The database is stored locally and is not a shared, network-hosted database.

To back up the application data:

1. Close the LMS application.
2. Navigate to the application's `data` directory.
3. Copy the H2 database files to a separate backup location.
4. Preserve the backup when replacing or updating the application.

Do not delete the `data` directory when installing a new application release if existing application data must be retained.

The current deployment configuration is intended for local desktop use. It does not provide a centralized database server for multiple computers to access simultaneously.

---

## CSV Book Import

The CSV import functionality uses Apache Commons CSV. The first row must contain the required column headers.

### Required Headers

```csv
isbn,title,author,publisher,categories,publication_year
```

### Example

```csv
isbn,title,author,publisher,categories,publication_year
9780140449136,The Odyssey,Homer,Penguin Classics,Classics,1996
9780261103573,The Fellowship of the Ring,J.R.R. Tolkien,HarperCollins,Fantasy,1954
```

### Import Requirements

- The file must be readable as UTF-8.
- The header names must match the required names.
- Each record must contain a value for ISBN, title, author, publisher, and categories.
- `publication_year` must be a valid integer.
- Each CSV row is converted into a book record.
- The current importer reads one category value from the `categories` column for each row.
- Imported books and their `ITEM_ADDED` audit records are saved within a transaction. If a runtime error occurs during persistence, the transaction is rolled back.

The CSV importer validates the file before saving the imported records. Invalid headers, missing values, inconsistent rows, or invalid publication years cause the import to fail with an error.

## Sample Data

The `sample-data` directory contains `Books.csv`, a sample book catalogue
that can be imported using the application's CSV import functionality.

To load the sample catalogue:

1. Launch the application.
2. Log in using an employee or administrator account.
3. Open Book Inventory.
4. Select the CSV import option.
5. Browse to `sample-data/Books.csv` and import the file.

---

## Automated Tests

The project uses JUnit 5 and Mockito. Test source files are located under:

```text
src/test/java/
```

The test suite includes tests for:

- Authorization.
- Checkout basket behaviour.
- Account creation and login controllers.
- Book management handlers.
- Book import handlers and CSV reading.
- Checkout handlers.
- User and record repositories.
- User model behaviour.
- Search strategies and the search engine.
- Account creation and login ViewModels.

Some handler and repository tests use integration-style database testing. Mockito is used where dependencies need to be isolated.

The complete JUnit test suite was executed through Eclipse. The recorded test results were:

| Test Result | Count |
|---|---:|
| Tests executed | 236 |
| Passed | 236 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

The Maven test phase can be executed from the project root using:

```bat
mvn test
```

Test reports are written under:

```text
target/surefire-reports/
```

The recorded 236-test result was obtained through Eclipse. Maven test execution should be verified separately in the target environment.

---

## Using the Application

A typical workflow is:

1. Launch the application using `run.bat`.
2. Browse or search the catalogue using the search-type selector and search field.
3. Select a result to add an available physical copy to the checkout basket.
4. Log in with a registered account to use borrowing features.
5. Open the basket to review selected copies and proceed with checkout.
6. Use the personal books area to review borrowing activity and perform available return or renewal actions.
7. Log in with an employee or administrator account to access inventory management.
8. Add, edit, remove, or import book records as required.

The available controls depend on the authenticated user's role.

---

## Security and Data Considerations

- Passwords are hashed before storage through the separate Password Utility dependency; plaintext passwords are not intended to be stored in the database.
- The application maintains an in-memory current-user session.
- Role-based checks control access to protected functionality.
- Inventory removal deactivates an item rather than physically deleting its record, preserving its history.
- Checkout, return, renewal, inventory changes, and imports create event records.
- Database operations that modify related item and history data use Hibernate transactions.
- The supplied default administrator credentials are for demonstration only and must be changed before any real deployment.
- The local H2 database should be backed up regularly.

This project is a local desktop application. The supplied configuration does not establish a multi-user network deployment or production hosting environment.

---

## Troubleshooting

### Maven Cannot Resolve `ca.samjoyce:password-utility:1.0.0`

Confirm that the Password Utility JAR is present at:

```text
dependencies/password-utility-1.0.0.jar
```

Run `install.bat` again to register the dependency in the local Maven repository.

### Java 21 or Later Is Not Detected

Verify the installed Java versions:

```bat
java -version
javac -version
mvn -version
```

The application requires JDK 21 or later. Confirm that `JAVA_HOME` and PATH point to a compatible JDK installation.

Also verify the Java version reported by Maven. Maven may use a different Java installation from the one returned by `java -version`.

### Maven Is Not Recognized

If Windows reports that `mvn` is not recognized, install Apache Maven and add its `bin` directory to the system PATH.

Close and reopen the command prompt after changing environment variables.

### The Application Cannot Find or Open the Database

Run the application from the project root so the relative database path `./data/lms` resolves as expected.

Confirm that the application has permission to create or write to the `data` directory.

### JavaFX Classes or Runtime Components Cannot Be Found

Confirm that Maven has resolved the JavaFX dependencies and launch the application using the configured Maven goal:

```bat
mvn javafx:run
```

### CSV Import Fails

Check that the file is UTF-8 encoded, includes all six required headers, and contains non-empty required fields.

Confirm that every `publication_year` value is an integer and that each row has the same number of columns as the header.

---

## License

This project was developed as an academic final project for CST8411 at Algonquin College.

Obtain permission from the project author before redistributing or reusing the project outside its intended academic context.
