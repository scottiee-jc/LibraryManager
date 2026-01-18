package com.solirius.intermediate.library.model;

public abstract class CatalogueItem {

    /**
     * The book's title.
     */
    private final String title;

    private int numberOfCopies;

    /**
     * Defines whether the book has been borrowed.
     */
    private boolean isBorrowed;

    public CatalogueItem(String title, int numberOfCopies, boolean isBorrowed) {
        this.title = title;
        this.numberOfCopies = numberOfCopies;
        this.isBorrowed = isBorrowed;
    }

    /**
     * Gets the title of the book.
     *
     * @return the title of the book
     */
    public String getTitle() {
        return title;
    }
    public int getNumberOfCopies() {
        return numberOfCopies;
    }
    public void incrementCopiesByOne() {
        this.numberOfCopies = numberOfCopies + 1;
    }
    public void decrementCopiesByOne() {
        this.numberOfCopies = numberOfCopies - 1;
    }

    public boolean isBorrowed() {
        return isBorrowed;
    }

    public void setBorrowed(boolean borrowed) {
        isBorrowed = borrowed;
    }
}
