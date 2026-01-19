package com.solirius.intermediate.library.service;

import com.solirius.intermediate.library.exceptions.AlreadyBorrowedException;
import com.solirius.intermediate.library.model.Book;
import com.solirius.intermediate.library.model.Library;
import com.solirius.intermediate.library.model.User;
import com.solirius.intermediate.library.repository.UserItemsRepository;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class UserService implements UserItemsRepository {

    private final String userFilePath = "libraryUsers.txt";
    private final Library library;

    public UserService(Library library) {
        this.library = library;
    }

    /**
     * Saves a user to the library state
     * @param user
     */
    public void addUser(User user) {
        if (user == null){
            throw new IllegalArgumentException("User cannot be null");
        } else {
            library.getUsers().getLibraryUsers().add(user);
        }
    }

    /**
     * Validates the existence of a user
     * @param user
     * @return
     */
    public boolean userExists(User user){
        return library.getUsers().getLibraryUsers().contains(user);
    }

    /**
     * Retrieves a user based on the values used in the overriden @equals method in User
     * @param user
     * @return
     */
    public User retrieveUser(User user){
        if (user == null){
            throw new IllegalArgumentException("User cannot be null");
        } else {
            return library.getUsers()
                    .getLibraryUsers()
                    .stream()
                    .filter(aUser -> aUser.equals(user))
                    .findFirst()
                    .orElseThrow();
        }
    }

    @Override
    public void removeItem(User user, Book book) {
        // todo in future
    }

    /**
     * adds an item to the user reserved list of items if they haven't already reserved it
     * @param user
     * @param book
     * @throws AlreadyBorrowedException if user has already reserved this book
     */
    @Override
    public void addItem(User user, Book book) throws AlreadyBorrowedException {
        if (book == null){
            throw new IllegalArgumentException("Book cannot be null");
        }
        if (!user.isReservedBook(book)){
            user.getReservedItems().add(book);
        } else {
            throw new AlreadyBorrowedException("User has already borrowed this book!");
        }
    }

    /**
     * Saves the list of users to a persistence file, similarly to the library catalogue
     */
    @Override
    public void saveState() {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(userFilePath))) {
            for (User user : library.getUsers().getLibraryUsers()) {
                writer.write(user.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
