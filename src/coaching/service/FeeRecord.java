
package coaching.service;

import java.io.Serializable;

public class FeeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private String studentId;
    private String packageName;
    private double totalFee;
    private double amountPaid;

    public FeeRecord(String studentId, String packageName,
                     double totalFee, double amountPaid) {

        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Student ID cannot be empty");
        }

        if (packageName == null || packageName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Package name cannot be empty");
        }

        if (totalFee < 0 || amountPaid < 0 ||
                amountPaid > totalFee) {
            throw new IllegalArgumentException(
                    "Invalid fee amount");
        }

        this.studentId = studentId.trim();
        this.packageName = packageName;
        this.totalFee = totalFee;
        this.amountPaid = amountPaid;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getPackageName() {
        return packageName;
    }

    public double getTotalFee() {
        return totalFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public double getBalance() {
        return totalFee - amountPaid;
    }

    public void makePayment(double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Payment must be greater than zero");
        }

        if (amount > getBalance()) {
            throw new IllegalArgumentException(
                    "Payment exceeds outstanding balance");
        }

        amountPaid += amount;
    }

    public void displayFeeDetails() {

        System.out.println("Student ID: " + studentId);
        System.out.println("Package: " + packageName);
        System.out.println("Total Fee: ₹" + totalFee);
        System.out.println("Amount Paid: ₹" + amountPaid);
        System.out.println("Balance: ₹" + getBalance());
    }
}
