
package coaching.model;

import java.io.Serializable;

public abstract class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String id;
    protected String name;
    protected String phone;

    public static final String INSTITUTE_NAME =
            "Bright Future Science Academy";

    // Constructor for student IDs
    public Person(String id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    // Constructor for numeric teacher IDs
    public Person(int id, String name, String phone) {
        this(String.valueOf(id), name, phone);
    }

    public abstract void displayDetails();

    public void displayInfo() {
        System.out.println("Name: " + name);
    }

    public void displayInfo(boolean showPhone) {
        System.out.println("Name: " + name);

        if (showPhone) {
            System.out.println("Phone: " + phone);
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
