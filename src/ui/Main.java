package ui;

import data.SampleDataLoader;
import data.StorePersistence;
import domain.Store;
import java.io.IOException;

/**
 * Entry point and main menu coordinator for the Movie Rental System console application.
 */
public class Main {
    private static final String DEFAULT_STORE_NAME = "Movie Rental System";

    /**
     * Starts the console application.
     */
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
            printMainMenu();
            int option = input.readInt("Select an option: ", 0, 8);
            switch (option) {
                case 1:
                    catalogMenu.showMoviesMenu(store);
                    break;
                case 2:
                    catalogMenu.showCategoriesMenu(store);
                    break;
                case 3:
                    peopleMenu.showCustomersMenu(store);
                    break;
                case 4:
                    peopleMenu.showEmployeesMenu(store);
                    break;
                case 5:
                    rentalMenu.showRentalsMenu(store);
                    break;
                case 6:
                    reportAndDataMenu.showReportsMenu(store);
                    break;
                case 7:
                    store = reportAndDataMenu.showDataMenu(store);
                    break;
                case 8:
                    saveOnExit(store);
                    running = false;
                    break;
                case 0:
                    System.out.println("Exiting without saving. Goodbye!");
                    running = false;
                    break;
                default:
                    break;
            }
        }
        input.close();
    }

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

    private static void printMainMenu() {
        System.out.println("\n============== MAIN MENU ===============");
        System.out.println("1. Movies");
        System.out.println("2. Categories");
        System.out.println("3. Customers");
        System.out.println("4. Employees");
        System.out.println("5. Rentals");
        System.out.println("6. Reports & Decision Support");
        System.out.println("7. Data");
        System.out.println("8. Save and Exit");
        System.out.println("0. Exit without Saving");
        System.out.println("========================================");
    }

    private static void saveOnExit(Store store) {
        try {
            StorePersistence.save(store, StorePersistence.DEFAULT_PATH);
            System.out.println("Store saved to " + StorePersistence.DEFAULT_PATH + ". Goodbye!");
        } catch (IOException exception) {
            System.out.println("Error saving store: " + exception.getMessage());
        }
    }
}
