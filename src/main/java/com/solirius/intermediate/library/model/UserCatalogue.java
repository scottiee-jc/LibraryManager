package com.solirius.intermediate.library.model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UserCatalogue {

    private final List<User> libraryUsers;

    public UserCatalogue(String filePath) {
        libraryUsers = new ArrayList<>();
        if (filePath != null) {
            try (BufferedReader reader = new BufferedReader(
                    new FileReader(filePath))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(":");
                    String name = parts[0];
                    User user = new User(name);
                    if (parts.length == 1){
                        libraryUsers.add(user);
                    } else {
                        String catalogueItems = parts[1];
                        if (!catalogueItems.isBlank()){
                            String[] items = catalogueItems.split(",");
                            for (String s : items) {
                                s = s.replace("{", "").replace("}","");
                                String[] itemParts = s.split(";");
                                if (itemParts.length == 4){
                                    String title = itemParts[0];
                                    String author = itemParts[1];
                                    int numOfCopies = Integer.parseInt(itemParts[2]);
                                    user.getReservedItems().add(new Book(title, numOfCopies, true, author));
                                } // can implement logic for other catalogue items in future
                            }
                            libraryUsers.add(user);
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Could not load library user records. Starting fresh.");
            }
        }
    }

    public List<User> getLibraryUsers() {
        return libraryUsers;
    }

    public void updateUserRecord(User user){
        if (libraryUsers.contains(user)){
            libraryUsers.set(libraryUsers.indexOf(user), user);
        }
    }
}
