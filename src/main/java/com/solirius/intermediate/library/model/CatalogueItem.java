package com.solirius.intermediate.library.model;

public abstract class CatalogueItem {

    /**
     * The book's title.
     */
    private final String title;

    private int totalNumberOfCopies;

    private int availableCopies;

    public CatalogueItem(String title, int totalNumberOfCopies, int availableCopies) {
        this.title = title;
        this.totalNumberOfCopies = totalNumberOfCopies;
        this.availableCopies = availableCopies;
    }

    /**
     * Gets the title of the book.
     *
     * @return the title of the book
     */
    public String getTitle() {
        return title;
    }
    public int getTotalNumberOfCopies() {
        return totalNumberOfCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    /**
     * For when a book is returned
     */
    public void incrementCopiesByOne() {
        this.availableCopies = availableCopies + 1;
    }

    /**
     * For when a book is borrowed
     */
    public void decrementCopiesByOne() {
        this.availableCopies = availableCopies - 1;
    }
}
