package com.solirius.intermediate.library.model;

public class Library {

    String name;
    final LibraryCatalogue libraryCatalogue;
    final UserCatalogue users;

    public Library(String name, LibraryCatalogue libraryCatalogue, UserCatalogue users) {
        this.name = name;
        this.libraryCatalogue = libraryCatalogue;
        this.users = users;
    }

    public String getName() {
        return name;
    }

    public LibraryCatalogue getLibraryCatalogue() {
        return libraryCatalogue;
    }

    public UserCatalogue getUsers() {
        return users;
    }

    public void setName(String name) {
        this.name = name;
    }
}
