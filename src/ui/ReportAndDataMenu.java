package ui;

import data.CsvExporter;
import data.SampleDataLoader;
import data.StorePersistence;
import domain.Category;
import domain.Customer;
import domain.Movie;
import domain.Rental;
import domain.Store;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/** Console menu for reports, decision support alerts/recommendations, persistence, and CSV exports. */
public class ReportAndDataMenu {
    private static final int MAX_ALERT_DAYS = 30;

    private final InputReader input;

    /** Creates the reports and data menu controller backed by the given input reader. */
    public ReportAndDataMenu(InputReader input) {
        this.input = input;
    }

    /** Displays and dispatches the reports and decision support submenu. */
    public void showReportsMenu(Store store) {
        String menuText = """

                --- Reports & Decision Support ---
                1. Overdue rentals as of a date
                2. Due soon & overdue alerts
                3. Rentals & returns report by period
                4. Customer rental history
                5. Total store income
                6. Movie recommendations for a customer
                0. Back""";
        input.runMenuLoop(menuText, 6, option -> {
            switch (option) {
                case 1 -> showOverdueReport(store);
                case 2 -> showDueSoonAlerts(store);
                case 3 -> showPeriodReport(store);
                case 4 -> showCustomerHistory(store);
                case 5 -> System.out.printf("Total store income: %.0f COP%n", store.calculateTotalIncome());
                case 6 -> showRecommendations(store);
                default -> { }
            }
        });
    }

    /** Displays and dispatches persistence, CSV export, and sample data operations. */
    public Store showDataMenu(Store store) {
        while (true) {
            System.out.println("""

                    --- Data Menu ---
                    1. Save store
                    2. Load store
                    3. Export CSV files
                    4. Load sample data
                    0. Back""");
            int option = input.readInt("Option: ", 0, 4);
            switch (option) {
                case 0 -> { return store; }
                case 1 -> saveStore(store);
                case 2 -> store = loadStore(store);
                case 3 -> exportCsvMenu(store);
                case 4 -> store = loadSampleData(store);
                default -> { }
            }
        }
    }

    /** Prints rentals overdue as of a chosen reference date. */
    private void showOverdueReport(Store store) {
        LocalDate referenceDate = input.readDateOrToday("Reference date (yyyy-MM-dd, Enter for today): ");
        printAlertTable(store.getOverdueRentals(referenceDate), referenceDate, false,
                "No overdue rentals as of " + referenceDate + ".");
    }

    /** Prints active rentals that are overdue or due within the selected day window. */
    private void showDueSoonAlerts(Store store) {
        LocalDate referenceDate = input.readDateOrToday("Reference date (yyyy-MM-dd, Enter for today): ");
        int daysAhead = input.readInt("Alert window in days (0-30, e.g. 2): ", 0, MAX_ALERT_DAYS);
        printAlertTable(store.getDueSoonOrOverdueRentals(referenceDate, daysAhead), referenceDate, true,
                "No overdue or due-soon rentals within " + daysAhead + " day(s).");
    }

    /** Prints a shared formatted table for overdue rentals and due-soon alerts. */
    private void printAlertTable(List<Rental> rentals, LocalDate referenceDate,
            boolean showAlertLabel, String emptyMessage) {
        if (rentals.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        String thirdCol = showAlertLabel ? "Alert" : "Days Late";
        System.out.printf("%-8s %-20s %-11s %-10s %-15s%n",
                "Rental", "Customer", "Due Date", thirdCol, "Est. Late Fee");
        System.out.println("--------------------------------------------------------------------");
        for (Rental rental : rentals) {
            String value = showAlertLabel
                    ? (rental.isOverdue(referenceDate) ? "OVERDUE" : "DUE SOON")
                    : String.valueOf(rental.getDaysLate(referenceDate));
            System.out.printf("%-8s %-20s %-11s %-10s %-15.0f%n",
                    rental.getId(), input.truncate(rental.getCustomer().getFullName(), 20),
                    rental.getDueDate(), value, rental.calculateLateFees(referenceDate));
        }
    }

    /** Prints rentals started and returns recorded within an inclusive date range. */
    private void showPeriodReport(Store store) {
        LocalDate startDate = input.readDateOrToday("Start date (yyyy-MM-dd, Enter for today): ");
        LocalDate endDate = input.readDateOrToday("End date (yyyy-MM-dd, Enter for today): ");
        printPeriodSection("Rentals started between " + startDate + " and " + endDate,
                store.getRentalsByPeriod(startDate, endDate), "No rentals started in this period.", false);
        printPeriodSection("Returns recorded between " + startDate + " and " + endDate,
                store.getReturnsByPeriod(startDate, endDate), "No returns recorded in this period.", true);
    }

    /** Prints one section of the period report showing either base totals or late fees. */
    private void printPeriodSection(String title, List<Rental> list, String emptyMsg, boolean returnsMode) {
        System.out.println("\n" + title + " (" + list.size() + "):");
        if (list.isEmpty()) {
            System.out.println("  " + emptyMsg);
            return;
        }
        for (Rental r : list) {
            double amount = returnsMode ? r.calculateLateFees(r.getReturnDate()) : r.calculateBaseTotal();
            String label = returnsMode ? "Late fee" : "Base";
            System.out.printf("  - %s | %s: %.0f COP%n", r, label, amount);
        }
    }

    /** Displays a customer's complete rental history from the reports menu. */
    private void showCustomerHistory(Store store) {
        Customer customer = input.requireFound(
                store.findCustomerById(input.readNonEmpty("Customer ID: ")), "Customer not found.");
        if (customer == null) {
            return;
        }
        if (customer.getRentalHistory().isEmpty()) {
            System.out.println(customer.getFullName() + " has no rental history.");
            return;
        }
        System.out.println("Rental history for " + customer.getFullName() + ":");
        input.printRentalHistoryList(customer);
    }

    /** Displays personalized available movie recommendations with the explanation for each suggestion. */
    private void showRecommendations(Store store) {
        Customer customer = input.requireFound(
                store.findCustomerById(input.readNonEmpty("Customer ID: ")), "Customer not found.");
        if (customer == null) {
            return;
        }
        List<Movie> recommendations = store.recommendMovies(customer);
        if (recommendations.isEmpty()) {
            System.out.println("No available movies to recommend right now.");
            return;
        }
        List<Category> rentedCategories = customer.getRentedCategories();
        System.out.println("Recommendations for " + customer.getFullName() + ":");
        System.out.printf("%-8s %-24s %-12s %-12s %-34s%n", "ID", "Title", "Type", "Category", "Reason");
        System.out.println("----------------------------------------------------------------------------------------------");
        for (Movie m : recommendations) {
            String reason = isInCategories(rentedCategories, m.getCategory())
                    ? "based on your history in " + m.getCategory().getName()
                    : "most rented in the store";
            System.out.printf("%-8s %-24s %-12s %-12s %-34s%n",
                    m.getId(), input.truncate(m.getTitle(), 24), m.getTypeName(),
                    input.truncate(m.getCategory().getName(), 12), reason);
        }
    }

    /** Checks whether a category exists inside the customer's previously rented categories. */
    private boolean isInCategories(List<Category> categories, Category target) {
        for (Category category : categories) {
            if (category.getId().equalsIgnoreCase(target.getId())) {
                return true;
            }
        }
        return false;
    }

    /** Persists the current store state to the default serialized storage file. */
    private void saveStore(Store store) {
        try {
            StorePersistence.save(store, StorePersistence.DEFAULT_PATH);
            System.out.println("Store saved to " + StorePersistence.DEFAULT_PATH);
        } catch (IOException exception) {
            System.out.println("Failed to save store: " + exception.getMessage());
        }
    }

    /** Loads a saved store snapshot from disk, keeping the current store on failure. */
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

    /** Prompts for CSV export targets and writes the requested report files. */
    private void exportCsvMenu(Store store) {
        System.out.println("Export CSV: 1. Movies | 2. Customers | 3. Rentals | 4. Overdue | 5. Export all");
        int choice = input.readInt("Select export (1-5): ", 1, 5);
        try {
            if (choice == 1 || choice == 5) {
                exportAndLog("movies.csv", path -> CsvExporter.exportMovies(store.getMovies(), path));
            }
            if (choice == 2 || choice == 5) {
                exportAndLog("customers.csv", path -> CsvExporter.exportCustomers(store.getCustomers(), path));
            }
            if (choice == 3 || choice == 5) {
                exportAndLog("rentals.csv", path -> CsvExporter.exportRentals(store.getRentals(), path));
            }
            if (choice == 4 || choice == 5) {
                LocalDate refDate = input.readDateOrToday("Overdue date (yyyy-MM-dd, Enter for today): ");
                exportAndLog("overdue_rentals.csv",
                        path -> CsvExporter.exportOverdueRentals(store.getOverdueRentals(refDate), refDate, path));
            }
        } catch (IOException exception) {
            System.out.println("CSV export failed: " + exception.getMessage());
        }
    }

    /** Executes an IO export task inside CsvExporter.DEFAULT_DIR and logs the created file path. */
    private void exportAndLog(String fileName, CsvTask task) throws IOException {
        String path = CsvExporter.DEFAULT_DIR + "/" + fileName;
        task.run(path);
        System.out.println("Exported " + path);
    }

    /** Replaces the store with fresh sample data after confirming if existing records exist. */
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

    /** Functional interface representing a CSV export operation writing to a target path. */
    @FunctionalInterface
    private interface CsvTask {
        void run(String path) throws IOException;
    }
}
