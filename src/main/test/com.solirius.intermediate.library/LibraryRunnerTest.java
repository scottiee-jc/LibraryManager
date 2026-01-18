package com.solirius.intermediate.library;

import com.solirius.intermediate.library.service.LibraryServiceImplementation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

class LibraryRunnerTest {

    private LibraryRunner runner;
    private LibraryServiceImplementation mockService;

    @BeforeEach
    void setUp() throws Exception {
        runner = new LibraryRunner();
        mockService = mock(LibraryServiceImplementation.class);

        Field field = LibraryRunner.class.getDeclaredField("libraryServiceImplementation");
        field.setAccessible(true);
        field.set(runner, mockService);
    }

    @Test
    void exitOption_savesLibraryStateSuccessfully() throws Exception {
        doNothing().when(mockService).saveLibraryState("library.txt");

        Method method = LibraryRunner.class.getDeclaredMethod("exitOption");
        method.setAccessible(true);
        method.invoke(runner);

        verify(mockService, times(1)).saveLibraryState("library.txt");
    }

    @Test
    @DisplayName("Exit Option Test: assert library state method is called")
    void exitOption_handlesIOExceptionGracefully() throws Exception {
        doThrow(new IOException("Simulated failure"))
                .when(mockService)
                .saveLibraryState("library.txt");

        Method method = LibraryRunner.class.getDeclaredMethod("exitOption");
        method.setAccessible(true);
        method.invoke(runner);

        verify(mockService, times(1)).saveLibraryState("library.txt");
    }
}
