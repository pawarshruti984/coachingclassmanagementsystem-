
package coaching.model;

import java.util.EnumSet;
import java.util.Set;
import java.util.TreeSet;

public class Student extends Person {

    private Set<Integer> standards;
    private Board board;
    private String schoolName;
    private Set<CourseType> enrolledCourses;

    private static int studentCount = 0;

    // Constructor for one class
    public Student(String id, String name, String phone,
                   int standard, Board board,
                   String schoolName) {

        this(id, name, phone,
             Set.of(standard), board, schoolName);
    }

    // Constructor for multiple classes
    public Student(String id, String name, String phone,
                   Set<Integer> standards, Board board,
                   String schoolName) {

        super(id, name, phone);

        if (standards == null || standards.isEmpty()) {
            throw new IllegalArgumentException(
                    "Select at least one class");
        }

        if (board == null) {
            throw new IllegalArgumentException(
                    "Board cannot be null");
        }

        if (schoolName == null || schoolName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "School name cannot be empty");
        }

        this.standards = new TreeSet<>(standards);
        this.board = board;
        this.schoolName = schoolName.trim();

        this.enrolledCourses =
                EnumSet.noneOf(CourseType.class);

        validateAdmission();

        studentCount++;
    }

    // Constructor overloading for one class and one course
    public Student(String id, String name, String phone,
                   int standard, Board board,
                   String schoolName, CourseType course) {

        this(id, name, phone, standard, board, schoolName);

        enrollCourse(course);
    }

    // Validate classes and board
    private void validateAdmission() {

        boolean foundation = false;
        boolean senior = false;

        for (int standard : standards) {

            if (standard < 8 || standard > 12) {
                throw new IllegalArgumentException(
                        "Only Classes 8-12 are supported");
            }

            if (standard >= 8 && standard <= 10) {
                foundation = true;
            }

            if (standard == 11 || standard == 12) {
                senior = true;
            }
        }

        if (foundation && senior) {
            throw new IllegalArgumentException(
                    "Classes 8-10 cannot be combined with Classes 11-12");
        }

        if (foundation &&
                board != Board.SSC &&
                board != Board.CBSE) {

            throw new IllegalArgumentException(
                    "Classes 8-10 must have SSC or CBSE board");
        }

        if (senior && board != Board.HSC) {
            throw new IllegalArgumentException(
                    "Classes 11-12 must have HSC board");
        }
    }

    // Enroll in one course
    public void enrollCourse(CourseType course) {

        if (course == null) {
            throw new IllegalArgumentException(
                    "Course cannot be null");
        }

        validateCourse(course);
        enrolledCourses.add(course);
    }

    // Method overloading for multiple courses
    public void enrollCourse(CourseType... courses) {

        if (courses == null || courses.length == 0) {
            throw new IllegalArgumentException(
                    "Select at least one course");
        }

        for (CourseType course : courses) {
            enrollCourse(course);
        }
    }

    // Validate course selection
    private void validateCourse(CourseType course) {

        boolean foundation =
                standards.contains(8) ||
                standards.contains(9) ||
                standards.contains(10);

        boolean senior =
                standards.contains(11) ||
                standards.contains(12);

        if (foundation) {

            if (course != CourseType.JEE_FOUNDATION &&
                    course != CourseType.NEET_FOUNDATION) {

                throw new IllegalArgumentException(
                        "Classes 8-10 can enroll only in JEE or NEET Foundation courses");
            }

        } else if (senior) {

            if (course == CourseType.JEE_FOUNDATION ||
                    course == CourseType.NEET_FOUNDATION) {

                throw new IllegalArgumentException(
                        "Classes 11-12 cannot enroll in foundation courses");
            }

        } else {

            throw new IllegalArgumentException(
                    "Invalid class selection");
        }
    }

    public boolean isEnrolledIn(CourseType course) {
        return enrolledCourses.contains(course);
    }

    public Set<CourseType> getEnrolledCourses() {
    return enrolledCourses.isEmpty()
            ? EnumSet.noneOf(CourseType.class)
            : EnumSet.copyOf(enrolledCourses);
}

    public Set<Integer> getStandards() {
        return new TreeSet<>(standards);
    }

    public int getStandard() {
        return standards.iterator().next();
    }

    public Board getBoard() {
        return board;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public static int getStudentCount() {
        return studentCount;
    }

    @Override
    public void displayDetails() {

        System.out.println("Student ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Phone: " + phone);
        System.out.println("Classes: " + standards);
        System.out.println("Board: " + board);
        System.out.println("School: " + schoolName);

        System.out.println("Courses:");

        if (enrolledCourses.isEmpty()) {
            System.out.println("- No courses selected");
        } else {
            for (CourseType course : enrolledCourses) {
                System.out.println("- " + course.getDisplayName());
            }
        }
    }
}
