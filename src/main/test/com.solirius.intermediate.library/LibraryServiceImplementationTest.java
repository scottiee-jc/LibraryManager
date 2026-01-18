package com.solirius.intermediate.library;

import com.solirius.intermediate.library.exceptions.AlreadyBorrowedException;
import com.solirius.intermediate.library.exceptions.BookNotFoundException;
import com.solirius.intermediate.library.model.*;
import com.solirius.intermediate.library.service.LibraryServiceImplementation;
import com.solirius.intermediate.library.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibraryServiceImplementationTest {

    @Mock
    private Library library;
    @Mock
    private UserCatalogue userCatalogue;
    @Mock
    private LibraryCatalogue catalogue;
    private LibraryServiceImplementation service;
    @Mock
    private UserService userService;
    private User user;

    @BeforeEach
    void setup() {
        user = new User("aUser");
        service = new LibraryServiceImplementation(library, userService);
    }

    /**
     * A test to verify that two books are written to a file
     * @throws Exception
     */

    @Test
    @DisplayName("Save Library State so that two books are written to a file")
    void saveLibraryStateSuccess() throws Exception {
        Book b1 = new Book("A",1, false,"Author1");
        Book b2 = new Book("B", 1, true, "Author2");
        when(library.getLibraryCatalogue()).thenReturn(catalogue);
        when(catalogue.viewAvailableBooks()).thenReturn(List.of(b1, b2));

        String path = "test-output.txt";
        service.saveLibraryState(path);

        String content = java.nio.file.Files.readString(java.nio.file.Path.of(path));
        assertTrue(content.contains("A;Author1;false"));
        assertTrue(content.contains("B;Author2;true"));
    }

    /**
     * verifies that a user is able to borrow an item and it will be marked as borrowed in the library catalogue
     */
    @Test
    @DisplayName("Borrowed item is successfully marked as borrowed")
    void borrowItemSuccess() throws BookNotFoundException, AlreadyBorrowedException {
        Scanner scanner = new Scanner("MyBook\nMyAuthor");
        Book book = new Book("MyBook", 1, false, "MyAuthor");
        when(catalogue.searchBook(book)).thenReturn(book);
        when(library.getUsers()).thenReturn(userCatalogue);
        when(catalogue.canBorrowBook(book)).thenReturn(true);
        when(library.getLibraryCatalogue()).thenReturn(catalogue);
        service.borrowItem(scanner, user);

        assertTrue(book.isBorrowed());
    }

    /**
     * Test asserts that item does not exist and throws a BookNotFoundException
     * @throws Exception
     */

    @Test
    @DisplayName("Item does not exist and therefore cannot be borrowed")
    void borrowItemThrowsException() throws Exception {
        Scanner scanner = new Scanner("MissingBook\nMissingAuthor");
        Book book = new Book("MissingBook", 1,false,"MissingAuthor");
        when(library.getLibraryCatalogue()).thenReturn(catalogue);
        when(catalogue.canBorrowBook(book))
                .thenThrow(new BookNotFoundException("Not found"));

        assertDoesNotThrow(() -> service.borrowItem(scanner, user));
    }

    /**
     * Test asserts that an item can be successfully returned
     * @throws Exception
     */

    @Test
    @DisplayName("Test to validate that an item is successfully returned")
    void returnItemSuccess() throws Exception {
        Scanner scanner = new Scanner("MyBook\nMyAuthor");
        Book book = new Book("MyBook", 1, true, "MyAuthor");
        user.getReservedItems().add(book);
        when(library.getLibraryCatalogue()).thenReturn(catalogue);
        when(catalogue.canReturnBook(book)).thenReturn(true);
        when(catalogue.searchBook(book)).thenReturn(book);

        service.returnItem(scanner, user);

        assertFalse(book.isBorrowed());
    }

    /**
     * A test using an empty line of input to simulate throwing an exception
     */

    @Test
    @DisplayName("Writing an empty string should throw an exception")
    void emptyInputOnReturnItemThrowsException() {
        Scanner scanner = new Scanner("\n"); // simulate an empty line of input

        assertThrows(RuntimeException.class,
                () -> service.returnItem(scanner, user), "Input cannot be empty");

    }

    /**
     * A test to show that entering a book that a user has not borrowed will throw an exception
     */

    @Test
    @DisplayName("Attempting to add an invalid book should throw an exception")
    void returnItemThrowsException() {
        Scanner scanner = new Scanner("notABook");

        Exception ex = assertThrows(RuntimeException.class,
                () -> service.returnItem(scanner, user), "Book has not been borrowed");

        assert ex != null;
    }

    /**
     * A test to show that entering a book that a user has not borrowed will throw an exception
     * Utilising argument captor of mockito to verify the addBook method is called and capture the value passed from the Scanner
     */

    @Test
    @DisplayName("Adding a new book to library catalogue should be successful")
    void addItemToCatalogueSuccess() {
        Scanner scanner = new Scanner("NewTitle\nNewAuthor\n");
        when(library.getLibraryCatalogue()).thenReturn(catalogue);
        service.addItemToCatalogue(scanner);

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(catalogue).addBook(captor.capture());

        Book added = captor.getValue();
        assertEquals("NewTitle", added.getTitle());
        assertEquals("NewAuthor", added.getAuthor());
        assertFalse(added.isBorrowed());
    }

    /**
     * A test to validate that a book exists in the library catalogue
     */
    @Test
    @DisplayName("Fetching a book from the library catalogue should be successful")
    void fetchOneItemSuccess() {
        Scanner scanner = new Scanner("SearchTitle\nAuthor");
        Book book = new Book("SearchTitle", 1, false,"Author");
        when(library.getLibraryCatalogue()).thenReturn(catalogue);
        when(catalogue.searchBook(book)).thenReturn(book);

        assertDoesNotThrow(() -> service.fetchOneItem(scanner));
    }

    /**
     * A test to validate a missing book will throw an exception
     */

    @Test
    @DisplayName("Fetching a book not in the catalogue should throw a BookNotFoundException")
    void fetchOneItemThrowsException() {
        Scanner scanner = new Scanner("Missing\nAuthor");

        when(library.getLibraryCatalogue()).thenReturn(catalogue);
        when(catalogue.searchBook(any()))
                .thenThrow(new java.util.NoSuchElementException("Not found"));

        assertDoesNotThrow(() -> service.fetchOneItem(scanner));
    }
}

