
package coaching.model;

public class Teacher extends Person {

    private String subject;
    private double monthlySalary;

    public Teacher(int id, String name, String phone,
                   String subject, double monthlySalary) {

        super(id, name, phone);
        this.subject = subject;
        this.monthlySalary = monthlySalary;
    }

    @Override
    public void displayDetails() {
        System.out.println("Teacher ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Phone: " + phone);
        System.out.println("Subject: " + subject);
        System.out.println("Monthly Salary: ₹" + monthlySalary);
    }

    public double getMonthlySalary() {
        return monthlySalary;
    }

    public String getSubject() {
        return subject;
    }
}
