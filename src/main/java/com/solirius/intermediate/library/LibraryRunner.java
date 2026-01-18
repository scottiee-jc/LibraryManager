package com.solirius.intermediate.library;

import com.solirius.intermediate.library.model.Library;
import com.solirius.intermediate.library.model.LibraryCatalogue;
import com.solirius.intermediate.library.model.User;
import com.solirius.intermediate.library.model.UserCatalogue;
import com.solirius.intermediate.library.service.LibraryServiceImplementation;
import com.solirius.intermediate.library.service.UserService;

import java.io.*;
import java.util.Scanner;

import static com.solirius.intermediate.library.constants.LibraryConstants.*;

public class LibraryRunner {
    private final static String libraryFilePath = "library.txt";
    private final static String userFilePath = "libraryUsers.txt";
    private final LibraryServiceImplementation libraryServiceImplementation;
    private final UserService userService;

    LibraryRunner() {
        Library library = new Library("LibraryCatalogue", new LibraryCatalogue(libraryFilePath), new UserCatalogue(userFilePath));
        userService = new UserService(library);
        libraryServiceImplementation = new LibraryServiceImplementation(library, userService);
    }

    public void runLMS() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("Welcome to the LibraryCatalogue Management System!");
        System.out.println("What is your name?");
        String name = scanner.nextLine();
        System.out.println("Hi, " + name + "!");
        User user = new User(name);
        if (!userService.userExists(user)){
            userService.addUser(user);
        } else {
            user = userService.retrieveUser(user);
        }

        while (running) {
            System.out.println(MENU);
            String input = scanner.nextLine();
            if (isValidInput(input)){
                int choice = Integer.parseInt(input.replaceAll("[^0-9]", ""));

                switch (choice) {
                    case ADD_A_BOOK_OPTION -> libraryServiceImplementation.addItemToCatalogue(scanner);
                    case LIST_AVAILABLE_BOOKS -> libraryServiceImplementation.fetchAllItems();
                    case SEARCH_BOOK_OPTION -> libraryServiceImplementation.fetchOneItem(scanner);
                    case BORROW_BOOK_OPTION -> libraryServiceImplementation.borrowItem(scanner, user);
                    case RETURN_BOOK_OPTION -> libraryServiceImplementation.returnItem(scanner, user);
                    case EXIT_OPTION -> {
                        exitOption();
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } else {
                System.out.println("Invalid input. Please try again");
            }
        }
        scanner.close();
    }

    private boolean isValidInput(String input){
        input = input.replaceAll("[^0-9]", "");
        return !input.isEmpty() && !input.isBlank() && input.matches("\\d");
    }

    private void exitOption(){
        System.out.println("Saving library state...");
        try {
            libraryServiceImplementation.saveLibraryState(libraryFilePath);
            userService.saveState();
            System.out.println("LibraryCatalogue state saved successfully.");
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        System.out.println("Thank you for using "
                + "the LibraryCatalogue Management System!");
    }


}
