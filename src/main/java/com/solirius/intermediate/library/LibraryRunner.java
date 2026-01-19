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

/**
 * Dedicated class containing the switch logic to control the flow of the program
 */
public class LibraryRunner {
    private final static String libraryFilePath = "library.txt";
    private final static String userFilePath = "libraryUsers.txt";
    private final LibraryServiceImplementation libraryServiceImplementation;
    private final UserService userService;
    private Scanner scanner;

    /**
     * Initiliases the services used to manage the user / catalogue business logic
     */
    LibraryRunner() {
        Library library = new Library("LibraryCatalogue", new LibraryCatalogue(libraryFilePath), new UserCatalogue(userFilePath));
        userService = new UserService(library);
        libraryServiceImplementation = new LibraryServiceImplementation(library, userService);
    }

    /**
     * method to run the library management system.
     */
    public void runLMS() {
        scanner = new Scanner(System.in);
        boolean running = true;
        User user = userManagementFunction(scanner);

        while (running) {
            System.out.println(MENU);
            String input = scanner.nextLine();
            if (isValidInput(input)){ // validates input

                int choice = Integer.parseInt(input.replaceAll("[^0-9]", "")); // removes non-digit chars

                switch (choice) {
                    case ADD_A_BOOK_OPTION -> libraryServiceImplementation.addItemToCatalogue(scanner);
                    case LIST_AVAILABLE_BOOKS -> libraryServiceImplementation.fetchAllItems();
                    case SEARCH_BOOK_OPTION -> libraryServiceImplementation.fetchOneItem(scanner);
                    case BORROW_BOOK_OPTION -> libraryServiceImplementation.borrowItem(scanner, user);
                    case RETURN_BOOK_OPTION -> libraryServiceImplementation.returnItem(scanner, user);
                    case EXIT_OPTION -> {
                        libraryServiceImplementation.exitLibrary(libraryFilePath);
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

    /**
     * Handles the user onboarding
     * @param scanner
     * @return
     */
    private User userManagementFunction(Scanner scanner){
        System.out.println("Welcome to the LibraryCatalogue Management System!");
        System.out.println("What is your name?");
        String name = scanner.nextLine();
        User user = new User(name);
        if (!userService.userExists(user)){
            System.out.println("Hi, " + name + "! Welcome aboard.");
            userService.addUser(user);
            return user;
        } else {
            System.out.println("Welcome back, " + name.toLowerCase() + "!");
            return userService.retrieveUser(user);
        }
    }

    /**
     * Validates the input from the user during the menu
     * @param input
     * @return
     */

    private boolean isValidInput(String input){
        input = input.replaceAll("[^0-9]", "");
        return !input.isEmpty() && !input.isBlank() && input.matches("\\d");
    }


}
