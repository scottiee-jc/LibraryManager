package com.solirius.intermediate.library;

import com.solirius.intermediate.library.exceptions.AlreadyBorrowedException;
import com.solirius.intermediate.library.model.*;
import com.solirius.intermediate.library.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private Library library;
    @Mock
    private UserCatalogue users;
    @Mock
    private List<User> userList;
    @Mock
    private UserService userService;

    @BeforeEach
    void setup() {
        userService = new UserService(library);
    }

    @Test
    @DisplayName("Add user adds a user to the library")
    void addUserSuccess() {
        User user = new User("Scott");
        when(library.getUsers()).thenReturn(users);
        when(users.getLibraryUsers()).thenReturn(userList);
        userService.addUser(user);

        verify(userList).add(user);
    }

    @Test
    @DisplayName("Add user should throw exception when user is null")
    void addUserThrowsExceptionForNullUser() {
        assertThrows(IllegalArgumentException.class, () -> userService.addUser(null));
    }

    @Test
    @DisplayName("Add user returns existing user")
    void userExists() {
        User user = new User("AliceInWonderland");
        when(library.getUsers()).thenReturn(users);
        when(users.getLibraryUsers()).thenReturn(userList);
        when(userList.contains(user)).thenReturn(true);

        assertTrue(userService.userExists(user));
    }

    @Test
    @DisplayName("Add user does not return existing user")
    void userExistsReturnFalse() {
        User user = new User("BobVance");
        when(library.getUsers()).thenReturn(users);
        when(users.getLibraryUsers()).thenReturn(userList);
        when(userList.contains(user)).thenReturn(false);

        assertFalse(userService.userExists(user));
    }

    @Test
    @DisplayName("Retrieve user returns user as expected")
    void retrieveUserReturnsUser() {
        User target = new User("JaneDoe");
        List<User> usersList = new ArrayList<>();
        usersList.add(target);
        when(library.getUsers()).thenReturn(users);
        when(users.getLibraryUsers()).thenReturn(usersList);

        User result = userService.retrieveUser(target);

        assertEquals(target, result);
    }

    @Test
    @DisplayName("Retrieve user should throw exception when user is null")
    void retrieveUserThrowsExceptionForNullUser() {
        assertThrows(IllegalArgumentException.class, () -> userService.retrieveUser(null));
    }

    @Test
    @DisplayName("Retrieve user throws exception when a user doesn't exist")
    void retrieveUserThrowsException() {
        when(library.getUsers()).thenReturn(users);
        when(users.getLibraryUsers()).thenReturn(new ArrayList<>());

        assertThrows(NoSuchElementException.class,
                () -> userService.retrieveUser(new User("Noone")));
    }

    @Test
    @DisplayName("Adding an item to a user reserved list successful when a copy is available")
    void addItemSuccessWhenAvailable() throws Exception {
        User user = mock(User.class);
        Book book = new Book("Title", 1, 1, "Author");

        when(user.isReservedBook(book)).thenReturn(false);
        when(user.getReservedItems()).thenReturn(new ArrayList<>());

        userService.addItem(user, book);

        verify(user).getReservedItems();
        verify(user).isReservedBook(book);
    }

    @Test
    @DisplayName("Add item should throw exception when book is null")
    void addItemThrowsExceptionForNullBook() {
        User user = mock(User.class);

        assertThrows(IllegalArgumentException.class, () -> userService.addItem(user, null));
    }

    @Test
    @DisplayName("Adding an item to a user reserved list unsuccessful when no copies are available")
    void addItemThrowsExceptionWhenNoCopiesAvailable() {
        User user = mock(User.class);
        Book book = new Book("Title", 1, 1, "Author");

        when(user.isReservedBook(book)).thenReturn(true);

        assertThrows(AlreadyBorrowedException.class,
                () -> userService.addItem(user, book));
    }

    @Test
    @DisplayName("Checks that saving state writes users to file")
    void saveState_writesUsersToFile() throws IOException {
        User u1 = new User("A", new ArrayList<>());
        User u2 = new User("B", new ArrayList<>());
        u1.getReservedItems().add(new Book("Book", 1, 1, "Author"));

        List<User> usersList = new ArrayList<>();
        usersList.add(u1);
        usersList.add(u2);

        when(library.getUsers()).thenReturn(users);
        when(users.getLibraryUsers()).thenReturn(usersList);

        userService.saveState();

        Path path = Path.of("libraryUsers.txt");
        assertTrue(Files.exists(path));

        String content = Files.readString(path);
        assertTrue(content.contains(u1.toString()));
        assertTrue(content.contains(u2.toString()));

        // Cleanup the test file
        Files.deleteIfExists(path);
    }

    @Test
    @DisplayName("Save state should create an empty file when user list is empty")
    void saveStateCreatesEmptyFileForEmptyUserList() throws IOException {
        when(library.getUsers()).thenReturn(users);
        when(users.getLibraryUsers()).thenReturn(new ArrayList<>());

        userService.saveState();

        Path path = Path.of("libraryUsers.txt");
        assertTrue(Files.exists(path));

        String content = Files.readString(path);
        assertTrue(content.isEmpty());

        // Cleanup the test file
        Files.deleteIfExists(path);
    }

    @Test
    @DisplayName("Save state should handle special characters in user data")
    void saveStateHandlesSpecialCharacters() throws IOException {
        User user = new User("User@123", new ArrayList<>());
        user.getReservedItems().add(new Book("Book#1", 1, 1, "Author&Co"));

        List<User> usersList = new ArrayList<>();
        usersList.add(user);

        when(library.getUsers()).thenReturn(users);
        when(users.getLibraryUsers()).thenReturn(usersList);

        userService.saveState();

        Path path = Path.of("libraryUsers.txt");
        assertTrue(Files.exists(path));

        String content = Files.readString(path);
        assertTrue(content.contains("User@123"));
        assertTrue(content.contains("Book#1"));
        assertTrue(content.contains("Author&Co"));

        // Cleanup
        Files.deleteIfExists(path);
    }
}