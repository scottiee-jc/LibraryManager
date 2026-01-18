package com.solirius.intermediate.library.repository;

import com.solirius.intermediate.library.exceptions.AlreadyBorrowedException;
import com.solirius.intermediate.library.model.Book;
import com.solirius.intermediate.library.model.User;
import com.solirius.intermediate.library.model.CatalogueItem;

import java.util.List;

public interface UserItemsRepository {
    void removeItem(User user, Book book);
    void addItem(User user, Book book) throws AlreadyBorrowedException;
    void saveState();
}
