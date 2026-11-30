package data;

import domain.Category;
import domain.Customer;
import domain.Employee;
import domain.Movie;
import domain.MovieCopy;
import domain.NewReleaseMovie;
import domain.PaymentMethod;
import domain.PaymentType;
import domain.RegularMovie;
import domain.Rental;
import domain.Store;
import java.util.ArrayList;

/** Populates a Store instance with initial categories, movies, people, and sample rentals. */
public class SampleDataLoader {

    /** Loads a predefined catalog, staff, customers, and paid sample rentals into the store. */
    public static void load(Store store) {
        Category action = new Category("CAT-01", "Action", "High-energy action and adventure films");
        Category sciFi = new Category("CAT-02", "Sci-Fi", "Science fiction and futuristic stories");
        Category comedy = new Category("CAT-03", "Comedy", "Lighthearted comedies and satires");
        Category drama = new Category("CAT-04", "Drama", "Character-driven dramatic stories");
        store.addCategory(action);
        store.addCategory(sciFi);
        store.addCategory(comedy);
        store.addCategory(drama);

        Movie dune = registerWithCopies(store, new NewReleaseMovie("MOV-01", "Dune: Messiah", 2026, 155, action), 3);
        Movie madMax = registerWithCopies(store, new RegularMovie("MOV-02", "Mad Max: Fury Road", 2015, 120, action), 2);
        registerWithCopies(store, new RegularMovie("MOV-03", "John Wick", 2014, 101, action), 2);
        Movie hailMary = registerWithCopies(store, new NewReleaseMovie("MOV-04", "Project Hail Mary", 2026, 148, sciFi), 3);
        Movie interstellar = registerWithCopies(store, new RegularMovie("MOV-05", "Interstellar", 2014, 169, sciFi), 2);
        registerWithCopies(store, new NewReleaseMovie("MOV-06", "Super Troopers 3", 2026, 104, comedy), 2);
        Movie budapest = registerWithCopies(store, new RegularMovie("MOV-07", "The Grand Budapest Hotel", 2014, 99, comedy), 2);
        registerWithCopies(store, new NewReleaseMovie("MOV-08", "The Odyssey", 2026, 162, drama), 2);

        Employee emp1 = new Employee("EMP-01", "Diego Ocampo", "3001112233", "diego@moviestore.com", "Manager");
        Employee emp2 = new Employee("EMP-02", "Juan Cardona", "3004445566", "juan@moviestore.com", "Cashier");
        Employee emp3 = new Employee("EMP-03", "Laura Gomez", "3007778899", "laura@moviestore.com", "Clerk");
        store.registerEmployee(emp1);
        store.registerEmployee(emp2);
        store.registerEmployee(emp3);

        Customer cus1 = new Customer("CUS-01", "Ana Martinez", "3101234567", "ana@email.com");
        Customer cus2 = new Customer("CUS-02", "Carlos Perez", "3112345678", "carlos@email.com");
        store.registerCustomer(cus1);
        store.registerCustomer(cus2);
        store.registerCustomer(new Customer("CUS-03", "Sofia Ramirez", "3123456789", "sofia@email.com"));
        store.registerCustomer(new Customer("CUS-04", "Mateo Torres", "3134567890", "mateo@email.com"));

        addSampleRental(store, cus1, emp1, 2, PaymentMethod.CARD,
                dune.findCopyByCode("MOV-01-C1"), interstellar.findCopyByCode("MOV-05-C1"));
        addSampleRental(store, cus1, emp2, 5, PaymentMethod.CASH, madMax.findCopyByCode("MOV-02-C1"));
        addSampleRental(store, cus2, emp3, 3, PaymentMethod.TRANSFER,
                hailMary.findCopyByCode("MOV-04-C1"), budapest.findCopyByCode("MOV-07-C1"));
    }

    /** Registers a movie in the store and creates the specified number of numbered copies. */
    private static Movie registerWithCopies(Store store, Movie movie, int copyCount) {
        store.registerMovie(movie);
        for (int i = 1; i <= copyCount; i++) {
            movie.addCopy(movie.getId() + "-C" + i);
        }
        return movie;
    }

    /** Creates and pays a sample rental using an ArrayList of selected physical copies. */
    private static void addSampleRental(Store store, Customer customer, Employee employee, int days,
            PaymentMethod method, MovieCopy... copies) {
        ArrayList<MovieCopy> list = new ArrayList<>();
        for (MovieCopy copy : copies) {
            list.add(copy);
        }
        Rental rental = store.createRental(customer, employee, list, days);
        store.registerPayment(rental.getId(), rental.getBalanceDue(), PaymentType.RENTAL, method);
    }
}
