package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/** Central domain facade managing catalog, customers, employees, rentals, reports, and recommendations. */
public class Store implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_RECOMMENDATIONS = 5;

    private String name;
    private ArrayList<Category> categories;
    private ArrayList<Movie> movies;
    private ArrayList<Customer> customers;
    private ArrayList<Employee> employees;
    private ArrayList<Rental> rentals;

    /** Creates an empty store with a validated name. */
    public Store(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Store name cannot be empty.");
        }
        this.name = name.trim();
        this.categories = new ArrayList<>();
        this.movies = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.employees = new ArrayList<>();
        this.rentals = new ArrayList<>();
    }

    /** Adds a new category ensuring unique ID and name. */
    public void addCategory(Category category) {
        requireNonNull(category, "Category cannot be null.");
        if (findCategoryById(category.getId()) != null) {
            throw new IllegalArgumentException("Category ID already exists: " + category.getId());
        }
        for (Category existing : categories) {
            if (existing.getName().equalsIgnoreCase(category.getName())) {
                throw new IllegalArgumentException("Category name already exists: " + category.getName());
            }
        }
        categories.add(category);
    }

    /** Removes a category if no movie in the catalog references it. */
    public void removeCategory(String id) {
        Category category = requireFound(findCategoryById(id), "Category", id);
        for (Movie movie : movies) {
            if (movie.getCategory().getId().equalsIgnoreCase(category.getId())) {
                throw new IllegalStateException(
                        "Cannot remove category " + category.getName()
                                + " because movie " + movie.getId() + " still uses it. Reassign movies first.");
            }
        }
        categories.remove(category);
    }

    /** Finds a category by exact ID (case-insensitive), or returns null. */
    public Category findCategoryById(String id) {
        return findById(categories, id, Category::getId);
    }

    /** Registers a movie whose ID is unique and whose category exists in the store. */
    public void registerMovie(Movie movie) {
        requireNonNull(movie, "Movie cannot be null.");
        if (findMovieById(movie.getId()) != null) {
            throw new IllegalArgumentException("Movie ID already exists: " + movie.getId());
        }
        if (findCategoryById(movie.getCategory().getId()) == null) {
            throw new IllegalArgumentException(
                    "Movie category is not registered in the store: " + movie.getCategory().getId());
        }
        movies.add(movie);
    }

    /** Finds a movie by exact ID (case-insensitive), or returns null. */
    public Movie findMovieById(String id) {
        return findById(movies, id, Movie::getId);
    }

    /** Deactivates a movie while preserving its rental history. */
    public void deactivateMovie(String id) {
        requireFound(findMovieById(id), "Movie", id).deactivate();
    }

    /** Permanently deletes a movie only if it has no associated rental history. */
    public void removeMovie(String id) {
        Movie movie = requireFound(findMovieById(id), "Movie", id);
        if (countMovieInRentals(rentals, movie) > 0) {
            throw new IllegalStateException("Movie " + movie.getId() + " has rental history. Deactivate it instead.");
        }
        movies.remove(movie);
    }

    /** Finds a physical movie copy across the entire catalog by exact code. */
    public MovieCopy findCopyByCode(String code) {
        String targetCode = normalizeQuery(code);
        if (targetCode == null) {
            return null;
        }
        for (Movie movie : movies) {
            MovieCopy copy = movie.findCopyByCode(targetCode);
            if (copy != null) {
                return copy;
            }
        }
        return null;
    }

    /** Deletes a physical copy only if it has never been included in any rental. */
    public void removeCopy(String code) {
        MovieCopy copy = requireFound(findCopyByCode(code), "Copy", code);
        for (Rental rental : rentals) {
            for (RentalItem item : rental.getItems()) {
                if (item.getCopy() == copy || item.getCopy().getCode().equalsIgnoreCase(copy.getCode())) {
                    throw new IllegalStateException(
                            "Copy " + copy.getCode() + " has rental history. Retire it instead.");
                }
            }
        }
        copy.getMovie().removeCopy(copy.getCode());
    }

    /** Returns all movies belonging to the specified category. */
    public List<Movie> getMoviesByCategory(Category category) {
        requireNonNull(category, "Category cannot be null.");
        return filterList(movies, m -> m.getCategory().getId().equalsIgnoreCase(category.getId()));
    }

    /** Returns all active movies that currently have at least one available copy. */
    public List<Movie> getAvailableMovies() {
        return filterList(movies, Movie::isAvailable);
    }

    /** Searches catalog movies whose titles match the given text partially (case-insensitive). */
    public List<Movie> searchMoviesByTitle(String text) {
        String query = normalizeQuery(text);
        if (query == null) {
            return new ArrayList<>();
        }
        String lowerQuery = query.toLowerCase();
        return filterList(movies, m -> m.getTitle().toLowerCase().contains(lowerQuery));
    }

    /** Registers a new customer with a unique identifier. */
    public void registerCustomer(Customer customer) {
        requireNonNull(customer, "Customer cannot be null.");
        if (findCustomerById(customer.getId()) != null) {
            throw new IllegalArgumentException("Customer ID already exists: " + customer.getId());
        }
        customers.add(customer);
    }

    /** Finds a customer by exact ID (case-insensitive), or returns null. */
    public Customer findCustomerById(String id) {
        return findById(customers, id, Customer::getId);
    }

    /** Deactivates a customer account while preserving rental history. */
    public void deactivateCustomer(String id) {
        requireFound(findCustomerById(id), "Customer", id).deactivate();
    }

    /** Deletes a customer only if they have no rental history. */
    public void removeCustomer(String id) {
        Customer customer = requireFound(findCustomerById(id), "Customer", id);
        if (!customer.getRentalHistory().isEmpty()) {
            throw new IllegalStateException(
                    "Customer " + customer.getId() + " has rental history. Deactivate instead.");
        }
        customers.remove(customer);
    }

    /** Registers a new employee with a unique identifier. */
    public void registerEmployee(Employee employee) {
        requireNonNull(employee, "Employee cannot be null.");
        if (findEmployeeById(employee.getId()) != null) {
            throw new IllegalArgumentException("Employee ID already exists: " + employee.getId());
        }
        employees.add(employee);
    }

    /** Finds an employee by exact ID (case-insensitive), or returns null. */
    public Employee findEmployeeById(String id) {
        return findById(employees, id, Employee::getId);
    }

    /** Deactivates an employee while preserving historical rental traceability. */
    public void deactivateEmployee(String id) {
        requireFound(findEmployeeById(id), "Employee", id).deactivate();
    }

    /** Validates all business constraints and creates a new active rental. */
    public Rental createRental(Customer customer, Employee employee, List<MovieCopy> copies, int days) {
        validateRentalRequest(customer, employee, copies, days);

        ArrayList<RentalItem> items = new ArrayList<>();
        for (MovieCopy copy : copies) {
            items.add(new RentalItem(copy, days));
        }

        String rentalId = String.format("R-%04d", rentals.size() + 1);
        LocalDate today = LocalDate.now();
        Rental rental = new Rental(rentalId, customer, employee, today, today.plusDays(days), items);

        for (MovieCopy copy : copies) {
            copy.markAsRented();
        }
        customer.addRental(rental);
        rentals.add(rental);
        return rental;
    }

    /** Registers the return of an active rental and returns accrued late fees. */
    public double returnRental(String rentalId, LocalDate returnDate) {
        Rental rental = requireFound(findRentalById(rentalId), "Rental", rentalId);
        rental.registerReturn(returnDate);
        return rental.calculateLateFees(returnDate);
    }

    /** Cancels an active rental with the given reason and frees its copies. */
    public void cancelRental(String rentalId, String reason) {
        requireFound(findRentalById(rentalId), "Rental", rentalId).cancel(reason);
    }

    /** Finds a rental by exact ID (case-insensitive), or returns null. */
    public Rental findRentalById(String id) {
        return findById(rentals, id, Rental::getId);
    }

    /** Records a validated payment against an existing rental. */
    public void registerPayment(String rentalId, double amount, PaymentType type, PaymentMethod method) {
        Rental rental = requireFound(findRentalById(rentalId), "Rental", rentalId);
        String paymentId = String.format("P-%04d", rental.getPayments().size() + 1);
        rental.addPayment(new Payment(paymentId, amount, LocalDate.now(), type, method));
    }

    /** Returns all active rentals overdue as of the specified date. */
    public List<Rental> getOverdueRentals(LocalDate today) {
        requireNonNull(today, "Reference date cannot be null.");
        return filterList(rentals, r -> r.isOverdue(today));
    }

    /** Returns active rentals that are overdue or due within the given lookahead window. */
    public List<Rental> getDueSoonOrOverdueRentals(LocalDate referenceDate, int daysAhead) {
        requireNonNull(referenceDate, "Reference date cannot be null.");
        if (daysAhead < 0) {
            throw new IllegalArgumentException("Days ahead cannot be negative.");
        }
        LocalDate thresholdDate = referenceDate.plusDays(daysAhead);
        return filterList(rentals, r -> r.getStatus() == RentalStatus.ACTIVE && !r.getDueDate().isAfter(thresholdDate));
    }

    /** Filters rentals matching the given lifecycle status. */
    public List<Rental> getRentalsByStatus(RentalStatus status) {
        requireNonNull(status, "Status cannot be null.");
        return filterList(rentals, r -> r.getStatus() == status);
    }

    /** Filters rentals whose scheduled due date equals the specified date. */
    public List<Rental> getRentalsByDueDate(LocalDate dueDate) {
        requireNonNull(dueDate, "Due date cannot be null.");
        return filterList(rentals, r -> r.getDueDate().equals(dueDate));
    }

    /** Returns rentals started within the inclusive date range. */
    public List<Rental> getRentalsByPeriod(LocalDate startDate, LocalDate endDate) {
        return filterRentalsByDateRange(startDate, endDate, false);
    }

    /** Returns rentals returned within the inclusive date range. */
    public List<Rental> getReturnsByPeriod(LocalDate startDate, LocalDate endDate) {
        return filterRentalsByDateRange(startDate, endDate, true);
    }

    /** Calculates total store revenue from payments on non-cancelled rentals. */
    public double calculateTotalIncome() {
        double totalIncome = 0.0;
        for (Rental rental : rentals) {
            if (rental.getStatus() != RentalStatus.CANCELLED) {
                for (Payment payment : rental.getPayments()) {
                    totalIncome += payment.getAmount();
                }
            }
        }
        return totalIncome;
    }

    /** Recommends up to five available movies based on favorite categories and store popularity. */
    public List<Movie> recommendMovies(Customer customer) {
        requireNonNull(customer, "Customer cannot be null.");
        ArrayList<Movie> recommendations = new ArrayList<>();

        for (Category category : customer.getRentedCategories()) {
            for (Movie movie : movies) {
                if (recommendations.size() >= MAX_RECOMMENDATIONS) {
                    return recommendations;
                }
                if (movie.isAvailable()
                        && movie.getCategory().getId().equalsIgnoreCase(category.getId())
                        && !hasCustomerRentedMovie(customer, movie)
                        && !containsMovie(recommendations, movie)) {
                    recommendations.add(movie);
                }
            }
        }

        if (recommendations.size() < MAX_RECOMMENDATIONS) {
            ArrayList<Movie> popularMovies = getAvailableMoviesByPopularity();
            appendPopularRecommendations(recommendations, popularMovies, customer, true);
            appendPopularRecommendations(recommendations, popularMovies, customer, false);
        }
        return recommendations;
    }

    /** Returns the store name. */
    public String getName() { return name; }

    /** Returns a defensive copy of all registered categories. */
    public List<Category> getCategories() { return new ArrayList<>(categories); }

    /** Returns a defensive copy of all registered movies. */
    public List<Movie> getMovies() { return new ArrayList<>(movies); }

    /** Returns a defensive copy of all registered customers. */
    public List<Customer> getCustomers() { return new ArrayList<>(customers); }

    /** Returns a defensive copy of all registered employees. */
    public List<Employee> getEmployees() { return new ArrayList<>(employees); }

    /** Returns a defensive copy of all rental records. */
    public List<Rental> getRentals() { return new ArrayList<>(rentals); }

    /** Finds an element by case-insensitive ID inside an ArrayList, or returns null. */
    private <T> T findById(ArrayList<T> items, String id, Function<T, String> idExtractor) {
        String targetId = normalizeQuery(id);
        if (targetId == null) {
            return null;
        }
        for (T item : items) {
            if (idExtractor.apply(item).equalsIgnoreCase(targetId)) {
                return item;
            }
        }
        return null;
    }

    /** Filters an ArrayList using the provided predicate into a new ArrayList. */
    private <T> List<T> filterList(ArrayList<T> source, Predicate<T> predicate) {
        ArrayList<T> result = new ArrayList<>();
        for (T item : source) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    /** Throws IllegalArgumentException if the given argument is null. */
    private <T> T requireNonNull(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    /** Throws IllegalArgumentException if the looked-up entity is null. */
    private <T> T requireFound(T entity, String label, String id) {
        if (entity == null) {
            throw new IllegalArgumentException(label + " not found: " + id);
        }
        return entity;
    }

    /** Trims an identifier/query string and returns null when blank. */
    private String normalizeQuery(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** Filters rentals by checkout or return date within an inclusive date range. */
    private List<Rental> filterRentalsByDateRange(LocalDate startDate, LocalDate endDate, boolean byReturnDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start and end dates are required.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
        return filterList(rentals, r -> {
            LocalDate date = byReturnDate ? r.getReturnDate() : r.getRentalDate();
            return date != null && !date.isBefore(startDate) && !date.isAfter(endDate);
        });
    }

    /** Validates customer, employee, copies, duplicates, and day limits before creating a rental. */
    private void validateRentalRequest(Customer customer, Employee employee, List<MovieCopy> copies, int days) {
        if (customer == null || findCustomerById(customer.getId()) != customer) {
            throw new IllegalArgumentException("Customer is not registered in the store.");
        }
        if (!customer.isActive()) {
            throw new IllegalStateException("Customer " + customer.getId() + " is inactive.");
        }
        if (!customer.canRent()) {
            throw new IllegalStateException("Customer " + customer.getId() + " has reached the active rental limit.");
        }
        if (employee == null || findEmployeeById(employee.getId()) != employee) {
            throw new IllegalArgumentException("Employee is not registered in the store.");
        }
        if (!employee.isActive()) {
            throw new IllegalStateException("Employee " + employee.getId() + " is inactive.");
        }
        if (copies == null || copies.isEmpty()) {
            throw new IllegalArgumentException("At least one movie copy must be selected.");
        }
        if (days < 1) {
            throw new IllegalArgumentException("Rental days must be at least 1.");
        }

        for (int index = 0; index < copies.size(); index++) {
            MovieCopy copy = requireNonNull(copies.get(index), "Selected copy list cannot contain null.");
            for (int previous = 0; previous < index; previous++) {
                if (copies.get(previous) == copy) {
                    throw new IllegalArgumentException("Duplicate copy selected: " + copy.getCode());
                }
            }
            Movie movie = copy.getMovie();
            if (findMovieById(movie.getId()) != movie) {
                throw new IllegalArgumentException("Movie is not registered in the store: " + movie.getId());
            }
            if (!movie.isActive()) {
                throw new IllegalStateException("Movie is inactive: " + movie.getTitle());
            }
            if (!copy.isAvailable()) {
                throw new IllegalStateException("Copy " + copy.getCode() + " is not available.");
            }
            if (days > movie.getMaxRentalDays()) {
                throw new IllegalArgumentException(
                        "Requested days (" + days + ") exceed maximum allowed ("
                                + movie.getMaxRentalDays() + ") for " + movie.getTitle() + ".");
            }
        }
    }

    /** Fills recommendation slots from popular available movies without duplicates. */
    private void appendPopularRecommendations(List<Movie> recommendations, List<Movie> popularMovies,
            Customer customer, boolean skipAlreadyRented) {
        for (Movie movie : popularMovies) {
            if (recommendations.size() >= MAX_RECOMMENDATIONS) {
                break;
            }
            if ((!skipAlreadyRented || !hasCustomerRentedMovie(customer, movie))
                    && !containsMovie(recommendations, movie)) {
                recommendations.add(movie);
            }
        }
    }

    /** Checks whether a customer has previously rented the given movie in non-cancelled rentals. */
    private boolean hasCustomerRentedMovie(Customer customer, Movie targetMovie) {
        for (Rental rental : customer.getRentalHistory()) {
            if (rental.getStatus() != RentalStatus.CANCELLED && rentalContainsMovie(rental, targetMovie)) {
                return true;
            }
        }
        return false;
    }

    /** Checks whether any item in a rental references the specified movie. */
    private boolean rentalContainsMovie(Rental rental, Movie targetMovie) {
        for (RentalItem item : rental.getItems()) {
            if (item.getMovie().getId().equalsIgnoreCase(targetMovie.getId())) {
                return true;
            }
        }
        return false;
    }

    /** Checks whether a movie list already contains the target movie by ID. */
    private boolean containsMovie(List<Movie> list, Movie targetMovie) {
        for (Movie movie : list) {
            if (movie.getId().equalsIgnoreCase(targetMovie.getId())) {
                return true;
            }
        }
        return false;
    }

    /** Returns available movies ordered from highest to lowest total rental count. */
    private ArrayList<Movie> getAvailableMoviesByPopularity() {
        ArrayList<Movie> candidates = new ArrayList<>();
        ArrayList<Integer> counts = new ArrayList<>();

        for (Movie movie : movies) {
            if (movie.isAvailable()) {
                candidates.add(movie);
                counts.add(countMovieInRentals(rentals, movie));
            }
        }

        for (int outer = 0; outer < candidates.size() - 1; outer++) {
            int maxIndex = outer;
            for (int inner = outer + 1; inner < candidates.size(); inner++) {
                if (counts.get(inner) > counts.get(maxIndex)) {
                    maxIndex = inner;
                }
            }
            if (maxIndex != outer) {
                Movie tempMovie = candidates.get(outer);
                candidates.set(outer, candidates.get(maxIndex));
                candidates.set(maxIndex, tempMovie);

                int tempCount = counts.get(outer);
                counts.set(outer, counts.get(maxIndex));
                counts.set(maxIndex, tempCount);
            }
        }
        return candidates;
    }

    /** Counts how many rental items across the given list reference the specified movie (optionally excluding cancelled). */
    private int countMovieInRentals(List<Rental> source, Movie targetMovie) {
        int count = 0;
        for (Rental rental : source) {
            if (rental.getStatus() != RentalStatus.CANCELLED && rentalContainsMovie(rental, targetMovie)) {
                count++;
            }
        }
        return count;
    }
}
