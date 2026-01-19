package com.solirius.intermediate.library.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a user - open for extension to add role based privileges
 */
public class User {
    private String name;
    private final List<CatalogueItem> reservedItems;

    public User(String name) {
        this.name = name;
        reservedItems = new ArrayList<>();
    }

    public User(String name, List<CatalogueItem> reservedItems) {
        this.name = name;
        this.reservedItems = reservedItems;
    }

    public String getName() {
        return name;
    }

    public List<CatalogueItem> getReservedItems() {
        return reservedItems;
    }

    public boolean isReservedBook(Book book){
        return reservedItems.stream().anyMatch(aBook -> aBook.equals(book));
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Overriden toString that can be used to write each user and their books to a saved state
     * @return
     */
    @Override
    public String toString() {
        String user = name + ':';
        if (!reservedItems.isEmpty()){
            for (CatalogueItem catalogueItem : reservedItems) {
                String item;
                if (catalogueItem instanceof Book){
                    Book book = (Book) catalogueItem;
                    item = "{" + book.getTitle() + ";" + book.getAuthor() + ";" + book.getNumberOfCopies() + ";" + book.isBorrowed() + "}";
                } else {
                    item = catalogueItem.toString() + ",";
                }
                user = user.concat(item);
            }
        }
        return user;
    }

    /**
     * Utilise to compare users for verification checks
     * @param obj
     * @return
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        User user = (User) obj;
        return name.equalsIgnoreCase(user.getName());
    }
}
