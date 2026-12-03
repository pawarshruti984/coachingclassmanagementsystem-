package coaching.service;

import coaching.model.CourseType;
import java.util.Set;

public class FeeCalculator {

    // Calculate fee before discount
    public static int calculateFee(
            Set<Integer> classes,
            Set<CourseType> courses) {

        if (classes == null || classes.isEmpty()) {
            throw new IllegalArgumentException(
                "Select at least one class"
            );
        }

        if (courses == null || courses.isEmpty()) {
            throw new IllegalArgumentException(
                "Select at least one course"
            );
        }

        int classCount = classes.size();

        boolean foundation =
                classes.contains(8) ||
                classes.contains(9) ||
                classes.contains(10);

        boolean senior =
                classes.contains(11) ||
                classes.contains(12);

        // Foundation admission
        if (foundation && !senior) {

            if (classCount > 3) {
                throw new IllegalArgumentException(
                    "Invalid foundation class selection"
                );
            }

            for (int standard : classes) {
                if (standard < 8 || standard > 10) {
                    throw new IllegalArgumentException(
                        "Invalid foundation class"
                    );
                }
            }

            boolean jee =
                    courses.contains(CourseType.JEE_FOUNDATION);

            boolean neet =
                    courses.contains(CourseType.NEET_FOUNDATION);

            if (!jee && !neet) {
                throw new IllegalArgumentException(
                    "Select JEE Foundation or NEET Foundation"
                );
            }

            if (courses.size() > 2) {
                throw new IllegalArgumentException(
                    "Invalid foundation course selection"
                );
            }

            int fee = classCount == 1 ? 60000 :
                      classCount == 2 ? 90000 : 120000;

            if (jee && neet) {
                fee += classCount * 10000;
            }

            return fee;
        }

        // Class 11 and 12 Science admission
        if (senior && !foundation) {

            for (int standard : classes) {
                if (standard != 11 && standard != 12) {
                    throw new IllegalArgumentException(
                        "Invalid senior class selection"
                    );
                }
            }

            if (!courses.contains(CourseType.REGULAR_SCIENCE)) {
                throw new IllegalArgumentException(
                    "Science Coaching is compulsory"
                );
            }

            if (courses.contains(CourseType.JEE_FOUNDATION) ||
                courses.contains(CourseType.NEET_FOUNDATION)) {

                throw new IllegalArgumentException(
                    "Foundation courses are not allowed in Classes 11-12"
                );
            }

            int examCount = 0;

            if (courses.contains(CourseType.JEE)) {
                examCount++;
            }

            if (courses.contains(CourseType.NEET)) {
                examCount++;
            }

            if (courses.contains(CourseType.MHT_CET)) {
                examCount++;
            }

            if (courses.size() != examCount + 1) {
                throw new IllegalArgumentException(
                    "Invalid course selection"
                );
            }

            int fee = classCount == 1 ? 60000 : 90000;

            fee += examCount * (classCount == 1 ? 10000 : 20000);

            return fee;
        }

        throw new IllegalArgumentException(
            "Cannot combine foundation and senior classes"
        );
    }

    // Apply discount
    public static int applyDiscount(
            int totalFee, double discountPercent) {

        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException(
                "Discount must be between 0 and 100"
            );
        }

        double discountAmount =
                totalFee * discountPercent / 100.0;

        return (int) Math.round(totalFee - discountAmount);
    }
}