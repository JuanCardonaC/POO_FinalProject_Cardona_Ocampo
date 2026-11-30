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

/** Exports store catalog, customer, rental, and overdue reports to tabular CSV files. */
public class CsvExporter {
    public static final String DEFAULT_DIR = "exports";

    /** Exports all registered movies with copy availability counts to a CSV file. */
    public static void exportMovies(List<Movie> movies, String path) throws IOException {
        try (PrintWriter writer = openWriter(path)) {
            writer.println("id,title,type,category,releaseYear,durationMinutes,active,totalCopies,availableCopies");
            for (Movie m : movies) {
                writer.println(String.join(",",
                        escape(m.getId()), escape(m.getTitle()), escape(m.getTypeName()),
                        escape(m.getCategory().getName()), String.valueOf(m.getReleaseYear()),
                        String.valueOf(m.getDurationMinutes()), String.valueOf(m.isActive()),
                        String.valueOf(m.getCopies().size()), String.valueOf(m.getAvailableCopies().size())));
            }
        }
    }

    /** Exports all registered customers and their active rental counts to a CSV file. */
    public static void exportCustomers(List<Customer> customers, String path) throws IOException {
        try (PrintWriter writer = openWriter(path)) {
            writer.println("id,fullName,phone,email,active,activeRentals");
            for (Customer c : customers) {
                writer.println(String.join(",",
                        escape(c.getId()), escape(c.getFullName()), escape(c.getPhone()),
                        escape(c.getEmail()), String.valueOf(c.isActive()), String.valueOf(c.countActiveRentals())));
            }
        }
    }

    /** Exports rental transactions expanded one row per rented movie copy to a CSV file. */
    public static void exportRentals(List<Rental> rentals, String path) throws IOException {
        try (PrintWriter writer = openWriter(path)) {
            writer.println("rentalId,customerId,employeeId,rentalDate,dueDate,returnDate,status,movieId,copyCode,days,subtotal");
            for (Rental r : rentals) {
                String returnDate = (r.getReturnDate() == null) ? "" : r.getReturnDate().toString();
                for (RentalItem item : r.getItems()) {
                    writer.println(String.join(",",
                            escape(r.getId()), escape(r.getCustomer().getId()), escape(r.getEmployee().getId()),
                            r.getRentalDate().toString(), r.getDueDate().toString(), returnDate, r.getStatus().name(),
                            escape(item.getMovie().getId()), escape(item.getCopy().getCode()),
                            String.valueOf(item.getDays()), formatDecimal(item.getSubtotal())));
                }
            }
        }
    }

    /** Exports overdue rentals with estimated late fees and balances as of a reference date. */
    public static void exportOverdueRentals(List<Rental> overdueRentals, LocalDate referenceDate, String path)
            throws IOException {
        try (PrintWriter writer = openWriter(path)) {
            writer.println("rentalId,customerId,customerName,dueDate,daysLate,estimatedLateFees,balanceDue");
            for (Rental r : overdueRentals) {
                writer.println(String.join(",",
                        escape(r.getId()), escape(r.getCustomer().getId()), escape(r.getCustomer().getFullName()),
                        r.getDueDate().toString(), String.valueOf(r.getDaysLate(referenceDate)),
                        formatDecimal(r.calculateLateFees(referenceDate)), formatDecimal(r.getBalanceDue())));
            }
        }
    }

    /** Ensures the output parent directory exists and opens a PrintWriter for the CSV path. */
    private static PrintWriter openWriter(String path) throws IOException {
        File parentDir = new File(path).getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        return new PrintWriter(new FileWriter(path));
    }

    /** Formats monetary values consistently with two decimals using US locale. */
    private static String formatDecimal(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    /** Escapes commas, quotes, and line breaks according to CSV quoting rules. */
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
