package ui;

import data.CsvExporter;
import data.CsvImporter;
import data.SampleDataLoader;
import data.StorePersistence;
import domain.Category;
import domain.Customer;
import domain.Movie;
import domain.Rental;
import domain.Store;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Console menus for reports, decision support recommendations, persistence, and CSV tools.
 */
public class ReportAndDataMenu {
    private static final int MAX_ALERT_DAYS = 30;

    private final InputReader input;

    /**
     * Creates the reports and data menu using the shared input reader.
     */
    public ReportAndDataMenu(InputReader input) {
        this.input = input;
    }

    /**
     * Displays and handles the Reports and Decision Support submenu.
     */
    public void showReportsMenu(Store store) {
        while (true) {
            System.out.println("\n--- Reports & Decision Support ---");
            System.out.println("1. Overdue rentals as of a date");
            System.out.println("2. Due soon & overdue alerts");
            System.out.println("3. Rentals & returns report by period");
            System.out.println("4. Customer rental history");
            System.out.println("5. Total store income");
            System.out.println("6. Movie recommendations for a customer");
            System.out.println("0. Back");

            int option = input.readInt("Option: ", 0, 6);
            if (option == 0) {
                return;
            }
            try {
                switch (option) {
                    case 1:
                        showOverdueReport(store);
                        break;
                    case 2:
                        showDueSoonAlerts(store);
                        break;
                    case 3:
                        showPeriodReport(store);
                        break;
                    case 4:
                        showCustomerHistory(store);
                        break;
                    case 5:
                        System.out.printf("Total store income: %.0f COP%n", store.calculateTotalIncome());
                        break;
                    case 6:
                        showRecommendations(store);
                        break;
                    default:
                        break;
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    /**
     * Displays and handles the Data persistence, CSV, and sample data submenu.
     * Returns the active Store instance in case a load or reset replaces it.
     */
    public Store showDataMenu(Store store) {
        while (true) {
            System.out.println("\n--- Data Menu ---");
            System.out.println("1. Save store");
            System.out.println("2. Load store");
            System.out.println("3. Export CSV files");
            System.out.println("4. Import movies from CSV");
            System.out.println("5. Load sample data");
            System.out.println("0. Back");

            int option = input.readInt("Option: ", 0, 5);
            if (option == 0) {
                return store;
            }
            switch (option) {
                case 1:
                    saveStore(store);
                    break;
                case 2:
                    store = loadStore(store);
                    break;
                case 3:
                    exportCsvMenu(store);
                    break;
                case 4:
                    importMoviesCsv(store);
                    break;
                case 5:
                    store = loadSampleData(store);
                    break;
                default:
                    break;
            }
        }
    }

    private void showOverdueReport(Store store) {
        LocalDate referenceDate = input.readDateOrToday("Reference date (yyyy-MM-dd, Enter for today): ");
        List<Rental> overdueRentals = store.getOverdueRentals(referenceDate);
        if (overdueRentals.isEmpty()) {
            System.out.println("No overdue rentals as of " + referenceDate + ".");
            return;
        }
        System.out.printf("%-8s %-20s %-11s %-9s %-15s%n",
                "Rental", "Customer", "Due Date", "Days Late", "Est. Late Fee");
        System.out.println("-------------------------------------------------------------------");
        for (Rental rental : overdueRentals) {
            System.out.printf("%-8s %-20s %-11s %-9d %-15.0f%n",
                    rental.getId(),
                    input.truncate(rental.getCustomer().getFullName(), 20),
                    rental.getDueDate(),
                    rental.getDaysLate(referenceDate),
                    rental.calculateLateFees(referenceDate));
        }
    }

    private void showDueSoonAlerts(Store store) {
        LocalDate referenceDate = input.readDateOrToday("Reference date (yyyy-MM-dd, Enter for today): ");
        int daysAhead = input.readInt("Alert window in days (0-30, e.g. 2): ", 0, MAX_ALERT_DAYS);
        List<Rental> alerts = store.getDueSoonOrOverdueRentals(referenceDate, daysAhead);
        if (alerts.isEmpty()) {
            System.out.println("No overdue or due-soon rentals within " + daysAhead + " day(s).");
            return;
        }
        System.out.printf("%-8s %-20s %-11s %-10s %-15s%n",
                "Rental", "Customer", "Due Date", "Alert", "Est. Late Fee");
        System.out.println("--------------------------------------------------------------------");
        for (Rental rental : alerts) {
            String alertLabel = rental.isOverdue(referenceDate) ? "OVERDUE" : "DUE SOON";
            System.out.printf("%-8s %-20s %-11s %-10s %-15.0f%n",
                    rental.getId(),
                    input.truncate(rental.getCustomer().getFullName(), 20),
                    rental.getDueDate(),
                    alertLabel,
                    rental.calculateLateFees(referenceDate));
        }
    }

    private void showPeriodReport(Store store) {
        LocalDate startDate = input.readDateOrToday("Start date (yyyy-MM-dd, Enter for today): ");
        LocalDate endDate = input.readDateOrToday("End date (yyyy-MM-dd, Enter for today): ");

        List<Rental> periodRentals = store.getRentalsByPeriod(startDate, endDate);
        List<Rental> periodReturns = store.getReturnsByPeriod(startDate, endDate);

        System.out.println("\nRentals started between " + startDate + " and " + endDate
                + " (" + periodRentals.size() + "):");
        if (periodRentals.isEmpty()) {
            System.out.println("  No rentals started in this period.");
        } else {
            for (Rental rental : periodRentals) {
                System.out.printf("  - %s | Base: %.0f COP%n", rental, rental.calculateBaseTotal());
            }
        }

        System.out.println("\nReturns recorded between " + startDate + " and " + endDate
                + " (" + periodReturns.size() + "):");
        if (periodReturns.isEmpty()) {
            System.out.println("  No returns recorded in this period.");
        } else {
            for (Rental rental : periodReturns) {
                double lateFee = rental.calculateLateFees(rental.getReturnDate());
                System.out.printf("  - %s | Late fee: %.0f COP%n", rental, lateFee);
            }
        }
    }

    private void showCustomerHistory(Store store) {
        Customer customer = store.findCustomerById(input.readNonEmpty("Customer ID: "));
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
        List<Rental> history = customer.getRentalHistory();
        if (history.isEmpty()) {
            System.out.println(customer.getFullName() + " has no rental history.");
            return;
        }
        System.out.println("Rental history for " + customer.getFullName() + ":");
        for (Rental rental : history) {
            System.out.println("  - " + rental + " | Balance: " + String.format("%.0f COP", rental.getBalanceDue()));
        }
    }

    private void showRecommendations(Store store) {
        Customer customer = store.findCustomerById(input.readNonEmpty("Customer ID: "));
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
        List<Movie> recommendations = store.recommendMovies(customer);
        if (recommendations.isEmpty()) {
            System.out.println("No available movies to recommend right now.");
            return;
        }
        List<Category> rentedCategories = customer.getRentedCategories();
        System.out.println("Recommendations for " + customer.getFullName() + ":");
        System.out.printf("%-8s %-24s %-12s %-12s %-34s%n",
                "ID", "Title", "Type", "Category", "Reason");
        System.out.println("----------------------------------------------------------------------------------------------");
        for (Movie movie : recommendations) {
            String reason = isInCategories(rentedCategories, movie.getCategory())
                    ? "based on your history in " + movie.getCategory().getName()
                    : "most rented in the store";
            System.out.printf("%-8s %-24s %-12s %-12s %-34s%n",
                    movie.getId(),
                    input.truncate(movie.getTitle(), 24),
                    movie.getTypeName(),
                    input.truncate(movie.getCategory().getName(), 12),
                    reason);
        }
    }

    private boolean isInCategories(List<Category> categories, Category target) {
        for (Category category : categories) {
            if (category.getId().equalsIgnoreCase(target.getId())) {
                return true;
            }
        }
        return false;
    }

    private void saveStore(Store store) {
        try {
            StorePersistence.save(store, StorePersistence.DEFAULT_PATH);
            System.out.println("Store saved to " + StorePersistence.DEFAULT_PATH);
        } catch (IOException exception) {
            System.out.println("Failed to save store: " + exception.getMessage());
        }
    }

    private Store loadStore(Store currentStore) {
        try {
            Store loaded = StorePersistence.load(StorePersistence.DEFAULT_PATH);
            if (loaded == null) {
                System.out.println("No saved file found at " + StorePersistence.DEFAULT_PATH);
                return currentStore;
            }
            System.out.println("Store loaded from " + StorePersistence.DEFAULT_PATH);
            return loaded;
        } catch (IOException | ClassNotFoundException exception) {
            System.out.println("Failed to load store: " + exception.getMessage());
            return currentStore;
        }
    }

    private void exportCsvMenu(Store store) {
        System.out.println("Export CSV: 1. Movies | 2. Customers | 3. Rentals | 4. Overdue | 5. Export all");
        int choice = input.readInt("Select export (1-5): ", 1, 5);
        try {
            if (choice == 1 || choice == 5) {
                CsvExporter.exportMovies(store.getMovies(), CsvExporter.DEFAULT_DIR + "/movies.csv");
                System.out.println("Exported " + CsvExporter.DEFAULT_DIR + "/movies.csv");
            }
            if (choice == 2 || choice == 5) {
                CsvExporter.exportCustomers(store.getCustomers(), CsvExporter.DEFAULT_DIR + "/customers.csv");
                System.out.println("Exported " + CsvExporter.DEFAULT_DIR + "/customers.csv");
            }
            if (choice == 3 || choice == 5) {
                CsvExporter.exportRentals(store.getRentals(), CsvExporter.DEFAULT_DIR + "/rentals.csv");
                System.out.println("Exported " + CsvExporter.DEFAULT_DIR + "/rentals.csv");
            }
            if (choice == 4 || choice == 5) {
                LocalDate referenceDate = input.readDateOrToday("Overdue date (yyyy-MM-dd, Enter for today): ");
                CsvExporter.exportOverdueRentals(
                        store.getOverdueRentals(referenceDate),
                        referenceDate,
                        CsvExporter.DEFAULT_DIR + "/overdue_rentals.csv");
                System.out.println("Exported " + CsvExporter.DEFAULT_DIR + "/overdue_rentals.csv");
            }
        } catch (IOException exception) {
            System.out.println("CSV export failed: " + exception.getMessage());
        }
    }

    private void importMoviesCsv(Store store) {
        String path = input.readNonEmpty("CSV file path to import: ");
        ArrayList<String> errors = new ArrayList<>();
        try {
            int imported = CsvImporter.importMovies(store, path, errors);
            System.out.println("Imported " + imported + " movie(s).");
            for (String error : errors) {
                System.out.println("  Skipped -> " + error);
            }
        } catch (IOException exception) {
            System.out.println("CSV import failed: " + exception.getMessage());
        }
    }

    private Store loadSampleData(Store currentStore) {
        boolean hasExistingData = !currentStore.getCategories().isEmpty()
                || !currentStore.getMovies().isEmpty()
                || !currentStore.getCustomers().isEmpty()
                || !currentStore.getEmployees().isEmpty();
        if (hasExistingData && !input.readYesNo("Store already has data. Replace with sample data?")) {
            return currentStore;
        }
        Store freshStore = new Store(currentStore.getName());
        SampleDataLoader.load(freshStore);
        System.out.println("Sample data loaded.");
        return freshStore;
    }
}
