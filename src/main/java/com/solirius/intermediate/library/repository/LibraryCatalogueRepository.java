package com.solirius.intermediate.library.repository;

import java.io.IOException;

public interface LibraryCatalogueRepository {
    void saveLibraryState(String filePath) throws IOException;
}
