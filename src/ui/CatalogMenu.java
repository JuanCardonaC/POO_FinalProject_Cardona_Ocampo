package ui;

import domain.Category;
import domain.Movie;
import domain.MovieCopy;
import domain.NewReleaseMovie;
import domain.RegularMovie;
import domain.Store;
import java.util.List;

/**
 * Console menus for managing movies, physical copies, and categories.
 */
public class CatalogMenu {
    private static final int MAX_YEAR = 2100;
    private static final int MAX_DURATION = 1000;
    private static final int MAX_INITIAL_COPIES = 100;

    private final InputReader input;

    /**
     * Creates the catalog menu using the shared input reader.
     */
    public CatalogMenu(InputReader input) {
        this.input = input;
    }

    /**
     * Displays and handles the Movies management submenu.
     */
    public void showMoviesMenu(Store store) {
        while (true) {
            System.out.println("\n--- Movies & Copies Menu ---");
            System.out.println("1. Register movie             7. View details & copies");
            System.out.println("2. List all movies            8. Change movie category");
            System.out.println("3. Filter available movies    9. Add physical copy");
            System.out.println("4. Filter movies by category  10. Update or delete copy");
            System.out.println("5. Search movies by title     11. Deactivate or delete movie");
            System.out.println("6. Find copy by exact code    0. Back");

            int option = input.readInt("Option: ", 0, 11);
            if (option == 0) {
                return;
            }
            try {
                handleMovieOption(store, option);
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    /**
     * Displays and handles the Categories management submenu.
     */
    public void showCategoriesMenu(Store store) {
        while (true) {
            System.out.println("\n--- Categories Menu ---");
            System.out.println("1. Add category");
            System.out.println("2. List categories");
            System.out.println("3. Edit category");
            System.out.println("4. Remove category");
            System.out.println("0. Back");

            int option = input.readInt("Option: ", 0, 4);
            if (option == 0) {
                return;
            }
            try {
                handleCategoryOption(store, option);
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void handleMovieOption(Store store, int option) {
        switch (option) {
            case 1:
                registerMovie(store);
                break;
            case 2:
                printMoviesTable(store.getMovies());
                break;
            case 3:
                printMoviesTable(store.getAvailableMovies());
                break;
            case 4:
                filterMoviesByCategory(store);
                break;
            case 5:
                printMoviesTable(store.searchMoviesByTitle(input.readNonEmpty("Title text to search: ")));
                break;
            case 6:
                findCopyByExactCode(store);
                break;
            case 7:
                viewMovieDetails(store);
                break;
            case 8:
                changeMovieCategory(store);
                break;
            case 9:
                addCopyToMovie(store);
                break;
            case 10:
                manageCopy(store);
                break;
            case 11:
                deactivateOrDeleteMovie(store);
                break;
            default:
                break;
        }
    }

    private void handleCategoryOption(Store store, int option) {
        switch (option) {
            case 1:
                String id = input.readNonEmpty("Category ID: ");
                String name = input.readNonEmpty("Name: ");
                String description = input.readOptional("Description: ");
                store.addCategory(new Category(id, name, description));
                System.out.println("Category added.");
                break;
            case 2:
                printCategoriesTable(store.getCategories());
                break;
            case 3:
                editCategory(store);
                break;
            case 4:
                store.removeCategory(input.readNonEmpty("Category ID to remove: "));
                System.out.println("Category removed.");
                break;
            default:
                break;
        }
    }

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
        Category category = store.findCategoryById(input.readNonEmpty("Category ID: "));
        if (category == null) {
            System.out.println("Category not found.");
            return;
        }

        Movie movie = (typeOption == 1)
                ? new NewReleaseMovie(id, title, releaseYear, duration, category)
                : new RegularMovie(id, title, releaseYear, duration, category);
        store.registerMovie(movie);

        int initialCopies = input.readInt("Initial copies (0-100): ", 0, MAX_INITIAL_COPIES);
        for (int copyNumber = 1; copyNumber <= initialCopies; copyNumber++) {
            movie.addCopy(movie.getId() + "-C" + copyNumber);
        }
        System.out.println("Movie registered with " + initialCopies + " copy/copies.");
    }

    private void filterMoviesByCategory(Store store) {
        if (store.getCategories().isEmpty()) {
            System.out.println("No categories registered.");
            return;
        }
        printCategoriesTable(store.getCategories());
        Category category = store.findCategoryById(input.readNonEmpty("Category ID to filter: "));
        if (category == null) {
            System.out.println("Category not found.");
            return;
        }
        printMoviesTable(store.getMoviesByCategory(category));
    }

    private void findCopyByExactCode(Store store) {
        String code = input.readNonEmpty("Exact copy code (example MOV-01-C1): ");
        MovieCopy copy = store.findCopyByCode(code);
        if (copy == null) {
            System.out.println("No copy found with code: " + code);
            return;
        }
        Movie movie = copy.getMovie();
        System.out.println("Copy found:");
        System.out.println("  Code: " + copy.getCode() + " | Status: " + copy.getStatus());
        System.out.println("  Movie: " + movie.getId() + " - " + movie.getTitle()
                + " [" + movie.getTypeName() + "] | Category: " + movie.getCategory().getName()
                + " | Movie active: " + movie.isActive());
    }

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

    private void changeMovieCategory(Store store) {
        Movie movie = findMovieOrNotify(store);
        if (movie == null) {
            return;
        }
        printCategoriesTable(store.getCategories());
        Category category = store.findCategoryById(input.readNonEmpty("New category ID: "));
        if (category == null) {
            System.out.println("Category not found.");
            return;
        }
        movie.setCategory(category);
        System.out.println("Movie category updated to " + category.getName() + ".");
    }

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

    private void manageCopy(Store store) {
        String code = input.readNonEmpty("Copy code: ");
        MovieCopy copy = store.findCopyByCode(code);
        if (copy == null) {
            System.out.println("No copy found with code: " + code);
            return;
        }
        System.out.println("Copy: " + copy);
        System.out.println("1. Mark as DAMAGED | 2. Retire | 3. Delete (only if never rented)");
        int action = input.readInt("Select action (1-3): ", 1, 3);
        if (action == 1) {
            copy.markAsDamaged();
            System.out.println("Copy marked as DAMAGED.");
        } else if (action == 2) {
            copy.retire();
            System.out.println("Copy marked as RETIRED.");
        } else {
            store.removeCopy(copy.getCode());
            System.out.println("Copy deleted.");
        }
    }

    private void deactivateOrDeleteMovie(Store store) {
        String id = input.readNonEmpty("Movie ID: ");
        System.out.println("1. Deactivate movie (keeps history) | 2. Delete movie (only if no rentals)");
        int action = input.readInt("Select action (1-2): ", 1, 2);
        if (action == 1) {
            store.deactivateMovie(id);
            System.out.println("Movie deactivated.");
        } else {
            store.removeMovie(id);
            System.out.println("Movie deleted.");
        }
    }

    private void editCategory(Store store) {
        Category category = store.findCategoryById(input.readNonEmpty("Category ID to edit: "));
        if (category == null) {
            System.out.println("Category not found.");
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

    private Movie findMovieOrNotify(Store store) {
        Movie movie = store.findMovieById(input.readNonEmpty("Movie ID: "));
        if (movie == null) {
            System.out.println("Movie not found.");
        }
        return movie;
    }

    /**
     * Prints a formatted table of movies showing polymorphic type names.
     */
    public void printMoviesTable(List<Movie> movies) {
        if (movies.isEmpty()) {
            System.out.println("No movies found.");
            return;
        }
        System.out.printf("%-8s %-24s %-12s %-12s %-6s %-8s %-7s%n",
                "ID", "Title", "Type", "Category", "Year", "Copies", "Status");
        System.out.println("---------------------------------------------------------------------------------");
        for (Movie movie : movies) {
            String copiesText = movie.getAvailableCopies().size() + "/" + movie.getCopies().size();
            String statusText = movie.isActive() ? "Active" : "Inactive";
            System.out.printf("%-8s %-24s %-12s %-12s %-6d %-8s %-7s%n",
                    movie.getId(),
                    input.truncate(movie.getTitle(), 24),
                    movie.getTypeName(),
                    input.truncate(movie.getCategory().getName(), 12),
                    movie.getReleaseYear(),
                    copiesText,
                    statusText);
        }
    }

    private void printCategoriesTable(List<Category> categories) {
        if (categories.isEmpty()) {
            System.out.println("No categories registered.");
            return;
        }
        System.out.printf("%-10s %-16s %-40s%n", "ID", "Name", "Description");
        System.out.println("--------------------------------------------------------------------");
        for (Category category : categories) {
            System.out.printf("%-10s %-16s %-40s%n",
                    category.getId(),
                    input.truncate(category.getName(), 16),
                    input.truncate(category.getDescription(), 40));
        }
    }
}
