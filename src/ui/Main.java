package ui;

import data.SampleDataLoader;
import data.StorePersistence;
import domain.Store;
import java.io.IOException;

/** Application entry point coordinating console navigation, startup loading, and shutdown saving. */
public class Main {
    private static final String DEFAULT_STORE_NAME = "Movie Rental System";

    /** Launches the Movie Rental System console interface. */
    public static void main(String[] args) {
        InputReader input = new InputReader();
        CatalogMenu catalogMenu = new CatalogMenu(input);
        PeopleMenu peopleMenu = new PeopleMenu(input);
        RentalMenu rentalMenu = new RentalMenu(input);
        ReportAndDataMenu reportAndDataMenu = new ReportAndDataMenu(input);

        System.out.println("========================================");
        System.out.println("          MOVIE RENTAL SYSTEM           ");
        System.out.println("========================================");

        Store store = initializeStore(input);
        boolean running = true;

        while (running) {
            System.out.println("""

                    ============== MAIN MENU ===============
                    1. Movies
                    2. Categories
                    3. Customers
                    4. Employees
                    5. Rentals
                    6. Reports & Decision Support
                    7. Data
                    8. Save and Exit
                    0. Exit without Saving
                    ========================================""");
            int option = input.readInt("Select an option: ", 0, 8);
            switch (option) {
                case 1 -> catalogMenu.showMoviesMenu(store);
                case 2 -> catalogMenu.showCategoriesMenu(store);
                case 3 -> peopleMenu.showCustomersMenu(store);
                case 4 -> peopleMenu.showEmployeesMenu(store);
                case 5 -> rentalMenu.showRentalsMenu(store);
                case 6 -> reportAndDataMenu.showReportsMenu(store);
                case 7 -> store = reportAndDataMenu.showDataMenu(store);
                case 8 -> {
                    saveOnExit(store);
                    running = false;
                }
                case 0 -> {
                    System.out.println("Exiting without saving. Goodbye!");
                    running = false;
                }
                default -> { }
            }
        }
        input.close();
    }

    /** Loads the serialized store if present, or offers to initialize sample data. */
    private static Store initializeStore(InputReader input) {
        try {
            Store loaded = StorePersistence.load(StorePersistence.DEFAULT_PATH);
            if (loaded != null) {
                System.out.println("Loaded saved store from " + StorePersistence.DEFAULT_PATH);
                return loaded;
            }
        } catch (IOException | ClassNotFoundException exception) {
            System.out.println("Could not load saved store: " + exception.getMessage());
        }

        Store store = new Store(DEFAULT_STORE_NAME);
        System.out.println("No saved store found. Starting with an empty store.");
        if (input.readYesNo("Load sample data?")) {
            SampleDataLoader.load(store);
            System.out.println("Sample data loaded.");
        }
        return store;
    }

    /** Serializes the store state to disk before application exit. */
    private static void saveOnExit(Store store) {
        try {
            StorePersistence.save(store, StorePersistence.DEFAULT_PATH);
            System.out.println("Store saved to " + StorePersistence.DEFAULT_PATH + ". Goodbye!");
        } catch (IOException exception) {
            System.out.println("Error saving store: " + exception.getMessage());
        }
    }
}
