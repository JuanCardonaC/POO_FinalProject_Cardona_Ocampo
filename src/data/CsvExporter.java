package data;

import domain.Customer;
import domain.Movie;
import domain.Rental;
import domain.RentalItem;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Exports domain entities and reports to CSV files with headers and proper escaping.
 */
public class CsvExporter {
    public static final String DEFAULT_DIR = "exports";

    /**
     * Exports the movie catalog to a CSV file.
     */
    public static void exportMovies(List<Movie> movies, String path) throws IOException {
        ensureParentDirectory(path);
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println("id,title,type,category,releaseYear,durationMinutes,active,totalCopies,availableCopies");
            for (Movie movie : movies) {
                writer.println(String.join(",",
                        escape(movie.getId()),
                        escape(movie.getTitle()),
                        escape(movie.getTypeName()),
                        escape(movie.getCategory().getName()),
                        String.valueOf(movie.getReleaseYear()),
                        String.valueOf(movie.getDurationMinutes()),
                        String.valueOf(movie.isActive()),
                        String.valueOf(movie.getCopies().size()),
                        String.valueOf(movie.getAvailableCopies().size())));
            }
        }
    }

    /**
     * Exports all registered customers to a CSV file.
     */
    public static void exportCustomers(List<Customer> customers, String path) throws IOException {
        ensureParentDirectory(path);
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println("id,fullName,phone,email,active,activeRentals");
            for (Customer customer : customers) {
                writer.println(String.join(",",
                        escape(customer.getId()),
                        escape(customer.getFullName()),
                        escape(customer.getPhone()),
                        escape(customer.getEmail()),
                        String.valueOf(customer.isActive()),
                        String.valueOf(customer.countActiveRentals())));
            }
        }
    }

    /**
     * Exports rentals to a CSV file with one row per rented item.
     */
    public static void exportRentals(List<Rental> rentals, String path) throws IOException {
        ensureParentDirectory(path);
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println("rentalId,customerId,employeeId,rentalDate,dueDate,returnDate,status,movieId,copyCode,days,subtotal");
            for (Rental rental : rentals) {
                String returnDateText = (rental.getReturnDate() == null) ? "" : rental.getReturnDate().toString();
                for (RentalItem item : rental.getItems()) {
                    writer.println(String.join(",",
                            escape(rental.getId()),
                            escape(rental.getCustomer().getId()),
                            escape(rental.getEmployee().getId()),
                            rental.getRentalDate().toString(),
                            rental.getDueDate().toString(),
                            returnDateText,
                            rental.getStatus().name(),
                            escape(item.getMovie().getId()),
                            escape(item.getCopy().getCode()),
                            String.valueOf(item.getDays()),
                            formatDecimal(item.getSubtotal())));
                }
            }
        }
    }

    /**
     * Exports overdue rentals as of the given reference date to a CSV file.
     */
    public static void exportOverdueRentals(List<Rental> overdueRentals, LocalDate referenceDate, String path)
            throws IOException {
        ensureParentDirectory(path);
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println("rentalId,customerId,customerName,dueDate,daysLate,estimatedLateFees,balanceDue");
            for (Rental rental : overdueRentals) {
                writer.println(String.join(",",
                        escape(rental.getId()),
                        escape(rental.getCustomer().getId()),
                        escape(rental.getCustomer().getFullName()),
                        rental.getDueDate().toString(),
                        String.valueOf(rental.getDaysLate(referenceDate)),
                        formatDecimal(rental.calculateLateFees(referenceDate)),
                        formatDecimal(rental.getBalanceDue())));
            }
        }
    }

    private static void ensureParentDirectory(String path) {
        File parentDir = new File(path).getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
    }

    private static String formatDecimal(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
