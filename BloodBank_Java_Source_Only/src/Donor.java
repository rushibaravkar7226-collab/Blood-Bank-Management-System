import java.io.Serializable;

public class Donor implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String name;
    private final int age;
    private final String bloodGroup;
    private final String phone;
    private final String city;

    public Donor(int id, String name, int age, String bloodGroup, String phone, String city) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
        this.city = city;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getBloodGroup() { return bloodGroup; }
    public String getPhone() { return phone; }
    public String getCity() { return city; }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Age: %d | Blood group: %s | Phone: %s | City: %s",
                id, name, age, bloodGroup, phone, city);
    }
}
