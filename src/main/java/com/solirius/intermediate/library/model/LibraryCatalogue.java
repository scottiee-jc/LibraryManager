package com.solirius.intermediate.library.model;

import com.solirius.intermediate.library.exceptions.AlreadyBorrowedException;
import com.solirius.intermediate.library.exceptions.BookNotFoundException;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a library catalogue that holds a collection of books.
 */
public class LibraryCatalogue {

    private final List<Book> books;

    /**
     * Loads the state of the library from a file via its constructor instance.
     *
     * @param filePath the path to load the file
     * @throws IOException if an I/O error occurs
     */
    public LibraryCatalogue(String filePath) {
        books = new ArrayList<>();
        if (filePath != null) {
            try (BufferedReader reader = new BufferedReader(
                    new FileReader(filePath))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.isBlank()){
                        String[] parts = line.split(";");
                        String title = parts[0];
                        String author = parts[1];
                        String[] copies = parts[2].split("/");
                        int available = Integer.parseInt(copies[0]);
                        int numOfCopies = Integer.parseInt(copies[1]);
                        Book book = new Book(title, numOfCopies, available, author);
                        books.add(book);
                    }
                }
            } catch (IOException e) {
                System.out.println("Could not load library catalogue records. Starting fresh.");
            }
        }
    }

    /**
     * Adds a book to the library.
     *
     * @param book the book to add
     */
    public void addBook(final Book book) {
        if (bookExists(book)) {
            Book libBook = searchBook(book);
            libBook.incrementCopiesByOne();
        } else {
            books.add(book);
        }
    }

    /**
     * Removes a book from the library if the book exists and has one copy left, else decrements copies by one
     *
     * @param book
     */
    public void removeBook(final Book book, boolean removeAll) {
        if (bookExists(book) && book.getTotalNumberOfCopies() > 1 && !removeAll) {
            Book libBook = searchBook(book);
            libBook.decrementCopiesByOne();
        } else {
            books.remove(book);
        }
    }

    /**
     * Checks if a book already exists in the catalogue
     *
     * @param book
     * @return
     */
    public boolean bookExists(Book book) {
        return books.stream().anyMatch(book1 -> book1.equals(book));
    }

    /**
     * Gets all books in the library cache
     * @return
     */
    public List<Book> getBooks() {
        return books;
    }

    /**
     * Gets a list of available books.
     *
     * @return a list of books that are not borrowed
     */
    public List<Book> viewAvailableBooks() {
        List<Book> availableBooks = new ArrayList<>();
        for (Book book : books) {
            if (book.getAvailableCopies() >= 1) {
                availableBooks.add(book);
            }
        }
        return availableBooks;
    }

    /**
     * Searches for a book by its title.
     *
     * @param book to search for
     * @return the book if found, otherwise throws NoElementFoundException
     */
    public Book searchBook(Book book) {
        return books.stream()
                .filter(aBook -> aBook.equals(book))
                .findAny()
                .orElseThrow();
    }

    /**
     * Checks if a book can be borrowed by utilising the searchBook method.
     *
     * @param book to be searched for
     * @return true if the book is successfully borrowed, otherwise false
     */
    public boolean canBorrowBook(Book book) throws BookNotFoundException, AlreadyBorrowedException {
        Book searchBook = searchBook(book);
        if (searchBook == null) {
            throw new BookNotFoundException("Book not found: " + book.getTitle());
        } else if (searchBook.getAvailableCopies() == 0){
            throw new AlreadyBorrowedException("No copies of the book are available!");
        }
        return true;
    }

    /**
     * Returns a book by its title.
     *
     * @param book the title of the book to return
     * @return true if the book is successfully returned, otherwise false
     */
    public boolean canReturnBook(Book book) throws IOException, BookNotFoundException {
        Book searchBook = searchBook(book);

        if (searchBook != null && searchBook.getAvailableCopies() == searchBook.getTotalNumberOfCopies()) {
            throw new IOException("Book already in catalogue: " + book.getTitle());
        } else if (book == null) {
            throw new BookNotFoundException("Book doesn't exist - cannot be returned");
        } else {
            return true;
        }
    }
}
