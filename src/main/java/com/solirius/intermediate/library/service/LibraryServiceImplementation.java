package com.solirius.intermediate.library.service;

import com.solirius.intermediate.library.exceptions.AlreadyBorrowedException;
import com.solirius.intermediate.library.exceptions.NotBorrowedException;
import com.solirius.intermediate.library.model.Library;
import com.solirius.intermediate.library.model.User;
import com.solirius.intermediate.library.exceptions.BookNotFoundException;
import com.solirius.intermediate.library.repository.LibraryRepository;
import com.solirius.intermediate.library.model.Book;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class LibraryServiceImplementation implements LibraryRepository, CatalogueItemService {
    private Library library;
    private final UserService userService;

    public LibraryServiceImplementation(Library library, UserService userService) {
        this.library = library;
        this.userService = userService;
    }

    public void saveLibraryState(String filePath) throws IOException {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(filePath))) {
            List<Book> books = library.getLibraryCatalogue().getBooks();
            for (Book book : books) {
                writer.write(book.getTitle() + ";"
                        + book.getAuthor() + ";"
                        + book.getAvailableCopies() + "/"
                        + book.getTotalNumberOfCopies());
                writer.newLine();
            }
        }
    }

    /**
     * exits the program, saving the library state for catalogue items and users
     */

    public void exitLibrary(String libraryFilePath){
        System.out.println("Saving library state...");
        try {
            saveLibraryState(libraryFilePath);
            userService.saveState();
            System.out.println("LibraryCatalogue state saved successfully.");
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        System.out.println("Thank you for using "
                + "the LibraryCatalogue Management System!");
    }
    @Override
    public void borrowItem(Scanner scanner, User user) {
        System.out.print("Enter the title of the book to borrow: ");
        String title = scanner.nextLine();
        System.out.print("Now enter the author: ");
        String author = scanner.nextLine();
        Book book = new Book(title, author);
        try {
            if (library.getLibraryCatalogue().canBorrowBook(book)){
                // implement borrow logic
                Book existingBook = library.getLibraryCatalogue().searchBook(book);
                if (existingBook.getTotalNumberOfCopies() == 1){
                    existingBook.decrementCopiesByOne();
                }
                userService.addItem(user, book);
                library.getUsers().updateUserRecord(user);
                System.out.println("Book borrowed successfully!");
            };
        } catch (BookNotFoundException | AlreadyBorrowedException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void returnItem(Scanner scanner, User user) {
        System.out.print("Enter the title of the book to return: ");
        String title = scanner.nextLine();
        System.out.print("Now enter the author: ");
        String author = scanner.nextLine();
        try {
            if (!isValidInput(title) || !isValidInput(author)){
                throw new RuntimeException("Input cannot be empty");
            } else {
                Book tempBook = new Book(title, author);
                if (!user.isReservedBook(tempBook)){
                    throw new NotBorrowedException("Book has not been borrowed");
                }
                if (library.getLibraryCatalogue().canReturnBook(tempBook)){
                    Book book = library.getLibraryCatalogue().searchBook(tempBook);
                    // implement return logic
                    user.getReservedItems().remove(book);
                    book.incrementCopiesByOne();
                    System.out.println("Book returned successfully!");
                }
            }
        } catch (IOException | BookNotFoundException | NotBorrowedException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    private boolean isValidInput(String input){
        return !input.isEmpty() && !input.isBlank();
    }

    @Override
    public void addItemToCatalogue(Scanner scanner) {
        boolean bookAdded = false;
        while (!bookAdded){
            System.out.print("Enter book title: ");
            String title = scanner.nextLine();
            System.out.print("Enter book author: ");
            String author = scanner.nextLine();
            Book bookToAdd = new Book(title, author);
            if (library.getLibraryCatalogue().bookExists(bookToAdd)){
                System.out.println("Book already exists. Enter 7 to proceed to add a new title, otherwise 8 to add another copy of the book.");
                String choice = scanner.nextLine();
                if (!isValidChoice(choice)){

                }
                if (Integer.parseInt(choice) == 7){
                    library.getLibraryCatalogue().searchBook(bookToAdd).incrementCopiesByOne();
                    bookAdded = true;
                }
            } else {
                library.getLibraryCatalogue().addBook(bookToAdd);
                System.out.println("Book added successfully!");
                bookAdded = true;
            }
        }
    }

    @Override
    public void removeItemFromCatalogue(Scanner scanner) {
        boolean bookRemoved = false;
        while (!bookRemoved){
            System.out.print("Enter book title: ");
            String title = scanner.nextLine();
            System.out.print("Enter book author: ");
            String author = scanner.nextLine();
            Book bookToRemove = new Book(title, author);
            if (!library.getLibraryCatalogue().bookExists(bookToRemove)){
                System.out.println("Book doesn't exist. Try again");
            } else {
                if (library.getLibraryCatalogue().searchBook(bookToRemove).getTotalNumberOfCopies() > 1){
                    boolean isValidChoice = false;
                    while (!isValidChoice){
                        System.out.println("Book found. If you would like to remove all copies enter 7, or enter 8 to remove one copy");
                        String choice = scanner.nextLine();
                        if (isValidChoice(choice)){
                            if (Integer.parseInt(choice) == 7){
                                library.getLibraryCatalogue().removeBook(bookToRemove, true);
                            } else {
                                library.getLibraryCatalogue().removeBook(bookToRemove, false);
                            }
                            isValidChoice = true;
                        } else {
                            System.out.println(choice + "is not valid. Please enter 7 to remove all copies, or 8 to remove a certain amount");
                        }
                    }
                    bookRemoved = true;
                } else {
                    library.getLibraryCatalogue().removeBook(bookToRemove, true);
                    System.out.println("Book removed successfully!");
                }
            }
        }
    }

    private boolean isValidChoice(String choice){
        return !choice.isBlank() && (choice.contains("7") || choice.contains("8"));
    }

    @Override
    public void fetchAllItems() {
        System.out.println("Available books:");
        for (Book book : library.getLibraryCatalogue().viewAvailableBooks()) {
            System.out.println(book);
        }
    }

    @Override
    public void fetchOneItem(Scanner scanner) {
        System.out.print("Enter the title of the book to search: ");
        String title = scanner.nextLine();
        System.out.print("Enter book author: ");
        String author = scanner.nextLine();
        try {
            Book bookToSearch = new Book(title, author);
            Book foundBook = library.getLibraryCatalogue().searchBook(bookToSearch);
            System.out.println(foundBook.getTitle());
        } catch (NoSuchElementException e){
            System.out.println("Book does not exist in the catalogue!");
        }
    }
}
