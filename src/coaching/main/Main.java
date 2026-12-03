
package coaching.main;

import coaching.model.*;
import coaching.service.*;

import java.sql.SQLException;
import java.util.*;


public class Main {

    private static final Scanner sc = new Scanner(System.in);

    private static final StudentService studentService =
            new StudentService();
    private static final TeacherService teacherService =
        new TeacherService();

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n===== BRIGHT FUTURE SCIENCE ACADEMY =====");
System.out.println("1. Register Student");
System.out.println("2. Fee Management");
System.out.println("3. View All Students");
System.out.println("4. Search Student by ID");
System.out.println("5. Fee Details and Payment History");
System.out.println("6. Student Attendance");
System.out.println("7. Teacher Management");
System.out.println("8. Generate Monthly Payroll");
System.out.println("9. Exit");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    registerStudent();
                    break;

                case 2:
                    manageFeePayment();
                    break;

                case 3:
                    displayAllStudents();
                    break;

                case 4:
                    searchStudent();
                    break;
case 5:
    displayFeeDetailsAndPaymentHistory();
    break;
    case 6:
    manageAttendance();
    break;
case 7:
    manageTeachers();
    break;

case 8:
    generatePayroll();
    break;

case 9:
    System.out.println("Exiting application...");
    sc.close();
    return;
            }
        }
    }

    // ==========================================
    // STUDENT REGISTRATION
    // ==========================================

    private static void registerStudent() {

        System.out.println("\n===== STUDENT REGISTRATION =====");

        String id = readText("Enter Student ID: ");
        String name = readText("Enter Student Name: ");
        int age = readInt("Enter Student Age: ");
        String phone = readText("Enter Phone Number: ");
        String email = readText("Enter Email Address: ");
        String school = readText("Enter School Name: ");

        if (id.isEmpty() || name.isEmpty() ||
                phone.isEmpty() || school.isEmpty()) {

            System.out.println("All student details are required.");
            return;
        }

        System.out.println("\nAvailable Classes:");
        System.out.println("8, 9, 10 = Foundation");
        System.out.println("11, 12 = Senior Science");

        System.out.println("Enter classes separated by commas.");
        System.out.println("Example: 8,9,10 or 11,12");

        Set<Integer> selectedClasses;

        try {
            selectedClasses = readClasses();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        boolean foundation =
                selectedClasses.contains(8) ||
                selectedClasses.contains(9) ||
                selectedClasses.contains(10);

        boolean senior =
                selectedClasses.contains(11) ||
                selectedClasses.contains(12);

        // BOARD SELECTION

        Board board;

        if (foundation) {

            System.out.println("\nSelect Board:");
            System.out.println("1. SSC");
            System.out.println("2. CBSE");

            int boardChoice = readInt("Enter choice: ");

            if (boardChoice == 1) {
                board = Board.SSC;
            } else if (boardChoice == 2) {
                board = Board.CBSE;
            } else {
                System.out.println("Invalid board selection.");
                return;
            }

        } else {

            board = Board.HSC;
            System.out.println("Board automatically assigned: HSC");
        }

        // COURSE SELECTION

        Set<CourseType> selectedCourses =
                EnumSet.noneOf(CourseType.class);

        if (foundation) {

            System.out.println("\nFoundation Courses:");
            System.out.println("1. JEE Foundation");
            System.out.println("2. NEET Foundation");
            System.out.println("3. Both JEE and NEET Foundation");

            int courseChoice = readInt("Select course: ");

            switch (courseChoice) {

                case 1:
                    selectedCourses.add(CourseType.JEE_FOUNDATION);
                    break;

                case 2:
                    selectedCourses.add(CourseType.NEET_FOUNDATION);
                    break;

                case 3:
                    selectedCourses.add(CourseType.JEE_FOUNDATION);
                    selectedCourses.add(CourseType.NEET_FOUNDATION);
                    break;

                default:
                    System.out.println("Invalid course selection.");
                    return;
            }
        }

        if (senior) {

            selectedCourses.add(CourseType.REGULAR_SCIENCE);

            System.out.println("\nAdditional Competitive Courses:");
            System.out.println("0. Science Coaching Only");
            System.out.println("1. JEE");
            System.out.println("2. NEET");
            System.out.println("3. MHT-CET");
            System.out.println("4. JEE + NEET");
            System.out.println("5. JEE + MHT-CET");
            System.out.println("6. NEET + MHT-CET");
            System.out.println("7. JEE + NEET + MHT-CET");

            int courseChoice = readInt("Select course: ");

            switch (courseChoice) {

                case 0:
                    break;

                case 1:
                    selectedCourses.add(CourseType.JEE);
                    break;

                case 2:
                    selectedCourses.add(CourseType.NEET);
                    break;

                case 3:
                    selectedCourses.add(CourseType.MHT_CET);
                    break;

                case 4:
                    selectedCourses.add(CourseType.JEE);
                    selectedCourses.add(CourseType.NEET);
                    break;

                case 5:
                    selectedCourses.add(CourseType.JEE);
                    selectedCourses.add(CourseType.MHT_CET);
                    break;

                case 6:
                    selectedCourses.add(CourseType.NEET);
                    selectedCourses.add(CourseType.MHT_CET);
                    break;

                case 7:
                    selectedCourses.add(CourseType.JEE);
                    selectedCourses.add(CourseType.NEET);
                    selectedCourses.add(CourseType.MHT_CET);
                    break;

                default:
                    System.out.println("Invalid course selection.");
                    return;
            }
        }

        try {

            // CREATE STUDENT OBJECT

            Student student = new Student(
                    id,
                    name,
                    phone,
                    selectedClasses,
                    board,
                    school
            );

            for (CourseType course : selectedCourses) {
                student.enrollCourse(course);
            }

            // FEE CALCULATION

            int baseFee = FeeCalculator.calculateFee(
                    selectedClasses,
                    selectedCourses
            );

            System.out.println("\n========== FEE DETAILS ==========");
            System.out.println("Selected Classes: " + selectedClasses);
            System.out.println("Selected Courses: " + selectedCourses);
            System.out.println("Board: " + board);
            System.out.println("Original Fee: ₹" + baseFee);

            double discountPercentage = readDouble(
                    "Enter discount percentage (0-100): "
            );

            if (discountPercentage < 0 ||
                    discountPercentage > 100) {

                System.out.println(
                        "Discount must be between 0 and 100.");
                return;
            }

            int finalFee = FeeCalculator.applyDiscount(
                    baseFee,
                    discountPercentage
            );

            double discountAmount =
                    baseFee * discountPercentage / 100.0;

            System.out.println("\n========== PAYMENT SUMMARY ==========");
            System.out.println("Original Fee: ₹" + baseFee);
            System.out.println("Discount: " + discountPercentage + "%");
            System.out.println("Discount Amount: ₹" + discountAmount);
            System.out.println("Final Fee: ₹" + finalFee);

            double initialPayment = readDouble(
                    "Enter initial payment amount: ₹"
            );

            if (initialPayment < 0 ||
                    initialPayment > finalFee) {

                System.out.println("Invalid payment amount.");
                return;
            }

            String paymentMode = "";

            if (initialPayment > 0) {

                System.out.println("\nPayment Modes:");
                System.out.println("1. Cash");
                System.out.println("2. UPI");
                System.out.println("3. Online");

                int paymentChoice =
                        readInt("Select payment mode: ");

                switch (paymentChoice) {

                    case 1:
                        paymentMode = "Cash";
                        break;

                    case 2:
                        paymentMode = "UPI";
                        break;

                    case 3:
                        paymentMode = "Online";
                        break;

                    default:
                        System.out.println(
                                "Invalid payment mode.");
                        return;
                }
            }

            String packageName =
                    "Classes " + selectedClasses +
                    " - " + selectedCourses;

            System.out.println("\nSaving student information...");

            // SAVE USING JDBC

            int feeId = studentService.registerStudent(
                    student,
                    age,
                    email,
                    baseFee,
                    discountPercentage,
                    finalFee,
                    initialPayment,
                    paymentMode
            );

            System.out.println("\n====================================");
            System.out.println("STUDENT REGISTERED SUCCESSFULLY!");
            System.out.println("====================================");

            student.displayDetails();

            System.out.println("\nFee ID: " + feeId);
            System.out.println("Package: " + packageName);
            System.out.println("Original Fee: ₹" + baseFee);
            System.out.println("Final Fee: ₹" + finalFee);
            System.out.println("Amount Paid: ₹" + initialPayment);
            System.out.println(
                    "Outstanding Balance: ₹" +
                    (finalFee - initialPayment)
            );

            System.out.println(
                    "\nStudent details saved to MariaDB."
            );

        } catch (IllegalArgumentException e) {

            System.out.println("Registration Error: " + e.getMessage());

        } catch (SQLException e) {

            System.out.println(
                    "Database Error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // ==========================================
    // FEE MANAGEMENT
    // ==========================================

    private static void manageFeePayment() {

        System.out.println("\n===== FEE MANAGEMENT =====");

        String studentId = readText("Enter Student ID: ");

        double amount = readDouble(
                "Enter payment amount: ₹"
        );

        if (amount <= 0) {
            System.out.println(
                    "Payment must be greater than zero.");
            return;
        }

        System.out.println("\nPayment Modes:");
        System.out.println("1. Cash");
        System.out.println("2. UPI");
        System.out.println("3. Online");

        int choice = readInt("Select payment mode: ");

        String paymentMode;

        switch (choice) {

            case 1:
                paymentMode = "Cash";
                break;

            case 2:
                paymentMode = "UPI";
                break;

            case 3:
                paymentMode = "Online";
                break;

            default:
                System.out.println("Invalid payment mode.");
                return;
        }

        try {

            studentService.recordFeePayment(
                    studentId,
                    amount,
                    paymentMode
            );

            System.out.println(
                    "Fee payment successfully recorded!"
            );

        } catch (IllegalArgumentException e) {

            System.out.println("Payment Error: " + e.getMessage());

        } catch (SQLException e) {

            System.out.println(
                    "Database Error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // ==========================================
    // CLASS SELECTION
    // ==========================================

    private static Set<Integer> readClasses() {

        String input = readText("Enter classes: ");

        Set<Integer> classes = new TreeSet<>();

        try {

            String[] values = input.split(",");

            for (String value : values) {

                int standard =
                        Integer.parseInt(value.trim());

                if (standard < 8 || standard > 12) {
                    throw new IllegalArgumentException(
                            "Only Classes 8-12 are allowed.");
                }

                classes.add(standard);
            }

            if (classes.isEmpty()) {
                throw new IllegalArgumentException(
                        "Select at least one class.");
            }

            boolean foundation =
                    classes.contains(8) ||
                    classes.contains(9) ||
                    classes.contains(10);

            boolean senior =
                    classes.contains(11) ||
                    classes.contains(12);

            if (foundation && senior) {
                throw new IllegalArgumentException(
                        "Foundation and senior classes cannot be combined.");
            }

            return classes;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Enter class numbers separated by commas.");
        }
    }

    // ==========================================
    // INPUT METHODS
    // ==========================================

    private static int readInt(String message) {

        while (true) {

            try {

                System.out.print(message);

                return Integer.parseInt(
                        sc.nextLine().trim()
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number.");
            }
        }
    }

    private static double readDouble(String message) {

        while (true) {

            try {

                System.out.print(message);

                double value = Double.parseDouble(
                        sc.nextLine().trim()
                );

                if (Double.isNaN(value) ||
                        Double.isInfinite(value)) {

                    System.out.println(
                            "Enter a valid numeric value.");
                    continue;
                }

                return value;

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid amount.");
            }
        }
    }

    private static String readText(String message) {

        System.out.print(message);

        return sc.nextLine().trim();
    }
    private static void displayAllStudents() {

    System.out.println("\n===== ALL REGISTERED STUDENTS =====");

    try {

        studentService.displayAllStudents();

    } catch (SQLException e) {

        System.out.println("Unable to retrieve students.");
        System.out.println("Database Error: " + e.getMessage());
    }
}
private static void searchStudent() {

    System.out.print("Enter Student ID: ");
    String studentId = sc.nextLine().trim();

    try {
        studentService.searchStudentById(studentId);

    } catch (SQLException e) {
        System.out.println("Database Error: " + e.getMessage());
    }
}

private static void displayFeeDetailsAndPaymentHistory() {

    System.out.println("\n===== FEE DETAILS AND PAYMENT HISTORY =====");

    String studentId = readText("Enter Student ID: ");

    try {

        studentService.displayFeeDetailsAndPaymentHistory(studentId);

    } catch (SQLException e) {

        System.out.println("Database Error: " + e.getMessage());
    }
}

private static void manageAttendance() {

    System.out.println("\n===== STUDENT ATTENDANCE =====");
    System.out.println("1. Mark Attendance");
    System.out.println("2. View Attendance History");

    int choice = readInt("Enter choice: ");

    String studentId = readText("Enter Student ID: ");

    try {

        if (choice == 1) {

            String date = readText(
                    "Enter date (YYYY-MM-DD): ");

            System.out.println("1. Present");
            System.out.println("2. Absent");

            int statusChoice = readInt("Select status: ");

            String status;

            if (statusChoice == 1) {
                status = "Present";
            } else if (statusChoice == 2) {
                status = "Absent";
            } else {
                System.out.println("Invalid attendance status.");
                return;
            }

            AttendanceManager.markAttendance(
                    studentId, date, status);

            System.out.println(
                    "Attendance successfully saved in database.");

        } else if (choice == 2) {

            AttendanceManager.displayHistory(studentId);

        } else {

            System.out.println("Invalid choice.");
        }

    } catch (java.time.format.DateTimeParseException e) {

        System.out.println(
                "Invalid date. Please use YYYY-MM-DD.");

    } catch (SQLException e) {

        if (e.getMessage() != null
                && e.getMessage().contains("Duplicate")) {
            System.out.println(
                    "Attendance already recorded for this date.");
        } else {
            System.out.println(
                    "Attendance database error: " + e.getMessage());
        }

    } catch (IllegalArgumentException e) {

        System.out.println("Error: " + e.getMessage());
    }
}

private static void manageTeachers() {

    System.out.println("\n===== TEACHER MANAGEMENT =====");
    System.out.println("1. Register Teacher");
    System.out.println("2. View All Teachers");
    System.out.println("3. Search Teacher by ID");
    System.out.println("4. Back to Main Menu");

    int choice = readInt("Enter choice: ");

    try {

        switch (choice) {

            case 1:

                String name = readText("Enter Teacher Name: ");
                String phone = readText("Enter Phone Number: ");
                String subject = readText("Enter Subject: ");

                double salary = Double.parseDouble(
                        readText("Enter Monthly Salary: "));

                int teacherId = teacherService.registerTeacher(
                        name, phone, subject, salary);

                System.out.println(
                        "Teacher registered successfully!");
                System.out.println("Generated Teacher ID: " + teacherId);
                break;

            case 2:

                List<Teacher> teachers = teacherService.getAllTeachers();

                System.out.println("\n===== ALL TEACHERS =====");

                if (teachers.isEmpty()) {
                    System.out.println("No teachers registered.");
                } else {
                    for (Teacher teacher : teachers) {
                        System.out.println("-------------------------");
                        teacher.displayDetails();
                    }
                }
                break;

            case 3:

                int id = readInt("Enter Teacher ID: ");

                Teacher teacher = teacherService.searchTeacher(id);

                if (teacher != null) {
                    teacher.displayDetails();
                } else {
                    System.out.println("Teacher not found.");
                }
                break;

            case 4:
                return;

            default:
                System.out.println("Invalid choice.");
        }

    } catch (NumberFormatException e) {

        System.out.println("Please enter a valid numeric value.");

    } catch (Exception e) {

        System.out.println("Error: " + e.getMessage());
    }
}

private static void generatePayroll() {

    System.out.println("\n===== MONTHLY PAYROLL PROCESSING =====");

    String month = readText(
            "Enter Payroll Month (YYYY-MM): ");

    try {

        double bonus = Double.parseDouble(
                readText("Enter Bonus per Teacher (0 if none): "));

        double deductions = Double.parseDouble(
                readText("Enter Deductions per Teacher (0 if none): "));

        System.out.println("\nStarting multithreaded payroll processing...");

        teacherService.processMonthlyPayroll(
                month, bonus, deductions);

        System.out.println("\nPayroll processing completed.");

    } catch (NumberFormatException e) {

        System.out.println("Enter valid numeric amounts.");

    } catch (Exception e) {

        System.out.println("Payroll Error: " + e.getMessage());
    }
}


}
