package com.example.bookshelf;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "library.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BOOKS = "books";

    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_YEAR = "year_published";
    public static final String COL_AVAILABLE = "available";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BOOKS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_AUTHOR + " TEXT NOT NULL, " +
                COL_YEAR + " INTEGER NOT NULL, " +
                COL_AVAILABLE + " INTEGER NOT NULL DEFAULT 1)";

        db.execSQL(createTable);

        // Insert five sample books
        insertSampleBook(db, "Things Fall Apart", "Chinua Achebe", 1958, 1);
        insertSampleBook(db, "The River Between", "Ngugi wa Thiong'o", 1965, 1);
        insertSampleBook(db, "A Grain of Wheat", "Ngugi wa Thiong'o", 1967, 1);
        insertSampleBook(db, "The Great Gatsby", "F. Scott Fitzgerald", 1925, 0);
        insertSampleBook(db, "Animal Farm", "George Orwell", 1945, 1);
    }

    // Insert sample books
    private void insertSampleBook(SQLiteDatabase db, String title,
                                  String author, int year, int available) {

        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_AUTHOR, author);
        values.put(COL_YEAR, year);
        values.put(COL_AVAILABLE, available);

        db.insert(TABLE_BOOKS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        onCreate(db);
    }

    // Add a new book
    public boolean addBook(String title, String author,
                           int year, int available) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_AUTHOR, author);
        values.put(COL_YEAR, year);
        values.put(COL_AVAILABLE, available);

        long result = db.insert(TABLE_BOOKS, null, values);

        return result != -1;
    }

    // Display all books
    public Cursor getAllBooks() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(TABLE_BOOKS, null, null, null,
                null, null, COL_TITLE + " ASC");
    }

    // Update an existing book
    public boolean updateBook(int id, String title,
                              String author, int year, int available) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_AUTHOR, author);
        values.put(COL_YEAR, year);
        values.put(COL_AVAILABLE, available);

        int result = db.update(TABLE_BOOKS, values,
                COL_ID + "=?", new String[]{String.valueOf(id)});

        return result > 0;
    }

    // Delete a book
    public boolean deleteBook(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(TABLE_BOOKS,
                COL_ID + "=?", new String[]{String.valueOf(id)});

        return result > 0;
    }

    // Search books by title
    public Cursor searchBooks(String title) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(TABLE_BOOKS, null,
                COL_TITLE + " LIKE ?",
                new String[]{"%" + title + "%"},
                null, null, COL_TITLE + " ASC");
    }

    // Get total number of books
    public int getBookCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_BOOKS, null);

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }
}

