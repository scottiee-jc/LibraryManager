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

    public void addUser(User user){
        library.getUsers().getLibraryUsers().add(user);
    }

    public boolean userExists(User user){
        return library.getUsers().getLibraryUsers().contains(user);
    }

    public User retrieveUser(User user){
        return library.getUsers().getLibraryUsers().stream().filter(aUser -> aUser.equals(user)).findFirst().get();
    }

    @Override
    public void removeItem(User user, Book book) {
    }

    @Override
    public void addItem(User user, Book book) throws AlreadyBorrowedException {
        if (!user.hasReservedBook(book)){
            user.getReservedItems().add(book);
        } else {
            throw new AlreadyBorrowedException("User has already borrowed this book!");
        }
    }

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
