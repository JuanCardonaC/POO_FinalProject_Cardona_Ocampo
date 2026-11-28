package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Central aggregate managing categories, movies, customers, employees, rentals, and recommendations.
 */
public class Store implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_RECOMMENDATIONS = 5;

    private String name;
    private ArrayList<Category> categories;
    private ArrayList<Movie> movies;
    private ArrayList<Customer> customers;
    private ArrayList<Employee> employees;
    private ArrayList<Rental> rentals;

    /**
     * Creates a store with an empty catalog, customer base, staff list, and rental log.
     */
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

    /**
     * Adds a category after verifying its ID and name are unique.
     */
    public void addCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }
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

    /**
     * Removes a category permanently only if no movies belong to it.
     */
    public void removeCategory(String id) {
        Category category = findCategoryById(id);
        if (category == null) {
            throw new IllegalArgumentException("Category not found: " + id);
        }
        for (Movie movie : movies) {
            if (movie.getCategory().getId().equalsIgnoreCase(category.getId())) {
                throw new IllegalStateException(
                        "Cannot remove category " + category.getName()
                                + " because movie " + movie.getId() + " still uses it. Reassign movies first.");
            }
        }
        categories.remove(category);
    }

    /**
     * Finds a category by ID, or returns null if not found.
     */
    public Category findCategoryById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String targetId = id.trim();
        for (Category category : categories) {
            if (category.getId().equalsIgnoreCase(targetId)) {
                return category;
            }
        }
        return null;
    }

    /**
     * Registers a movie after verifying its ID is unique and its category belongs to the store.
     */
    public void registerMovie(Movie movie) {
        if (movie == null) {
            throw new IllegalArgumentException("Movie cannot be null.");
        }
        if (findMovieById(movie.getId()) != null) {
            throw new IllegalArgumentException("Movie ID already exists: " + movie.getId());
        }
        if (findCategoryById(movie.getCategory().getId()) == null) {
            throw new IllegalArgumentException(
                    "Movie category is not registered in the store: " + movie.getCategory().getId());
        }
        movies.add(movie);
    }

    /**
     * Finds a movie by ID, or returns null if not found.
     */
    public Movie findMovieById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String targetId = id.trim();
        for (Movie movie : movies) {
            if (movie.getId().equalsIgnoreCase(targetId)) {
                return movie;
            }
        }
        return null;
    }

    /**
     * Deactivates a movie by ID, delegating rental checks to the movie.
     */
    public void deactivateMovie(String id) {
        Movie movie = findMovieById(id);
        if (movie == null) {
            throw new IllegalArgumentException("Movie not found: " + id);
        }
        movie.deactivate();
    }

    /**
     * Returns all movies belonging to the specified category.
     */
    public List<Movie> getMoviesByCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }
        ArrayList<Movie> result = new ArrayList<>();
        for (Movie movie : movies) {
            if (movie.getCategory().getId().equalsIgnoreCase(category.getId())) {
                result.add(movie);
            }
        }
        return result;
    }

    /**
     * Returns all active movies with at least one available copy.
     */
    public List<Movie> getAvailableMovies() {
        ArrayList<Movie> available = new ArrayList<>();
        for (Movie movie : movies) {
            if (movie.isAvailable()) {
                available.add(movie);
            }
        }
        return available;
    }

    /**
     * Searches movies whose title contains the given text (case-insensitive).
     */
    public List<Movie> searchMoviesByTitle(String text) {
        ArrayList<Movie> matches = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return matches;
        }
        String query = text.trim().toLowerCase();
        for (Movie movie : movies) {
            if (movie.getTitle().toLowerCase().contains(query)) {
                matches.add(movie);
            }
        }
        return matches;
    }

    /**
     * Registers a new customer after checking for duplicate IDs.
     */
    public void registerCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (findCustomerById(customer.getId()) != null) {
            throw new IllegalArgumentException("Customer ID already exists: " + customer.getId());
        }
        customers.add(customer);
    }

    /**
     * Finds a customer by ID, or returns null if not found.
     */
    public Customer findCustomerById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String targetId = id.trim();
        for (Customer customer : customers) {
            if (customer.getId().equalsIgnoreCase(targetId)) {
                return customer;
            }
        }
        return null;
    }

    /**
     * Deactivates a customer by ID if they have no active rentals.
     */
    public void deactivateCustomer(String id) {
        Customer customer = findCustomerById(id);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found: " + id);
        }
        customer.deactivate();
    }

    /**
     * Registers a new employee after checking for duplicate IDs.
     */
    public void registerEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        if (findEmployeeById(employee.getId()) != null) {
            throw new IllegalArgumentException("Employee ID already exists: " + employee.getId());
        }
        employees.add(employee);
    }

    /**
     * Finds an employee by ID, or returns null if not found.
     */
    public Employee findEmployeeById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String targetId = id.trim();
        for (Employee employee : employees) {
            if (employee.getId().equalsIgnoreCase(targetId)) {
                return employee;
            }
        }
        return null;
    }

    /**
     * Deactivates an employee by ID.
     */
    public void deactivateEmployee(String id) {
        Employee employee = findEmployeeById(id);
        if (employee == null) {
            throw new IllegalArgumentException("Employee not found: " + id);
        }
        employee.deactivate();
    }

    /**
     * Validates all preconditions before creating an active rental and marking copies as rented.
     */
    public Rental createRental(Customer customer, Employee employee, List<MovieCopy> copies, int days) {
        validateRentalRequest(customer, employee, copies, days);

        ArrayList<RentalItem> items = new ArrayList<>();
        for (MovieCopy copy : copies) {
            items.add(new RentalItem(copy, days));
        }

        String rentalId = String.format("R-%04d", rentals.size() + 1);
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(days);
        Rental rental = new Rental(rentalId, customer, employee, today, dueDate, items);

        for (MovieCopy copy : copies) {
            copy.markAsRented();
        }
        customer.addRental(rental);
        rentals.add(rental);
        return rental;
    }

    /**
     * Registers the return of an active rental and returns any late fees incurred.
     */
    public double returnRental(String rentalId, LocalDate returnDate) {
        Rental rental = findRentalById(rentalId);
        if (rental == null) {
            throw new IllegalArgumentException("Rental not found: " + rentalId);
        }
        rental.registerReturn(returnDate);
        return rental.calculateLateFees(returnDate);
    }

    /**
     * Cancels an active rental with the given reason and releases its copies.
     */
    public void cancelRental(String rentalId, String reason) {
        Rental rental = findRentalById(rentalId);
        if (rental == null) {
            throw new IllegalArgumentException("Rental not found: " + rentalId);
        }
        rental.cancel(reason);
    }

    /**
     * Finds a rental by ID, or returns null if not found.
     */
    public Rental findRentalById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String targetId = id.trim();
        for (Rental rental : rentals) {
            if (rental.getId().equalsIgnoreCase(targetId)) {
                return rental;
            }
        }
        return null;
    }

    /**
     * Creates and attaches a payment to the specified rental.
     */
    public void registerPayment(String rentalId, double amount, PaymentType type, PaymentMethod method) {
        Rental rental = findRentalById(rentalId);
        if (rental == null) {
            throw new IllegalArgumentException("Rental not found: " + rentalId);
        }
        String paymentId = String.format("P-%04d", rental.getPayments().size() + 1);
        Payment payment = new Payment(paymentId, amount, LocalDate.now(), type, method);
        rental.addPayment(payment);
    }

    /**
     * Returns all active rentals that are overdue on the given date.
     */
    public List<Rental> getOverdueRentals(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Reference date cannot be null.");
        }
        ArrayList<Rental> overdue = new ArrayList<>();
        for (Rental rental : rentals) {
            if (rental.isOverdue(today)) {
                overdue.add(rental);
            }
        }
        return overdue;
    }

    /**
     * Calculates total income across all non-cancelled rentals.
     */
    public double calculateTotalIncome() {
        double totalIncome = 0.0;
        for (Rental rental : rentals) {
            if (rental.getStatus() == RentalStatus.CANCELLED) {
                continue;
            }
            for (Payment payment : rental.getPayments()) {
                totalIncome += payment.getAmount();
            }
        }
        return totalIncome;
    }

    /**
     * Recommends up to 5 available movies based on the customer's favorite categories
     * and the most rented movies in the store.
     */
    public List<Movie> recommendMovies(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        ArrayList<Movie> recommendations = new ArrayList<>();
        List<Category> favoriteCategories = customer.getRentedCategories();

        for (Category category : favoriteCategories) {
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
            for (Movie movie : popularMovies) {
                if (recommendations.size() >= MAX_RECOMMENDATIONS) {
                    break;
                }
                if (!hasCustomerRentedMovie(customer, movie) && !containsMovie(recommendations, movie)) {
                    recommendations.add(movie);
                }
            }
        }

        if (recommendations.size() < MAX_RECOMMENDATIONS) {
            ArrayList<Movie> popularMovies = getAvailableMoviesByPopularity();
            for (Movie movie : popularMovies) {
                if (recommendations.size() >= MAX_RECOMMENDATIONS) {
                    break;
                }
                if (!containsMovie(recommendations, movie)) {
                    recommendations.add(movie);
                }
            }
        }
        return recommendations;
    }

    /**
     * Returns the store name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a defensive copy of all registered categories.
     */
    public List<Category> getCategories() {
        return new ArrayList<>(categories);
    }

    /**
     * Returns a defensive copy of all registered movies.
     */
    public List<Movie> getMovies() {
        return new ArrayList<>(movies);
    }

    /**
     * Returns a defensive copy of all registered customers.
     */
    public List<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }

    /**
     * Returns a defensive copy of all registered employees.
     */
    public List<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }

    /**
     * Returns a defensive copy of all recorded rentals.
     */
    public List<Rental> getRentals() {
        return new ArrayList<>(rentals);
    }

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
            MovieCopy copy = copies.get(index);
            if (copy == null) {
                throw new IllegalArgumentException("Selected copy list cannot contain null.");
            }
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

    private boolean hasCustomerRentedMovie(Customer customer, Movie targetMovie) {
        for (Rental rental : customer.getRentalHistory()) {
            if (rental.getStatus() == RentalStatus.CANCELLED) {
                continue;
            }
            for (RentalItem item : rental.getItems()) {
                if (item.getMovie().getId().equalsIgnoreCase(targetMovie.getId())) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean containsMovie(List<Movie> list, Movie targetMovie) {
        for (Movie movie : list) {
            if (movie.getId().equalsIgnoreCase(targetMovie.getId())) {
                return true;
            }
        }
        return false;
    }

    private ArrayList<Movie> getAvailableMoviesByPopularity() {
        ArrayList<Movie> candidates = new ArrayList<>();
        ArrayList<Integer> counts = new ArrayList<>();

        for (Movie movie : movies) {
            if (movie.isAvailable()) {
                candidates.add(movie);
                counts.add(countMovieRentals(movie));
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

    private int countMovieRentals(Movie targetMovie) {
        int rentalCount = 0;
        for (Rental rental : rentals) {
            if (rental.getStatus() == RentalStatus.CANCELLED) {
                continue;
            }
            for (RentalItem item : rental.getItems()) {
                if (item.getMovie().getId().equalsIgnoreCase(targetMovie.getId())) {
                    rentalCount++;
                }
            }
        }
        return rentalCount;
    }
}
