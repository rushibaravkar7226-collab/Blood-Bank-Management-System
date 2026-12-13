import java.util.*;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final BloodBankService SERVICE = new BloodBankService();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("      BLOOD BANK MANAGEMENT SYSTEM");
        System.out.println("========================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> registerDonor();
                case 2 -> viewDonors();
                case 3 -> searchDonors();
                case 4 -> addBloodToInventory();
                case 5 -> viewInventory();
                case 6 -> submitBloodRequest();
                case 7 -> viewRequests();
                case 8 -> fulfillRequest();
                case 0 -> {
                    running = false;
                    System.out.println("Thank you for using the system. Records have been saved.");
                }
                default -> System.out.println("Invalid option. Please choose from the menu.");
            }
            System.out.println();
        }
        SCANNER.close();
    }

    private static void printMenu() {
        System.out.println("1. Register donor");
        System.out.println("2. View all donors");
        System.out.println("3. Search donors by blood group");
        System.out.println("4. Add units to blood inventory");
        System.out.println("5. View blood inventory");
        System.out.println("6. Submit blood request");
        System.out.println("7. View blood requests");
        System.out.println("8. Fulfil a pending request");
        System.out.println("0. Exit");
    }

    private static void registerDonor() {
        System.out.println("\n--- Donor Registration ---");
        String name = readText("Donor name: ");
        int age = readInt("Age (18-65 for this demo): ");
        String group = readText("Blood group (A+, A-, B+, B-, AB+, AB-, O+, O-): ").toUpperCase(Locale.ROOT);
        String phone = readText("Phone number (10-15 digits): ");
        String city = readText("City: ");

        if (SERVICE.addDonor(name, age, group, phone, city)) {
            System.out.println("Donor registered successfully. Donor ID: " + (SERVICE.nextDonorId() - 1));
        } else {
            System.out.println("Donor was not registered. Check that fields are valid.");
            System.out.println("This demo requires age 18-65 and a phone number with 10-15 digits.");
        }
    }

    private static void viewDonors() {
        System.out.println("\n--- Registered Donors ---");
        List<Donor> donors = SERVICE.getDonors();
        if (donors.isEmpty()) {
            System.out.println("No donors registered yet.");
            return;
        }
        for (Donor donor : donors) System.out.println(donor);
    }

    private static void searchDonors() {
        String group = readText("Enter blood group to search: ").toUpperCase(Locale.ROOT);
        if (!SERVICE.isValidBloodGroup(group)) {
            System.out.println("Invalid blood group.");
            return;
        }
        List<Donor> matches = SERVICE.searchDonorsByBloodGroup(group);
        if (matches.isEmpty()) {
            System.out.println("No registered donors found for " + group + ".");
        } else {
            System.out.println("--- Matching Donors ---");
            for (Donor donor : matches) System.out.println(donor);
        }
    }

    private static void addBloodToInventory() {
        System.out.println("\n--- Add to Inventory ---");
        String group = readText("Blood group: ").toUpperCase(Locale.ROOT);
        int units = readInt("Units to add: ");
        if (SERVICE.addInventory(group, units)) {
            System.out.println("Inventory updated.");
        } else {
            System.out.println("Could not update inventory. Check blood group and ensure units are positive.");
        }
    }

    private static void viewInventory() {
        System.out.println("\n--- Blood Inventory (demo units) ---");
        for (Map.Entry<String, Integer> entry : SERVICE.getInventory().entrySet()) {
            System.out.printf("%-4s : %d unit(s)%n", entry.getKey(), entry.getValue());
        }
        System.out.println("Note: this is a learning demo, not a clinical inventory system.");
    }

    private static void submitBloodRequest() {
        System.out.println("\n--- Submit Blood Request ---");
        String patient = readText("Patient name/reference: ");
        String group = readText("Required blood group: ").toUpperCase(Locale.ROOT);
        int units = readInt("Units requested: ");
        String hospital = readText("Hospital: ");

        if (SERVICE.submitRequest(patient, group, units, hospital)) {
            System.out.println("Request submitted with PENDING status.");
        } else {
            System.out.println("Request not saved. Check all fields and use a valid blood group and positive units.");
        }
    }

    private static void viewRequests() {
        System.out.println("\n--- Blood Requests ---");
        List<BloodRequest> requests = SERVICE.getRequests();
        if (requests.isEmpty()) {
            System.out.println("No blood requests yet.");
            return;
        }
        for (BloodRequest request : requests) System.out.println(request);
    }

    private static void fulfillRequest() {
        int id = readInt("Enter pending request ID to fulfil: ");
        if (SERVICE.fulfillRequest(id)) {
            System.out.println("Request fulfilled and inventory reduced.");
        } else {
            System.out.println("Request could not be fulfilled. Check the ID, status, and available inventory.");
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }
}
