import java.io.*;
import java.nio.file.*;
import java.util.*;

public class BloodBankService {
    private final List<Donor> donors;
    private final Map<String, Integer> inventory;
    private final List<BloodRequest> requests;

    private final Path dataDirectory = Paths.get("data");
    private final Path donorsFile = dataDirectory.resolve("donors.dat");
    private final Path inventoryFile = dataDirectory.resolve("inventory.dat");
    private final Path requestsFile = dataDirectory.resolve("requests.dat");

    private static final List<String> BLOOD_GROUPS =
            Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

    public BloodBankService() {
        createDataDirectory();
        donors = loadObject(donorsFile, ArrayList.class, new ArrayList<Donor>());
        inventory = loadObject(inventoryFile, HashMap.class, createEmptyInventory());
        requests = loadObject(requestsFile, ArrayList.class, new ArrayList<BloodRequest>());
        for (String group : BLOOD_GROUPS) inventory.putIfAbsent(group, 0);
    }

    private Map<String, Integer> createEmptyInventory() {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String group : BLOOD_GROUPS) map.put(group, 0);
        return map;
    }

    private void createDataDirectory() {
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create data directory: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T loadObject(Path path, Class<?> expectedType, T defaultValue) {
        if (!Files.exists(path)) return defaultValue;
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(path))) {
            Object object = input.readObject();
            if (expectedType.isInstance(object)) return (T) object;
            System.out.println("Warning: unexpected data format in " + path + ". Starting with empty data.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Warning: couldn't read " + path + ". Starting with empty data.");
        }
        return defaultValue;
    }

    private void saveObject(Path path, Object object) {
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(path))) {
            output.writeObject(object);
        } catch (IOException e) {
            System.out.println("Error saving " + path + ": " + e.getMessage());
        }
    }

    private void saveAll() {
        saveObject(donorsFile, donors);
        saveObject(inventoryFile, inventory);
        saveObject(requestsFile, requests);
    }

    public static List<String> getBloodGroups() {
        return Collections.unmodifiableList(BLOOD_GROUPS);
    }

    public int nextDonorId() {
        return donors.stream().mapToInt(Donor::getId).max().orElse(100) + 1;
    }

    public boolean addDonor(String name, int age, String bloodGroup, String phone, String city) {
        if (name == null || name.trim().isEmpty() || city == null || city.trim().isEmpty()) return false;
        if (age < 18 || age > 65) return false;
        if (!isValidBloodGroup(bloodGroup)) return false;
        if (phone == null || !phone.matches("[0-9]{10,15}")) return false;

        Donor donor = new Donor(nextDonorId(), name.trim(), age, bloodGroup.toUpperCase(Locale.ROOT),
                phone, city.trim());
        donors.add(donor);
        saveAll();
        return true;
    }

    public List<Donor> getDonors() {
        return Collections.unmodifiableList(donors);
    }

    public List<Donor> searchDonorsByBloodGroup(String group) {
        String normalized = group.toUpperCase(Locale.ROOT);
        List<Donor> result = new ArrayList<>();
        for (Donor donor : donors) {
            if (donor.getBloodGroup().equals(normalized)) result.add(donor);
        }
        return result;
    }

    public boolean isValidBloodGroup(String group) {
        return group != null && BLOOD_GROUPS.contains(group.trim().toUpperCase(Locale.ROOT));
    }

    public boolean addInventory(String group, int units) {
        if (!isValidBloodGroup(group) || units <= 0) return false;
        String normalized = group.toUpperCase(Locale.ROOT);
        inventory.put(normalized, inventory.getOrDefault(normalized, 0) + units);
        saveAll();
        return true;
    }

    public Map<String, Integer> getInventory() {
        return Collections.unmodifiableMap(inventory);
    }

    public boolean submitRequest(String patientName, String group, int units, String hospital) {
        if (patientName == null || patientName.trim().isEmpty()
                || hospital == null || hospital.trim().isEmpty()
                || !isValidBloodGroup(group) || units <= 0) return false;

        int nextId = requests.stream().mapToInt(BloodRequest::getRequestId).max().orElse(0) + 1;
        requests.add(new BloodRequest(nextId, patientName.trim(), group, units, hospital.trim()));
        saveAll();
        return true;
    }

    public List<BloodRequest> getRequests() {
        return Collections.unmodifiableList(requests);
    }

    public boolean fulfillRequest(int requestId) {
        for (BloodRequest request : requests) {
            if (request.getRequestId() == requestId && "PENDING".equals(request.getStatus())) {
                String group = request.getBloodGroup();
                int available = inventory.getOrDefault(group, 0);
                if (available < request.getUnits()) return false;
                inventory.put(group, available - request.getUnits());
                request.setStatus("FULFILLED");
                saveAll();
                return true;
            }
        }
        return false;
    }
}
