# Build a Library Management System

## To run the program...
1. Enter your name
2. Select an option from the menu
   - 1 to add a book
   - 2 to view available books
   - 3 to search for a book
   - 4 to borrow a book
   - 5 to return a book
   - 6 to exit
3. Additional hidden options at runtime (Feature for admins)
   - If a book exists, you can choose to add a copy (enter 8), or...
   - Press 7 to add a new title
4. When exiting the program, the new library details will be saved to library.txt and libraryUsers.txt

## Key features
- Add, remove, return or borrow books from a system
- Unit tests to cover the core functionality and some edge cases
- Save library state to persistence file
- Error handling for specific use cases

### Bonus features added
- Add more than one copy of an item to the library
- Exception handling for returning and borrowing logic
- Added author to validate books more reliably - books can have the same title!
- Made book extend an abstract class "CatalogueItem" - the library may wish to expand into magazines, dvd's, journals in the future...
- User integration - users can save books to a file to keep records more consistent for returning / borrowing logic
- User validation for returning supersedes catalogue logic - will fail if a user does not have a book to return
- User validation so that a returning user can add / return books upon re-initialising the program