package com.solirius.intermediate.library.model;

/**
 * Library class restructured to represent a simple domain model, holding the users and library catalogue, as well as a name
 */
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
