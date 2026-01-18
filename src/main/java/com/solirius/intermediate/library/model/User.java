package com.solirius.intermediate.library.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    public boolean hasReservedBook(Book book){
        return reservedItems.stream().anyMatch(aBook -> aBook.equals(book));
    }

    public void setName(String name) {
        this.name = name;
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        User user = (User) obj;
        return Objects.equals(name, user.getName());
    }
}
