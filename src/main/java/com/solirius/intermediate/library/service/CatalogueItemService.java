package com.solirius.intermediate.library.service;

import com.solirius.intermediate.library.model.User;
import com.solirius.intermediate.library.exceptions.BookNotFoundException;

import java.util.Scanner;

public interface CatalogueItemService {
    void borrowItem(Scanner scanner, User user);
    void returnItem(Scanner scanner, User user);
    void addItemToCatalogue(Scanner scanner);
    void removeItemFromCatalogue(Scanner scanner); //todo
    void fetchAllItems();
    void fetchOneItem(Scanner scanner) throws BookNotFoundException;
}
