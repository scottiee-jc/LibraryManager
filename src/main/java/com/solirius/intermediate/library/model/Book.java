package com.solirius.intermediate.library.model;

import java.util.Objects;

/**
 * Represents a book in the library.
 */
public class Book extends CatalogueItem{

    /**
     * The book's author.
     */
    private final String author;

    /**
     * Creates a book with a title and author.
     * The book is initially not borrowed.
     *
     * @param author the author of the book
     */
    public Book(String title, int numberOfCopies, int available, String author) {
        super(title, numberOfCopies, available);
        this.author = author;
    }

    public Book(String title, String author) {
        super (title, 1, 1);
        this.author = author;
    }

    /**
     * Helps printing a book's features.
     * @return a string representation of the book.
     */
    @Override
    public String toString() {
        return getTitle() + " by " + author
                + " (" + (getAvailableCopies() < getTotalNumberOfCopies() ? getTotalNumberOfCopies() - getAvailableCopies() + " Borrowed" + ", " + getAvailableCopies() + " Available" : "All Available") + ")";
    }

    /**
     * Gets the author of the book.
     *
     * @return the author of the book
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Override the equals method so that only the title and author of an object is compared
     * Compares identity and avoids state comparison (numOfCopies, isBorrowed)
     * @param o
     * @return
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Book book = (Book) o;
        return Objects.equals(getTitle(), book.getTitle()) &&
                Objects.equals(author, book.author);
    }

    /**
     * hashCode implements similar comparison logic to equals
     * @return
     */

    @Override
    public int hashCode() {
        return Objects.hash(getTitle(), author);
    }
}
