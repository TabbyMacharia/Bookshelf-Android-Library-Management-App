package com.example.bookshelf;

import android.os.Bundle;
import android.database.Cursor;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.view.LayoutInflater;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;

    TextView tvBookCount;
    EditText etSearch;
    Button btnAddBook;
    ListView listBooks;

    ArrayList<Book> books = new ArrayList<>();
    ArrayAdapter<Book> adapter;

    // Book information
    static class Book {
        int id;
        String title;
        String author;
        int year;
        int available;

        Book(int id, String title, String author,
             int year, int available) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.year = year;
            this.available = available;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect to database
        dbHelper = new DatabaseHelper(this);

        // Connect XML components
        tvBookCount = findViewById(R.id.tvBookCount);
        etSearch = findViewById(R.id.etSearch);
        btnAddBook = findViewById(R.id.btnAddBook);
        listBooks = findViewById(R.id.listBooks);

        // Display books
        refreshBooks("");

        // Add book button
        btnAddBook.setOnClickListener(v -> showBookDialog(null));

        // Search books
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                refreshBooks(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Tap a book to edit it
        listBooks.setOnItemClickListener((parent, view, position, id) -> {
            Book selectedBook = books.get(position);
            showBookDialog(selectedBook);
        });

        // Long press a book to delete it
        listBooks.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    Book selectedBook = books.get(position);
                    confirmDelete(selectedBook);

                    return true;
                });
    }

    // Display books and update total count

    private void refreshBooks(String search) {

        Cursor cursor;

        if (search == null || search.trim().isEmpty()) {
            cursor = dbHelper.getAllBooks();
        } else {
            cursor = dbHelper.searchBooks(search.trim());
        }

        books.clear();

        try {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title"));

                String author = cursor.getString(
                        cursor.getColumnIndexOrThrow("author"));

                int year = cursor.getInt(
                        cursor.getColumnIndexOrThrow("year_published"));

                int available = cursor.getInt(
                        cursor.getColumnIndexOrThrow("available"));

                books.add(new Book(id, title, author, year, available));
            }

        } finally {
            cursor.close();
        }

        adapter = new ArrayAdapter<Book>(
                this, R.layout.item_book, books) {

            @Override
            public View getView(int position, View convertView,
                                android.view.ViewGroup parent) {

                View view = convertView;

                if (view == null) {
                    view = LayoutInflater.from(MainActivity.this)
                            .inflate(R.layout.item_book, parent, false);
                }

                Book book = getItem(position);

                TextView title = view.findViewById(R.id.tvBookTitle);
                TextView author = view.findViewById(R.id.tvBookAuthor);
                TextView year = view.findViewById(R.id.tvBookYear);
                TextView status = view.findViewById(R.id.tvBookStatus);

                title.setText(book.title);
                author.setText("By " + book.author);
                year.setText("Published: " + book.year);

                if (book.available == 1) {
                    status.setText("Available");
                    status.setTextColor(0xFF267A69);
                    status.setBackgroundColor(0xFFE4F4EC);
                } else {
                    status.setText("Borrowed");
                    status.setTextColor(0xFFB45309);
                    status.setBackgroundColor(0xFFFFF1DC);
                }

                return view;
            }
        };

        listBooks.setAdapter(adapter);

        tvBookCount.setText(
                String.valueOf(dbHelper.getBookCount()));
    }


    // Add or edit a book
    private void showBookDialog(Book book) {

        boolean isEditing = book != null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (20 * getResources()
                .getDisplayMetrics().density);

        layout.setPadding(padding, padding, padding, padding);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Book Title");
        etTitle.setSingleLine(true);
        layout.addView(etTitle);

        EditText etAuthor = new EditText(this);
        etAuthor.setHint("Author");
        etAuthor.setSingleLine(true);
        layout.addView(etAuthor);

        EditText etYear = new EditText(this);
        etYear.setHint("Publication Year");
        etYear.setInputType(InputType.TYPE_CLASS_NUMBER);
        etYear.setSingleLine(true);
        layout.addView(etYear);

        CheckBox cbAvailable = new CheckBox(this);
        cbAvailable.setText("Book is available");
        cbAvailable.setChecked(true);
        layout.addView(cbAvailable);

        // Fill fields when editing
        if (isEditing) {
            etTitle.setText(book.title);
            etAuthor.setText(book.author);
            etYear.setText(String.valueOf(book.year));
            cbAvailable.setChecked(book.available == 1);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEditing ? "Edit Book" : "Add New Book")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(
                        isEditing ? "Update" : "Save", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String title = etTitle.getText().toString().trim();
                        String author = etAuthor.getText().toString().trim();
                        String yearText = etYear.getText().toString().trim();

                        // Validate empty fields
                        if (title.isEmpty() || author.isEmpty()
                                || yearText.isEmpty()) {

                            Toast.makeText(this,
                                    "Please fill in all fields",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int year;

                        try {
                            year = Integer.parseInt(yearText);
                        } catch (NumberFormatException e) {
                            etYear.setError("Enter a valid year");
                            return;
                        }

                        int currentYear = Calendar.getInstance()
                                .get(Calendar.YEAR);

                        // Validate publication year
                        if (year < 1000 || year > currentYear) {

                            etYear.setError(
                                    "Year must be between 1000 and "
                                            + currentYear);
                            return;
                        }

                        int available = cbAvailable.isChecked() ? 1 : 0;

                        boolean success;

                        if (isEditing) {

                            success = dbHelper.updateBook(
                                    book.id, title, author, year, available);

                        } else {

                            success = dbHelper.addBook(
                                    title, author, year, available);
                        }

                        if (success) {

                            Toast.makeText(this,
                                    isEditing ? "Book updated successfully"
                                            : "Book added successfully",
                                    Toast.LENGTH_SHORT).show();

                            refreshBooks(etSearch.getText().toString());
                            dialog.dismiss();

                        } else {

                            Toast.makeText(this,
                                    "Operation failed",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.show();
    }

    // Confirm before deleting
    private void confirmDelete(Book book) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Book")
                .setMessage("Are you sure you want to delete \""
                        + book.title + "\"?")
                .setPositiveButton("Yes, Delete",
                        (dialog, which) -> {

                            boolean deleted = dbHelper.deleteBook(book.id);

                            if (deleted) {
                                Toast.makeText(this,
                                        "Book deleted successfully",
                                        Toast.LENGTH_SHORT).show();

                                refreshBooks(etSearch.getText().toString());
                            } else {
                                Toast.makeText(this,
                                        "Could not delete book",
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
