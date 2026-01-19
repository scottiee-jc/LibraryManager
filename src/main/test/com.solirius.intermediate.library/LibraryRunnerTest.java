package com.solirius.intermediate.library;

import com.solirius.intermediate.library.model.User;
import com.solirius.intermediate.library.service.LibraryServiceImplementation;
import com.solirius.intermediate.library.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * In this test class, we focus on testing the private methods of LibraryRunner utilising reflection to access private methods
 */
@ExtendWith(MockitoExtension.class)
class LibraryRunnerTest {

    @InjectMocks
    private LibraryRunner runner;
    @Mock
    private LibraryServiceImplementation mockService;
    @Mock
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Test user management function adds a new user")
    void testUserManagementSuccess() throws Exception {
        User newUser = new User("NewUser");

        Scanner scanner = new Scanner("NewUser\n");
        // Using java reflection api to access private methods
        Method method = LibraryRunner.class.getDeclaredMethod("userManagementFunction", Scanner.class);
        method.setAccessible(true);

        User result = (User) method.invoke(runner, scanner);

        assertEquals(newUser, result);
    }

    @Test
    @DisplayName("Test user management function retrieves an existing user")
    void testUserManagementFunctionRetrievesExistingUser() throws Exception {
        User existingUser = new User("ExistingUser");

        Scanner scanner = new Scanner("ExistingUser\n");
        Method method = LibraryRunner.class.getDeclaredMethod("userManagementFunction", Scanner.class);
        method.setAccessible(true);

        User result = (User) method.invoke(runner, scanner);
        assertEquals(existingUser, result);
    }

    @Test
    @DisplayName("Test isValidInput returns true for valid input")
    void testIsValidInputValid() throws Exception {
        Method method = LibraryRunner.class.getDeclaredMethod("isValidInput", String.class);
        method.setAccessible(true);

        assertTrue((boolean) method.invoke(runner, "1"));
        assertTrue((boolean) method.invoke(runner, "2"));
        assertTrue((boolean) method.invoke(runner, "3"));
    }

    @Test
    @DisplayName("Test isValidInput returns false for invalid input")
    void testIsValidInputInvalid() throws Exception {
        Method method = LibraryRunner.class.getDeclaredMethod("isValidInput", String.class);
        method.setAccessible(true);

        assertFalse((boolean) method.invoke(runner, ""));
        assertFalse((boolean) method.invoke(runner, "abc"));
        assertFalse((boolean) method.invoke(runner, "12"));
        assertFalse((boolean) method.invoke(runner, " "));
    }

}