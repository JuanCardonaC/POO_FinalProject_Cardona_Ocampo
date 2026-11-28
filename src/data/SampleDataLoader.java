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

/**
 * Populates a Store with realistic sample data exclusively through public domain methods.
 */
public class SampleDataLoader {

    /**
     * Loads sample categories, movies, copies, employees, customers, and paid rentals into the store.
     */
    public static void load(Store store) {
        Category action = new Category("CAT-01", "Action", "High-energy action and adventure films");
        Category sciFi = new Category("CAT-02", "Sci-Fi", "Science fiction and futuristic stories");
        Category comedy = new Category("CAT-03", "Comedy", "Lighthearted comedies and satires");
        Category drama = new Category("CAT-04", "Drama", "Character-driven dramatic stories");

        store.addCategory(action);
        store.addCategory(sciFi);
        store.addCategory(comedy);
        store.addCategory(drama);

        Movie dune = registerWithCopies(store,
                new NewReleaseMovie("MOV-01", "Dune: Messiah", 2026, 155, action), 3);
        Movie madMax = registerWithCopies(store,
                new RegularMovie("MOV-02", "Mad Max: Fury Road", 2015, 120, action), 2);
        registerWithCopies(store,
                new RegularMovie("MOV-03", "John Wick", 2014, 101, action), 2);
        Movie hailMary = registerWithCopies(store,
                new NewReleaseMovie("MOV-04", "Project Hail Mary", 2026, 148, sciFi), 3);
        Movie interstellar = registerWithCopies(store,
                new RegularMovie("MOV-05", "Interstellar", 2014, 169, sciFi), 2);
        registerWithCopies(store,
                new NewReleaseMovie("MOV-06", "Super Troopers 3", 2026, 104, comedy), 2);
        Movie budapest = registerWithCopies(store,
                new RegularMovie("MOV-07", "The Grand Budapest Hotel", 2014, 99, comedy), 2);
        registerWithCopies(store,
                new NewReleaseMovie("MOV-08", "The Odyssey", 2026, 162, drama), 2);

        Employee employeeOne = new Employee("EMP-01", "Diego Ocampo", "3001112233", "diego@moviestore.com", "Manager");
        Employee employeeTwo = new Employee("EMP-02", "Juan Cardona", "3004445566", "juan@moviestore.com", "Cashier");
        Employee employeeThree = new Employee("EMP-03", "Laura Gomez", "3007778899", "laura@moviestore.com", "Clerk");
        store.registerEmployee(employeeOne);
        store.registerEmployee(employeeTwo);
        store.registerEmployee(employeeThree);

        Customer customerOne = new Customer("CUS-01", "Ana Martinez", "3101234567", "ana@email.com");
        Customer customerTwo = new Customer("CUS-02", "Carlos Perez", "3112345678", "carlos@email.com");
        Customer customerThree = new Customer("CUS-03", "Sofia Ramirez", "3123456789", "sofia@email.com");
        Customer customerFour = new Customer("CUS-04", "Mateo Torres", "3134567890", "mateo@email.com");
        store.registerCustomer(customerOne);
        store.registerCustomer(customerTwo);
        store.registerCustomer(customerThree);
        store.registerCustomer(customerFour);

        ArrayList<MovieCopy> firstCopies = new ArrayList<>();
        firstCopies.add(dune.findCopyByCode("MOV-01-C1"));
        firstCopies.add(interstellar.findCopyByCode("MOV-05-C1"));
        Rental firstRental = store.createRental(customerOne, employeeOne, firstCopies, 2);
        store.registerPayment(firstRental.getId(), firstRental.getBalanceDue(), PaymentType.RENTAL, PaymentMethod.CARD);

        ArrayList<MovieCopy> secondCopies = new ArrayList<>();
        secondCopies.add(madMax.findCopyByCode("MOV-02-C1"));
        Rental secondRental = store.createRental(customerOne, employeeTwo, secondCopies, 5);
        store.registerPayment(secondRental.getId(), secondRental.getBalanceDue(), PaymentType.RENTAL, PaymentMethod.CASH);

        ArrayList<MovieCopy> thirdCopies = new ArrayList<>();
        thirdCopies.add(hailMary.findCopyByCode("MOV-04-C1"));
        thirdCopies.add(budapest.findCopyByCode("MOV-07-C1"));
        Rental thirdRental = store.createRental(customerTwo, employeeThree, thirdCopies, 3);
        store.registerPayment(thirdRental.getId(), thirdRental.getBalanceDue(), PaymentType.RENTAL, PaymentMethod.TRANSFER);
    }

    private static Movie registerWithCopies(Store store, Movie movie, int copyCount) {
        store.registerMovie(movie);
        for (int copyNumber = 1; copyNumber <= copyCount; copyNumber++) {
            movie.addCopy(movie.getId() + "-C" + copyNumber);
        }
        return movie;
    }
}
