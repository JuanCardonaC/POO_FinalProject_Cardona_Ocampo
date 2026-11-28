package ui;

import domain.Customer;
import domain.Employee;
import domain.Rental;
import domain.Store;
import java.util.List;

/**
 * Console menus for managing customers and employees.
 */
public class PeopleMenu {
    private final InputReader input;

    /**
     * Creates the people menu using the shared input reader.
     */
    public PeopleMenu(InputReader input) {
        this.input = input;
    }

    /**
     * Displays and handles the Customers management submenu.
     */
    public void showCustomersMenu(Store store) {
        while (true) {
            System.out.println("\n--- Customers Menu ---");
            System.out.println("1. Register customer");
            System.out.println("2. List customers");
            System.out.println("3. Find customer by ID (with history)");
            System.out.println("4. Edit phone / email");
            System.out.println("5. Deactivate customer");
            System.out.println("6. Delete customer (no rental history)");
            System.out.println("0. Back");

            int option = input.readInt("Option: ", 0, 6);
            if (option == 0) {
                return;
            }
            try {
                handleCustomerOption(store, option);
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    /**
     * Displays and handles the Employees management submenu.
     */
    public void showEmployeesMenu(Store store) {
        while (true) {
            System.out.println("\n--- Employees Menu ---");
            System.out.println("1. Register employee");
            System.out.println("2. List employees");
            System.out.println("3. Edit position / phone / email");
            System.out.println("4. Deactivate employee");
            System.out.println("0. Back");

            int option = input.readInt("Option: ", 0, 4);
            if (option == 0) {
                return;
            }
            try {
                handleEmployeeOption(store, option);
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void handleCustomerOption(Store store, int option) {
        switch (option) {
            case 1:
                String id = input.readNonEmpty("Customer ID: ");
                String fullName = input.readNonEmpty("Full name: ");
                String phone = input.readNonEmpty("Phone (7-15 digits): ");
                String email = input.readNonEmpty("Email: ");
                store.registerCustomer(new Customer(id, fullName, phone, email));
                System.out.println("Customer registered.");
                break;
            case 2:
                printCustomersTable(store.getCustomers());
                break;
            case 3:
                findCustomerWithHistory(store);
                break;
            case 4:
                editCustomer(store);
                break;
            case 5:
                store.deactivateCustomer(input.readNonEmpty("Customer ID to deactivate: "));
                System.out.println("Customer deactivated.");
                break;
            case 6:
                store.removeCustomer(input.readNonEmpty("Customer ID to delete: "));
                System.out.println("Customer deleted.");
                break;
            default:
                break;
        }
    }

    private void handleEmployeeOption(Store store, int option) {
        switch (option) {
            case 1:
                String id = input.readNonEmpty("Employee ID: ");
                String fullName = input.readNonEmpty("Full name: ");
                String phone = input.readNonEmpty("Phone (7-15 digits): ");
                String email = input.readNonEmpty("Email: ");
                String position = input.readNonEmpty("Position: ");
                store.registerEmployee(new Employee(id, fullName, phone, email, position));
                System.out.println("Employee registered.");
                break;
            case 2:
                printEmployeesTable(store.getEmployees());
                break;
            case 3:
                editEmployee(store);
                break;
            case 4:
                store.deactivateEmployee(input.readNonEmpty("Employee ID to deactivate: "));
                System.out.println("Employee deactivated.");
                break;
            default:
                break;
        }
    }

    private void findCustomerWithHistory(Store store) {
        Customer customer = store.findCustomerById(input.readNonEmpty("Customer ID: "));
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
        System.out.println(customer + " | Phone: " + customer.getPhone()
                + " | Email: " + customer.getEmail() + " | Active: " + customer.isActive());
        List<Rental> history = customer.getRentalHistory();
        if (history.isEmpty()) {
            System.out.println("  No rentals in history.");
            return;
        }
        System.out.println("  Rental history:");
        for (Rental rental : history) {
            System.out.println("   - " + rental + " | Balance: " + String.format("%.0f COP", rental.getBalanceDue()));
        }
    }

    private void editCustomer(Store store) {
        Customer customer = store.findCustomerById(input.readNonEmpty("Customer ID to edit: "));
        if (customer == null) {
            System.out.println("Customer not found.");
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

    private void editEmployee(Store store) {
        Employee employee = store.findEmployeeById(input.readNonEmpty("Employee ID to edit: "));
        if (employee == null) {
            System.out.println("Employee not found.");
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

    private void printCustomersTable(List<Customer> customers) {
        if (customers.isEmpty()) {
            System.out.println("No customers registered.");
            return;
        }
        System.out.printf("%-8s %-20s %-10s %-13s %-22s %-7s %-8s%n",
                "ID", "Full Name", "Role", "Phone", "Email", "Active", "Rentals");
        System.out.println("--------------------------------------------------------------------------------------------");
        for (Customer customer : customers) {
            System.out.printf("%-8s %-20s %-10s %-13s %-22s %-7s %-8d%n",
                    customer.getId(),
                    input.truncate(customer.getFullName(), 20),
                    customer.getRole(),
                    customer.getPhone(),
                    input.truncate(customer.getEmail(), 22),
                    customer.isActive() ? "Yes" : "No",
                    customer.countActiveRentals());
        }
    }

    private void printEmployeesTable(List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("No employees registered.");
            return;
        }
        System.out.printf("%-8s %-20s %-10s %-14s %-13s %-7s%n",
                "ID", "Full Name", "Role", "Position", "Phone", "Active");
        System.out.println("----------------------------------------------------------------------------");
        for (Employee employee : employees) {
            System.out.printf("%-8s %-20s %-10s %-14s %-13s %-7s%n",
                    employee.getId(),
                    input.truncate(employee.getFullName(), 20),
                    employee.getRole(),
                    input.truncate(employee.getPosition(), 14),
                    employee.getPhone(),
                    employee.isActive() ? "Yes" : "No");
        }
    }
}
