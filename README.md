# 📚 Bookshelf – Android Library Management App

## Overview

Bookshelf is a simple Android library management application developed using **Java, XML and SQLite**. The application allows users to manage a collection of books through an easy-to-use interface.

The project demonstrates the implementation of local database management in Android, including CRUD (Create, Read, Update and Delete) operations, search functionality, input validation and database inspection.

## ✨ Features

- **Add Books:** Register new books by entering the title, author, publication year and availability status.
- **View Books:** Display all saved books in an organized list.
- **Update Books:** Edit the details of existing books.
- **Delete Books:** Remove books after confirming the deletion through an AlertDialog.
- **Search Books:** Search the library by book title.
- **Book Count:** Automatically display the total number of books stored in the database.
- **Input Validation:** Prevent empty fields and ensure publication years fall between 1000 and the current year.
- **Local Storage:** Store book information using SQLite, without requiring an internet connection.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application logic |
| XML | User interface design |
| SQLite | Local database management |
| Android Studio | Development environment |
| Database Inspector | Database inspection and verification |

## 🗄️ Database Structure

The application uses an SQLite database named `library.db`.

**Table:** `books`

| Column | Data Type | Description |
|---|---|---|
| id | INTEGER | Primary key, auto-increment |
| title | TEXT | Book title |
| author | TEXT | Book author |
| year_published | INTEGER | Year of publication |
| available | INTEGER | Availability status (1 = Available, 0 = Borrowed) |

### Sample Records

The application automatically inserts five sample books when the database is first created.

| Book Title | Author | Year |
|---|---|---|
| Things Fall Apart | Chinua Achebe | 1958 |
| The River Between | Ngugi wa Thiong'o | 1965 |
| A Grain of Wheat | Ngugi wa Thiong'o | 1967 |
| The Great Gatsby | F. Scott Fitzgerald | 1925 |
| Animal Farm | George Orwell | 1945 |

## 📱 Application Usage

1. Launch the Bookshelf application.
2. View the total number of books and the available book collection.
3. Use the search field to find a book by title.
4. Select **Add New Book** to register a new book.
5. Tap an existing book to edit its information.
6. Long-press a book to initiate deletion.
7. Confirm or cancel the deletion using the confirmation dialog.

## ⚙️ Installation and Setup

### Requirements

- Android Studio
- Android SDK
- Android emulator or physical Android device
- Java development environment

### Steps

1. Clone this repository:

   ```bash
   git clone https://github.com/TabbyMacharia/Bookshelf.git
   ```

2. Open Android Studio.
3. Select **Open** and locate the cloned Bookshelf project.
4. Allow Gradle to sync.
5. Start an Android emulator or connect a physical Android device.
6. Click the **Run** button to launch the application.

## 🧪 Testing and Database Inspection

The application can be tested by adding, viewing, updating, searching and deleting book records.

The SQLite database can be inspected through Android Studio's Database Inspector.

The database is expected to contain at least five sample records when first created.

## 🎯 Learning Objectives

This project demonstrates practical understanding of:

- Android application development using Java.
- XML-based user interface design.
- SQLite database creation and management.
- CRUD operations.
- Database queries and searching.
- Input validation and error handling.
- AlertDialog implementation.
- Android Database Inspector.

## 👩‍💻 Author

**Tabitha Macharia**

Android Development Mini Project

## 📌 Project Status

Completed – Core library management functionality implemented and ready for testing.

---

*Developed as an Android Studio mini project to demonstrate local database management using SQLite.*
