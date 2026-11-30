package ui;

import domain.Customer;
import domain.Employee;
import domain.Store;
import java.util.List;

/** Console menu handling customer and employee registration, listing, updates, and deactivation. */
public class PeopleMenu {
    private final InputReader input;

    /** Creates the people menu controller backed by the given input reader. */
    public PeopleMenu(InputReader input) {
        this.input = input;
    }

    /** Displays and dispatches the customer management submenu. */
    public void showCustomersMenu(Store store) {
        String menuText = """

                --- Customers Menu ---
                1. Register customer
                2. List customers
                3. Find customer by ID (with history)
                4. Edit phone / email
                5. Deactivate customer
                6. Delete customer (no rental history)
                0. Back""";
        input.runMenuLoop(menuText, 6, option -> handleCustomerOption(store, option));
    }

    /** Displays and dispatches the employee management submenu. */
    public void showEmployeesMenu(Store store) {
        String menuText = """

                --- Employees Menu ---
                1. Register employee
                2. List employees
                3. Edit position / phone / email
                4. Deactivate employee
                0. Back""";
        input.runMenuLoop(menuText, 4, option -> handleEmployeeOption(store, option));
    }

    /** Routes a selected customer menu option to its handler. */
    private void handleCustomerOption(Store store, int option) {
        switch (option) {
            case 1 -> {
                String id = input.readNonEmpty("Customer ID: ");
                String fullName = input.readNonEmpty("Full name: ");
                String phone = input.readNonEmpty("Phone (7-15 digits): ");
                String email = input.readNonEmpty("Email: ");
                store.registerCustomer(new Customer(id, fullName, phone, email));
                System.out.println("Customer registered.");
            }
            case 2 -> printCustomersTable(store.getCustomers());
            case 3 -> findCustomerWithHistory(store);
            case 4 -> editCustomer(store);
            case 5 -> {
                store.deactivateCustomer(input.readNonEmpty("Customer ID to deactivate: "));
                System.out.println("Customer deactivated.");
            }
            case 6 -> {
                store.removeCustomer(input.readNonEmpty("Customer ID to delete: "));
                System.out.println("Customer deleted.");
            }
            default -> { }
        }
    }

    /** Routes a selected employee menu option to its handler. */
    private void handleEmployeeOption(Store store, int option) {
        switch (option) {
            case 1 -> {
                String id = input.readNonEmpty("Employee ID: ");
                String fullName = input.readNonEmpty("Full name: ");
                String phone = input.readNonEmpty("Phone (7-15 digits): ");
                String email = input.readNonEmpty("Email: ");
                String position = input.readNonEmpty("Position: ");
                store.registerEmployee(new Employee(id, fullName, phone, email, position));
                System.out.println("Employee registered.");
            }
            case 2 -> printEmployeesTable(store.getEmployees());
            case 3 -> editEmployee(store);
            case 4 -> {
                store.deactivateEmployee(input.readNonEmpty("Employee ID to deactivate: "));
                System.out.println("Employee deactivated.");
            }
            default -> { }
        }
    }

    /** Finds a customer by ID and prints their profile alongside rental history. */
    private void findCustomerWithHistory(Store store) {
        Customer customer = input.requireFound(
                store.findCustomerById(input.readNonEmpty("Customer ID: ")), "Customer not found.");
        if (customer == null) {
            return;
        }
        System.out.println(customer + " | Phone: " + customer.getPhone()
                + " | Email: " + customer.getEmail() + " | Active: " + customer.isActive());
        if (!customer.getRentalHistory().isEmpty()) {
            System.out.println("  Rental history:");
        }
        input.printRentalHistoryList(customer);
    }

    /** Updates editable contact fields for an existing customer. */
    private void editCustomer(Store store) {
        Customer customer = input.requireFound(
                store.findCustomerById(input.readNonEmpty("Customer ID to edit: ")), "Customer not found.");
        if (customer == null) {
            return;
        }
        String phone = input.readOptional("New phone (Enter to keep " + customer.getPhone() + "): ");
        String email = input.readOptional("New email (Enter to keep " + customer.getEmail() + "): ");
        if (!phone.isEmpty()) {
            customer.setPhone(phone);
        }
        if (!email.isEmpty()) {
            customer.setEmail(email);
        }
        System.out.println("Customer updated.");
    }

    /** Updates position and contact fields for an existing employee. */
    private void editEmployee(Store store) {
        Employee employee = input.requireFound(
                store.findEmployeeById(input.readNonEmpty("Employee ID to edit: ")), "Employee not found.");
        if (employee == null) {
            return;
        }
        String position = input.readOptional("New position (Enter to keep " + employee.getPosition() + "): ");
        String phone = input.readOptional("New phone (Enter to keep " + employee.getPhone() + "): ");
        String email = input.readOptional("New email (Enter to keep " + employee.getEmail() + "): ");
        if (!position.isEmpty()) {
            employee.setPosition(position);
        }
        if (!phone.isEmpty()) {
            employee.setPhone(phone);
        }
        if (!email.isEmpty()) {
            employee.setEmail(email);
        }
        System.out.println("Employee updated.");
    }

    /** Prints a formatted table of registered customers. */
    private void printCustomersTable(List<Customer> customers) {
        if (customers.isEmpty()) {
            System.out.println("No customers registered.");
            return;
        }
        System.out.printf("%-8s %-20s %-10s %-13s %-22s %-7s %-8s%n",
                "ID", "Full Name", "Role", "Phone", "Email", "Active", "Rentals");
        System.out.println("--------------------------------------------------------------------------------------------");
        for (Customer c : customers) {
            System.out.printf("%-8s %-20s %-10s %-13s %-22s %-7s %-8d%n",
                    c.getId(), input.truncate(c.getFullName(), 20), c.getRole(), c.getPhone(),
                    input.truncate(c.getEmail(), 22), c.isActive() ? "Yes" : "No", c.countActiveRentals());
        }
    }

    /** Prints a formatted table of registered employees. */
    private void printEmployeesTable(List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("No employees registered.");
            return;
        }
        System.out.printf("%-8s %-20s %-10s %-14s %-13s %-7s%n",
                "ID", "Full Name", "Role", "Position", "Phone", "Active");
        System.out.println("----------------------------------------------------------------------------");
        for (Employee e : employees) {
            System.out.printf("%-8s %-20s %-10s %-14s %-13s %-7s%n",
                    e.getId(), input.truncate(e.getFullName(), 20), e.getRole(),
                    input.truncate(e.getPosition(), 14), e.getPhone(), e.isActive() ? "Yes" : "No");
        }
    }
}
