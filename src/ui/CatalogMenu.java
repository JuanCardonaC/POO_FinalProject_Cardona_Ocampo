package ui;

import domain.Category;
import domain.Movie;
import domain.MovieCopy;
import domain.NewReleaseMovie;
import domain.RegularMovie;
import domain.Store;
import java.util.List;

/** Console menu handling movies, physical copies, and category management. */
public class CatalogMenu {
    private static final int MAX_YEAR = 2100;
    private static final int MAX_DURATION = 1000;
    private static final int MAX_INITIAL_COPIES = 100;

    private final InputReader input;

    /** Creates the catalog menu controller backed by the given input reader. */
    public CatalogMenu(InputReader input) {
        this.input = input;
    }

    /** Displays and dispatches the movies and physical copies management submenu. */
    public void showMoviesMenu(Store store) {
        String menuText = """

                --- Movies & Copies Menu ---
                1. Register movie             7. View details & copies
                2. List all movies            8. Change movie category
                3. Filter available movies    9. Add physical copy
                4. Filter movies by category  10. Update or delete copy
                5. Search movies by title     11. Deactivate or delete movie
                6. Find copy by exact code    0. Back""";
        input.runMenuLoop(menuText, 11, option -> handleMovieOption(store, option));
    }

    /** Displays and dispatches the movie categories management submenu. */
    public void showCategoriesMenu(Store store) {
        String menuText = """

                --- Categories Menu ---
                1. Add category
                2. List categories
                3. Edit category
                4. Remove category
                0. Back""";
        input.runMenuLoop(menuText, 4, option -> handleCategoryOption(store, option));
    }

    /** Routes a selected movie menu option to its handler. */
    private void handleMovieOption(Store store, int option) {
        switch (option) {
            case 1 -> registerMovie(store);
            case 2 -> printMoviesTable(store.getMovies());
            case 3 -> printMoviesTable(store.getAvailableMovies());
            case 4 -> filterMoviesByCategory(store);
            case 5 -> printMoviesTable(store.searchMoviesByTitle(input.readNonEmpty("Title text to search: ")));
            case 6 -> findCopyByExactCode(store);
            case 7 -> viewMovieDetails(store);
            case 8 -> changeMovieCategory(store);
            case 9 -> addCopyToMovie(store);
            case 10 -> manageCopy(store);
            case 11 -> deactivateOrDeleteMovie(store);
            default -> { }
        }
    }

    /** Routes a selected category menu option to its handler. */
    private void handleCategoryOption(Store store, int option) {
        switch (option) {
            case 1 -> {
                String id = input.readNonEmpty("Category ID: ");
                String name = input.readNonEmpty("Name: ");
                String description = input.readOptional("Description: ");
                store.addCategory(new Category(id, name, description));
                System.out.println("Category added.");
            }
            case 2 -> printCategoriesTable(store.getCategories());
            case 3 -> editCategory(store);
            case 4 -> {
                store.removeCategory(input.readNonEmpty("Category ID to remove: "));
                System.out.println("Category removed.");
            }
            default -> { }
        }
    }

    /** Prompts for movie metadata, category, pricing type, and initial physical copies. */
    private void registerMovie(Store store) {
        if (store.getCategories().isEmpty()) {
            System.out.println("Register at least one category before adding movies.");
            return;
        }
        String id = input.readNonEmpty("Movie ID: ");
        String title = input.readNonEmpty("Title: ");
        int releaseYear = input.readInt("Release year: ", 1888, MAX_YEAR);
        int duration = input.readInt("Duration (minutes): ", 1, MAX_DURATION);

        System.out.println("Movie type: 1. New Release | 2. Regular");
        int typeOption = input.readInt("Select type (1-2): ", 1, 2);

        printCategoriesTable(store.getCategories());
        Category category = input.requireFound(
                store.findCategoryById(input.readNonEmpty("Category ID: ")), "Category not found.");
        if (category == null) {
            return;
        }

        Movie movie = (typeOption == 1)
                ? new NewReleaseMovie(id, title, releaseYear, duration, category)
                : new RegularMovie(id, title, releaseYear, duration, category);
        store.registerMovie(movie);

        int initialCopies = input.readInt("Initial copies (0-100): ", 0, MAX_INITIAL_COPIES);
        for (int i = 1; i <= initialCopies; i++) {
            movie.addCopy(movie.getId() + "-C" + i);
        }
        System.out.println("Movie registered with " + initialCopies + " copy/copies.");
    }

    /** Filters and prints movies belonging to a chosen category. */
    private void filterMoviesByCategory(Store store) {
        if (store.getCategories().isEmpty()) {
            System.out.println("No categories registered.");
            return;
        }
        printCategoriesTable(store.getCategories());
        Category category = input.requireFound(
                store.findCategoryById(input.readNonEmpty("Category ID to filter: ")), "Category not found.");
        if (category != null) {
            printMoviesTable(store.getMoviesByCategory(category));
        }
    }

    /** Searches for a physical copy across all movies using its exact code. */
    private void findCopyByExactCode(Store store) {
        String code = input.readNonEmpty("Exact copy code (example MOV-01-C1): ");
        MovieCopy copy = input.requireFound(store.findCopyByCode(code), "No copy found with code: " + code);
        if (copy == null) {
            return;
        }
        Movie movie = copy.getMovie();
        System.out.println("Copy found:");
        System.out.println("  Code: " + copy.getCode() + " | Status: " + copy.getStatus());
        System.out.println("  Movie: " + movie.getId() + " - " + movie.getTitle()
                + " [" + movie.getTypeName() + "] | Category: " + movie.getCategory().getName()
                + " | Movie active: " + movie.isActive());
    }

    /** Displays detailed movie attributes and lists every registered physical copy. */
    private void viewMovieDetails(Store store) {
        Movie movie = findMovieOrNotify(store);
        if (movie == null) {
            return;
        }
        System.out.println("ID: " + movie.getId() + " | Title: " + movie.getTitle());
        System.out.println("Type: " + movie.getTypeName() + " | Category: " + movie.getCategory().getName());
        System.out.println("Year: " + movie.getReleaseYear() + " | Duration: " + movie.getDurationMinutes()
                + " min | Active: " + movie.isActive() + " | Max days: " + movie.getMaxRentalDays());
        System.out.println("Copies:");
        if (movie.getCopies().isEmpty()) {
            System.out.println("  (no copies registered)");
            return;
        }
        for (MovieCopy copy : movie.getCopies()) {
            System.out.printf("  %-12s | %s%n", copy.getCode(), copy.getStatus());
        }
    }

    /** Reassigns an existing movie to a different category. */
    private void changeMovieCategory(Store store) {
        Movie movie = findMovieOrNotify(store);
        if (movie == null) {
            return;
        }
        printCategoriesTable(store.getCategories());
        Category category = input.requireFound(
                store.findCategoryById(input.readNonEmpty("New category ID: ")), "Category not found.");
        if (category != null) {
            movie.setCategory(category);
            System.out.println("Movie category updated to " + category.getName() + ".");
        }
    }

    /** Adds a new globally unique physical copy to an existing movie. */
    private void addCopyToMovie(Store store) {
        Movie movie = findMovieOrNotify(store);
        if (movie == null) {
            return;
        }
        String code = input.readNonEmpty("New copy code (example " + movie.getId() + "-C4): ");
        if (store.findCopyByCode(code) != null) {
            System.out.println("Error: Copy code already exists in the store.");
            return;
        }
        MovieCopy copy = movie.addCopy(code);
        System.out.println("Copy added: " + copy.getCode());
    }

    /** Updates a physical copy status (damaged/retired) or deletes it if never rented. */
    private void manageCopy(Store store) {
        String code = input.readNonEmpty("Copy code: ");
        MovieCopy copy = input.requireFound(store.findCopyByCode(code), "No copy found with code: " + code);
        if (copy == null) {
            return;
        }
        System.out.println("Copy: " + copy);
        System.out.println("1. Mark as DAMAGED | 2. Retire | 3. Delete (only if never rented)");
        switch (input.readInt("Select action (1-3): ", 1, 3)) {
            case 1 -> {
                copy.markAsDamaged();
                System.out.println("Copy marked as DAMAGED.");
            }
            case 2 -> {
                copy.retire();
                System.out.println("Copy marked as RETIRED.");
            }
            default -> {
                store.removeCopy(copy.getCode());
                System.out.println("Copy deleted.");
            }
        }
    }

    /** Deactivates a movie with rental history or deletes a movie without rentals. */
    private void deactivateOrDeleteMovie(Store store) {
        String id = input.readNonEmpty("Movie ID: ");
        System.out.println("1. Deactivate movie (keeps history) | 2. Delete movie (only if no rentals)");
        if (input.readInt("Select action (1-2): ", 1, 2) == 1) {
            store.deactivateMovie(id);
            System.out.println("Movie deactivated.");
        } else {
            store.removeMovie(id);
            System.out.println("Movie deleted.");
        }
    }

    /** Edits the name and/or description of an existing category. */
    private void editCategory(Store store) {
        Category category = input.requireFound(
                store.findCategoryById(input.readNonEmpty("Category ID to edit: ")), "Category not found.");
        if (category == null) {
            return;
        }
        System.out.println("Current: " + category.getName() + " | " + category.getDescription());
        String newName = input.readOptional("New name (Enter to keep): ");
        String newDescription = input.readOptional("New description (Enter to keep): ");
        if (!newName.isEmpty()) {
            category.setName(newName);
        }
        if (!newDescription.isEmpty()) {
            category.setDescription(newDescription);
        }
        System.out.println("Category updated.");
    }

    /** Prompts for a movie ID and prints an error message if no movie matches. */
    private Movie findMovieOrNotify(Store store) {
        return input.requireFound(store.findMovieById(input.readNonEmpty("Movie ID: ")), "Movie not found.");
    }

    /** Prints a tabular overview of the supplied movies list. */
    public void printMoviesTable(List<Movie> movies) {
        if (movies.isEmpty()) {
            System.out.println("No movies found.");
            return;
        }
        System.out.printf("%-8s %-24s %-12s %-12s %-6s %-8s %-7s%n",
                "ID", "Title", "Type", "Category", "Year", "Copies", "Status");
        System.out.println("---------------------------------------------------------------------------------");
        for (Movie m : movies) {
            System.out.printf("%-8s %-24s %-12s %-12s %-6d %-8s %-7s%n",
                    m.getId(), input.truncate(m.getTitle(), 24), m.getTypeName(),
                    input.truncate(m.getCategory().getName(), 12), m.getReleaseYear(),
                    m.getAvailableCopies().size() + "/" + m.getCopies().size(),
                    m.isActive() ? "Active" : "Inactive");
        }
    }

    /** Prints a tabular overview of all supplied categories. */
    private void printCategoriesTable(List<Category> categories) {
        if (categories.isEmpty()) {
            System.out.println("No categories registered.");
            return;
        }
        System.out.printf("%-10s %-16s %-40s%n", "ID", "Name", "Description");
        System.out.println("--------------------------------------------------------------------");
        for (Category c : categories) {
            System.out.printf("%-10s %-16s %-40s%n",
                    c.getId(), input.truncate(c.getName(), 16), input.truncate(c.getDescription(), 40));
        }
    }
}
